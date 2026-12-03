package at.doubleyou.paketshop

import android.Manifest
import android.graphics.Rect
import android.content.pm.PackageManager
import android.util.Size
import android.view.MotionEvent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.FocusMeteringAction
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.core.resolutionselector.ResolutionSelector
import androidx.camera.core.resolutionselector.ResolutionStrategy
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.Canvas
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.google.mlkit.vision.barcode.BarcodeScanner
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.ZoomSuggestionOptions
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.common.InputImage
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean

@androidx.annotation.OptIn(markerClass = [ExperimentalGetImage::class])
@Composable
internal fun CameraScannerScreen(
    onCode: (String, String) -> Unit,
    onError: (String) -> Unit,
    onCancel: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current
    var hasPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    var permissionRequested by remember { mutableStateOf(false) }
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasPermission = granted
        permissionRequested = true
    }

    LaunchedEffect(Unit) {
        if (!hasPermission && !permissionRequested) permissionLauncher.launch(Manifest.permission.CAMERA)
    }

    if (!hasPermission) {
        Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            Column(
                modifier = Modifier.fillMaxSize().padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("Kamerazugriff erforderlich", style = MaterialTheme.typography.titleLarge)
                Text("Paket-Barcodes werden direkt auf diesem Gerät gelesen.", modifier = Modifier.padding(vertical = 12.dp))
                Button(onClick = { permissionLauncher.launch(Manifest.permission.CAMERA) }) {
                    Text("Kamerazugriff erlauben")
                }
                Button(onClick = onCancel) { Text("Zurück") }
            }
        }
        return
    }

    val previewView = remember {
        PreviewView(context).apply {
            scaleType = PreviewView.ScaleType.FILL_CENTER
            implementationMode = PreviewView.ImplementationMode.PERFORMANCE
        }
    }
    val analysisExecutor = remember { Executors.newSingleThreadExecutor() }
    var zoomRatio by remember { mutableStateOf(1f) }
    var maxZoomRatio by remember { mutableStateOf(1f) }
    var hasFlashUnit by remember { mutableStateOf(false) }
    var torchEnabled by remember { mutableStateOf(false) }
    var camera by remember { mutableStateOf<Camera?>(null) }
    val delivered = remember { AtomicBoolean(false) }
    var scannerStatus by remember { mutableStateOf("Barcode ruhig und vollständig in den Rahmen halten.") }
    var candidateChoices by remember { mutableStateOf(emptyList<Pair<String, Int>>()) }

    DisposableEffect(previewView, lifecycleOwner, hasPermission) {
        val cameraProviderFuture = ProcessCameraProvider.getInstance(context)
        var cameraProvider: ProcessCameraProvider? = null
        var barcodeScanner: BarcodeScanner? = null
        val disposed = AtomicBoolean(false)
        val processing = AtomicBoolean(false)
        val stableBarcodeGate = StableBarcodeGate(requiredMatches = 2)

        cameraProviderFuture.addListener({
            try {
                val provider = cameraProviderFuture.get()
                cameraProvider = provider
                if (disposed.get()) {
                    provider.unbindAll()
                    return@addListener
                }

                val preview = Preview.Builder().build().also {
                    it.surfaceProvider = previewView.surfaceProvider
                }
                val resolutionSelector = ResolutionSelector.Builder()
                    .setResolutionStrategy(
                        ResolutionStrategy(
                            Size(1280, 720),
                            ResolutionStrategy.FALLBACK_RULE_CLOSEST_HIGHER_THEN_LOWER
                        )
                    )
                    .build()
                val analysis = ImageAnalysis.Builder()
                    .setResolutionSelector(resolutionSelector)
                    .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                    .build()

                provider.unbindAll()
                val boundCamera = provider.bindToLifecycle(
                    lifecycleOwner,
                    CameraSelector.DEFAULT_BACK_CAMERA,
                    preview,
                    analysis
                )
                if (disposed.get()) {
                    provider.unbindAll()
                    return@addListener
                }

                camera = boundCamera
                hasFlashUnit = boundCamera.cameraInfo.hasFlashUnit()
                torchEnabled = false
                val supportedMaxZoom = boundCamera.cameraInfo.zoomState.value?.maxZoomRatio ?: 1f
                maxZoomRatio = supportedMaxZoom
                val zoomCallback = ZoomSuggestionOptions.ZoomCallback { suggestedRatio ->
                    val activeCamera = camera
                    if (!disposed.get() && activeCamera != null) {
                        zoomRatio = suggestedRatio.coerceIn(1f, supportedMaxZoom)
                        activeCamera.cameraControl.setZoomRatio(zoomRatio)
                        true
                    } else {
                        false
                    }
                }
                val scannerOptions = BarcodeScannerOptions.Builder()
                    .setBarcodeFormats(
                        ScannerFormats.formats.first(),
                        *ScannerFormats.formats.drop(1).toIntArray()
                    )
                    .setZoomSuggestionOptions(
                        ZoomSuggestionOptions.Builder(zoomCallback)
                            .setMaxSupportedZoomRatio(supportedMaxZoom)
                            .build()
                    )
                    .build()
                val activeScanner = BarcodeScanning.getClient(scannerOptions)
                barcodeScanner = activeScanner

                analysis.setAnalyzer(analysisExecutor) { imageProxy ->
                    if (disposed.get() || !processing.compareAndSet(false, true)) {
                        imageProxy.close()
                    } else {
                        val mediaImage = imageProxy.image
                        if (mediaImage == null) {
                            processing.set(false)
                            imageProxy.close()
                        } else {
                            val inputImage = InputImage.fromMediaImage(
                                mediaImage,
                                imageProxy.imageInfo.rotationDegrees
                            )
                            activeScanner.process(inputImage)
                                .addOnSuccessListener { barcodes ->
                                    if (!disposed.get()) {
                                        // Only consider barcodes whose center falls inside the
                                        // narrow horizontal scan slot shown to the user.
                                        val validBarcodes = barcodes.filter { barcode ->
                                            !barcode.rawValue.isNullOrBlank() &&
                                                barcode.format in ScannerFormats.formats &&
                                                isInsideCenterScanWindow(
                                                    barcode.boundingBox,
                                                    imageProxy.width,
                                                    imageProxy.height,
                                                    imageProxy.imageInfo.rotationDegrees
                                                )
                                        }
                                        val values = distinctBarcodeValues(validBarcodes.map { it.rawValue })
                                        when (values.size) {
                                            0 -> {
                                                stableBarcodeGate.accept(null)
                                                candidateChoices = emptyList()
                                            }
                                            1 -> {
                                                candidateChoices = emptyList()
                                                val value = values.single()
                                                val match = validBarcodes.firstOrNull {
                                                    it.rawValue?.trim() == value
                                                }
                                                if (stableBarcodeGate.accept(value) &&
                                                    delivered.compareAndSet(false, true)
                                                ) {
                                                    val format = barcodeFormatName(
                                                        match?.format ?: Barcode.FORMAT_UNKNOWN
                                                    )
                                                    scannerStatus = "Barcode erkannt."
                                                    onCode(value, format)
                                                }
                                            }
                                            else -> {
                                                stableBarcodeGate.reset()
                                                candidateChoices = validBarcodes
                                                    .mapNotNull { barcode ->
                                                        barcode.rawValue?.trim()?.takeIf(String::isNotEmpty)
                                                            ?.let { it to barcode.format }
                                                    }
                                                    .distinctBy { it.first }
                                                    .take(12)
                                                scannerStatus = "Mehrere Codes erkannt. Tippe den Sendungsbarcode an:"
                                            }
                                        }
                                    }
                                }
                                .addOnFailureListener {
                                    if (!disposed.get()) {
                                        scannerStatus = "Lesefehler. Bitte Abstand, Licht und Fokus prüfen."
                                    }
                                }
                                .addOnCompleteListener {
                                    imageProxy.close()
                                    processing.set(false)
                                }
                        }
                    }
                }

                previewView.setOnTouchListener { view, event ->
                    if (event.action == MotionEvent.ACTION_UP) {
                        val point = previewView.meteringPointFactory.createPoint(event.x, event.y)
                        val action = FocusMeteringAction.Builder(point)
                            .setAutoCancelDuration(3, TimeUnit.SECONDS)
                            .build()
                        boundCamera.cameraControl.startFocusAndMetering(action)
                        view.performClick()
                    }
                    true
                }
            } catch (_: Exception) {
                if (!disposed.get()) {
                    onError("Kamera konnte nicht gestartet werden. Bitte Kameraberechtigung und Gerätekamera prüfen.")
                }
            }
        }, ContextCompat.getMainExecutor(context))

        onDispose {
            disposed.set(true)
            cameraProvider?.unbindAll()
            barcodeScanner?.close()
            analysisExecutor.shutdown()
            camera?.cameraControl?.enableTorch(false)
            camera = null
            torchEnabled = false
            hasFlashUnit = false
        }
    }

    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(modifier = Modifier.fillMaxSize().padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Paketbarcode scannen", style = MaterialTheme.typography.titleLarge)
                Button(onClick = onCancel) { Text("Schließen") }
            }
            Text(scannerStatus, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(vertical = 8.dp))
            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                AndroidView(factory = { previewView }, modifier = Modifier.fillMaxSize())
                CenterLaserScanOverlay(modifier = Modifier.fillMaxSize())
            }
            if (candidateChoices.isNotEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 220.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    candidateChoices.forEach { (value, format) ->
                        OutlinedButton(
                            onClick = {
                                if (delivered.compareAndSet(false, true)) {
                                    scannerStatus = "Barcode ausgewählt."
                                    onCode(value, barcodeFormatName(format))
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(value + "  ·  " + barcodeFormatName(format), maxLines = 1)
                        }
                    }
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = {
                        val next = (zoomRatio - 0.5f).coerceAtLeast(1f)
                        zoomRatio = next
                        camera?.cameraControl?.setZoomRatio(next)
                    },
                    enabled = zoomRatio > 1f
                ) { Text("−") }
                Text("  %.1fx  ".format(zoomRatio), style = MaterialTheme.typography.titleMedium)
                Button(
                    onClick = {
                        val next = (zoomRatio + 0.5f).coerceAtMost(maxZoomRatio.coerceAtLeast(1f))
                        zoomRatio = next
                        camera?.cameraControl?.setZoomRatio(next)
                    },
                    enabled = zoomRatio < maxZoomRatio
                ) { Text("+") }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                Button(
                    onClick = {
                        val next = !torchEnabled
                        camera?.cameraControl?.enableTorch(next)
                        torchEnabled = next
                    },
                    enabled = hasFlashUnit
                ) {
                    Text(if (torchEnabled) "Licht ausschalten" else "Licht einschalten")
                }
            }
            Spacer(modifier = Modifier.padding(bottom = 4.dp))
        }
    }
}

/**
 * Barcode centers must lie in the central horizontal band. ML Kit reports the
 * bounding box in the upright image coordinate space after applying rotation.
 */
internal fun isInsideCenterScanWindow(
    bounds: Rect?,
    imageWidth: Int,
    imageHeight: Int,
    rotationDegrees: Int,
    windowTopFraction: Float = 0.36f,
    windowBottomFraction: Float = 0.64f
): Boolean {
    if (bounds == null || imageWidth <= 0 || imageHeight <= 0) return false
    val uprightHeight = if (rotationDegrees == 90 || rotationDegrees == 270) imageWidth else imageHeight
    if (uprightHeight <= 0) return false
    val centerY = (bounds.top.toFloat() + bounds.bottom.toFloat()) / 2f
    val fraction = centerY / uprightHeight.toFloat()
    return fraction in windowTopFraction..windowBottomFraction
}

@Composable
private fun CenterLaserScanOverlay(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "laser-scan")
    val laserProgress by transition.animateFloat(
        initialValue = 0.08f,
        targetValue = 0.92f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1450, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "laser-position"
    )
    Canvas(modifier = modifier) {
        val apertureHeight = size.height * 0.24f
        val top = (size.height - apertureHeight) / 2f
        val bottom = top + apertureHeight
        val left = size.width * 0.055f
        val right = size.width * 0.945f
        val shade = Color.Black.copy(alpha = 0.64f)

        drawRect(shade, topLeft = Offset.Zero, size = androidx.compose.ui.geometry.Size(size.width, top))
        drawRect(
            shade,
            topLeft = Offset(0f, bottom),
            size = androidx.compose.ui.geometry.Size(size.width, size.height - bottom)
        )
        drawRect(shade, topLeft = Offset(0f, top), size = androidx.compose.ui.geometry.Size(left, apertureHeight))
        drawRect(
            shade,
            topLeft = Offset(right, top),
            size = androidx.compose.ui.geometry.Size(size.width - right, apertureHeight)
        )
        drawRoundRect(
            color = Color.White.copy(alpha = 0.95f),
            topLeft = Offset(left, top),
            size = androidx.compose.ui.geometry.Size(right - left, apertureHeight),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(12f, 12f),
            style = Stroke(width = 2.5f)
        )
        val laserY = top + apertureHeight * laserProgress
        drawLine(
            color = Color.Red.copy(alpha = 0.28f),
            start = Offset(left + 3f, laserY),
            end = Offset(right - 3f, laserY),
            strokeWidth = 9f
        )
        drawLine(
            color = Color(0xFFFF3030),
            start = Offset(left + 3f, laserY),
            end = Offset(right - 3f, laserY),
            strokeWidth = 2.5f
        )
    }
}

private fun barcodeFormatName(format: Int): String = when (format) {
    Barcode.FORMAT_CODE_128 -> "CODE_128"
    Barcode.FORMAT_CODE_39 -> "CODE_39"
    Barcode.FORMAT_CODE_93 -> "CODE_93"
    Barcode.FORMAT_QR_CODE -> "QR"
    Barcode.FORMAT_PDF417 -> "PDF417"
    Barcode.FORMAT_AZTEC -> "AZTEC"
    Barcode.FORMAT_DATA_MATRIX -> "DATA_MATRIX"
    Barcode.FORMAT_ITF -> "ITF"
    Barcode.FORMAT_EAN_13 -> "EAN_13"
    Barcode.FORMAT_EAN_8 -> "EAN_8"
    Barcode.FORMAT_CODABAR -> "CODABAR"
    Barcode.FORMAT_UPC_A -> "UPC_A"
    Barcode.FORMAT_UPC_E -> "UPC_E"
    else -> "UNKNOWN"
}

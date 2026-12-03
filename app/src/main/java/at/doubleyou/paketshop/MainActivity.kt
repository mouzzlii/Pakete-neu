package at.doubleyou.paketshop

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private val PaketshopForest = Color(0xFF174A3A)
private val PaketshopGold = Color(0xFFC5A15A)
private val PaketshopGoldText = Color(0xFF76551B)
private val PaketshopBlue = Color(0xFF286B87)
private val PaketshopScheme = lightColorScheme(
    primary = PaketshopForest,
    onPrimary = Color.White,
    secondary = PaketshopGold,
    onSecondary = Color(0xFF241D10),
    tertiary = PaketshopBlue,
    onTertiary = Color.White,
    background = Color(0xFFF7F6F1),
    surface = Color(0xFFFFFEFA),
    onSurface = Color(0xFF202720),
    surfaceVariant = Color(0xFFE9EEE8),
    onSurfaceVariant = Color(0xFF536158),
    error = Color(0xFFB3261E),
    onError = Color.White
)

private enum class NoticeTone { NEUTRAL, SUCCESS, WARNING, ERROR }

class MainActivity : ComponentActivity() {
    private val store by lazy { ParcelStore(applicationContext) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            var scannerVisible by remember { mutableStateOf(false) }
            var scanCodeHandler by remember { mutableStateOf<((String, String) -> Unit)?>(null) }
            var scanErrorHandler by remember { mutableStateOf<((String) -> Unit)?>(null) }
            var scanCancelHandler by remember { mutableStateOf<(() -> Unit)?>(null) }

            MaterialTheme(colorScheme = PaketshopScheme) {
                Box(modifier = Modifier.fillMaxSize()) {
                    PaketshopScreen(
                        store = store,
                        onOpenBusinessPortal = { carrier, code ->
                            try {
                                val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                clipboard.setPrimaryClip(ClipData.newPlainText("Sendungsnummer", code))
                            } catch (_: Exception) {
                                Toast.makeText(this@MainActivity, "Sendungsnummer konnte nicht kopiert werden.", Toast.LENGTH_LONG).show()
                            }
                            val portalUrl = PortalCatalog.businessPortal(carrier)
                            if (portalUrl == null) {
                                Toast.makeText(this@MainActivity, "Kein freigegebenes Geschäftskundenportal hinterlegt.", Toast.LENGTH_LONG).show()
                            } else {
                                try {
                                    startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(portalUrl)))
                                } catch (_: Exception) {
                                    Toast.makeText(this@MainActivity, "Portal konnte nicht geöffnet werden. Öffne es bitte manuell.", Toast.LENGTH_LONG).show()
                                }
                            }
                        },
                        onScan = { onCode, onError, onCancel ->
                            scanCodeHandler = onCode
                            scanErrorHandler = onError
                            scanCancelHandler = onCancel
                            scannerVisible = true
                        }
                    )

                    if (scannerVisible) {
                        CameraScannerScreen(
                            onCode = { code, format ->
                                scannerVisible = false
                                scanCodeHandler?.invoke(code, format)
                                scanCodeHandler = null
                                scanErrorHandler = null
                                scanCancelHandler = null
                            },
                            onError = { error ->
                                scannerVisible = false
                                scanErrorHandler?.invoke(error)
                                scanCodeHandler = null
                                scanErrorHandler = null
                                scanCancelHandler = null
                            },
                            onCancel = {
                                scannerVisible = false
                                scanCancelHandler?.invoke()
                                scanCodeHandler = null
                                scanErrorHandler = null
                                scanCancelHandler = null
                            }
                        )
                    }
                }
            }
        }
    }

}

@androidx.compose.runtime.Composable
private fun PaketshopScreen(
    store: ParcelStore,
    onOpenBusinessPortal: (String, String) -> Unit,
    onScan: ((String, String) -> Unit, (String) -> Unit, () -> Unit) -> Unit
) {
    val scope = rememberCoroutineScope()
    var parcels by remember { mutableStateOf(emptyList<ParcelRecord>()) }
    var pendingCode by remember { mutableStateOf("") }
    var pendingSymbology by remember { mutableStateOf("MANUAL") }
    var manualCode by remember { mutableStateOf("") }
    var selectedCarrier by remember { mutableStateOf("") }
    var carrierMenuExpanded by remember { mutableStateOf(false) }
    var notice by remember { mutableStateOf("Bereit. Scanne ein Paket oder gib den Code ein.") }
    var noticeTone by remember { mutableStateOf(NoticeTone.NEUTRAL) }
    var isScanning by remember { mutableStateOf(false) }
    var testMode by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        try {
            parcels = withContext(Dispatchers.IO) { store.all() }
        } catch (_: Exception) {
            notice = "Paketliste konnte nicht geladen werden. Bitte App neu starten; vorhandene Daten bleiben unangetastet."
            noticeTone = NoticeTone.ERROR
        }
    }

    fun acceptCode(raw: String, symbology: String) {
        // Clear any previous selection first: an invalid new scan must never leave
        // an older parcel code ready to be saved accidentally.
        pendingCode = ""
        selectedCarrier = ""
        pendingSymbology = symbology
        val resolution = CarrierResolver.resolve(raw, symbology)
        if (resolution.status == ResolutionStatus.INVALID) {
            notice = resolution.reason
            noticeTone = NoticeTone.ERROR
            return
        }
        pendingCode = resolution.normalizedCode
        pendingSymbology = symbology
        manualCode = ""
        selectedCarrier = resolution.detectedCarrier.orEmpty()
        notice = if (resolution.status == ResolutionStatus.AUTO_DETECTED) {
            "${resolution.reason} Bitte bestätigen."
        } else if (resolution.suggestedCarrier != null) {
            "Code erkannt. ${resolution.reason}"
        } else {
            "Code erkannt. Bitte Paketdienst bestätigen."
        }
        noticeTone = if (resolution.status == ResolutionStatus.AUTO_DETECTED) NoticeTone.SUCCESS else NoticeTone.WARNING
    }

    fun savePending() {
        if (pendingCode.isBlank() || selectedCarrier.isBlank()) {
            notice = "Bitte zuerst einen Paketdienst auswählen."
            noticeTone = NoticeTone.ERROR
            return
        }
        val codeToSave = pendingCode
        val formatToSave = pendingSymbology
        val carrierToSave = selectedCarrier
        val testModeAtSave = testMode
        scope.launch {
            val inserted = try {
                withContext(Dispatchers.IO) {
                    store.add(codeToSave, carrierToSave, formatToSave)
                }
            } catch (_: Exception) {
                notice = "Paket konnte nicht gespeichert werden. Bitte erneut versuchen."
                noticeTone = NoticeTone.ERROR
                return@launch
            }
            if (inserted) {
                pendingCode = ""
                selectedCarrier = ""
            }
            try {
                parcels = withContext(Dispatchers.IO) { store.all() }
            } catch (_: Exception) {
                notice = if (inserted) {
                    "Paket gespeichert, aber die Liste konnte nicht aktualisiert werden. Bitte App neu öffnen."
                } else {
                    "Paketliste konnte nicht aktualisiert werden. Der Code war bereits vorhanden."
                }
                noticeTone = NoticeTone.ERROR
                return@launch
            }
            notice = if (inserted) {
                "Paket gespeichert. Übergabe an das Geschäftskundenportal wird vorbereitet."
            } else {
                "Dieser Code ist bereits in der lokalen Paketliste."
            }
            noticeTone = if (inserted) NoticeTone.SUCCESS else NoticeTone.WARNING
            if (inserted && !testModeAtSave) {
                onOpenBusinessPortal(carrierToSave, codeToSave)
            } else if (inserted) {
                notice = "Testmodus: Paket lokal gespeichert. Es wurde kein Portal geöffnet und keine Sendung ausgelöst."
                noticeTone = NoticeTone.SUCCESS
            }
        }
    }

    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text("PAKETSHOP", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                Text("Paketannahme", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                Text("Ein Scan. Eine klare Zuordnung. Kein Raten.", style = MaterialTheme.typography.bodyMedium)
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text("Testmodus", fontWeight = FontWeight.SemiBold)
                    Text(
                        if (testMode) "Keine Portalübergabe oder Sendungsaktion" else "Portal wird nach Bestätigung geöffnet",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(checked = testMode, onCheckedChange = { testMode = it })
            }

            Button(
                onClick = {
                    isScanning = true
                    notice = "Scanner aktiv. Halte den Barcode vollständig und möglichst ruhig ins Bild."
                    noticeTone = NoticeTone.NEUTRAL
                    onScan(
                        { code, format ->
                            isScanning = false
                            acceptCode(code, format)
                        },
                        { error ->
                            isScanning = false
                            notice = error
                            noticeTone = NoticeTone.ERROR
                        },
                        {
                            isScanning = false
                            notice = "Scan abgebrochen."
                            noticeTone = NoticeTone.NEUTRAL
                        }
                    )
                },
                enabled = !isScanning,
                modifier = Modifier.fillMaxWidth().height(54.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text(if (isScanning) "Scanner aktiv …" else "Barcode scannen")
            }

            OutlinedTextField(
                value = manualCode,
                onValueChange = { manualCode = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Sendungsnummer manuell eingeben") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Ascii)
            )
            OutlinedButton(
                onClick = { acceptCode(manualCode, "MANUAL") },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Code übernehmen")
            }

            if (pendingCode.isNotBlank()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Erkannter Code", fontWeight = FontWeight.SemiBold)
                        Text(pendingCode, style = MaterialTheme.typography.titleMedium)
                        Text("Format: $pendingSymbology", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.tertiary)
                        OutlinedButton(
                            onClick = { carrierMenuExpanded = true },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(if (selectedCarrier.isBlank()) "Paketdienst auswählen" else selectedCarrier)
                        }
                        DropdownMenu(
                            expanded = carrierMenuExpanded,
                            onDismissRequest = { carrierMenuExpanded = false }
                        ) {
                            PortalCatalog.carriers.forEach { carrier ->
                                DropdownMenuItem(
                                    text = { Text(carrier) },
                                    onClick = {
                                        selectedCarrier = carrier
                                        carrierMenuExpanded = false
                                    }
                                )
                            }
                        }
                        Button(
                            onClick = { savePending() },
                            enabled = selectedCarrier.isNotBlank(),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                when {
                                    selectedCarrier.isBlank() -> "Paketdienst auswählen"
                                    testMode -> "$selectedCarrier bestätigen & lokal speichern"
                                    else -> "$selectedCarrier bestätigen & Portal öffnen"
                                }
                            )
                        }
                    }
                }
            }

            Text(
                notice,
                color = when (noticeTone) {
                    NoticeTone.NEUTRAL -> MaterialTheme.colorScheme.onSurfaceVariant
                    NoticeTone.SUCCESS -> PaketshopForest
                    NoticeTone.WARNING -> PaketshopGoldText
                    NoticeTone.ERROR -> MaterialTheme.colorScheme.error
                },
                style = MaterialTheme.typography.bodySmall
            )

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Lokale Paketliste", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text("${parcels.size}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
            if (parcels.isEmpty()) {
                Text("Noch keine Pakete erfasst.", style = MaterialTheme.typography.bodyMedium)
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth().heightIn(max = 320.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(parcels, key = { it.id }) { parcel ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(parcel.carrier, fontWeight = FontWeight.SemiBold)
                                Text(parcel.code, style = MaterialTheme.typography.bodyMedium)
                                Text(parcel.symbology, style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(2.dp))
        }
    }
}

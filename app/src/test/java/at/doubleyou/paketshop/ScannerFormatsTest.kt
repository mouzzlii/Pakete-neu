package at.doubleyou.paketshop

import com.google.mlkit.vision.barcode.common.Barcode
import org.junit.Assert.assertTrue
import org.junit.Test

class ScannerFormatsTest {
    @Test
    fun keepsAllPreviouslySupportedShipmentLabelFormatsAvailable() {
        val formats = ScannerFormats.formats.toSet()
        val expected = setOf(
            Barcode.FORMAT_CODE_128,
            Barcode.FORMAT_CODE_39,
            Barcode.FORMAT_CODE_93,
            Barcode.FORMAT_QR_CODE,
            Barcode.FORMAT_PDF417,
            Barcode.FORMAT_AZTEC,
            Barcode.FORMAT_DATA_MATRIX,
            Barcode.FORMAT_ITF,
            Barcode.FORMAT_EAN_13,
            Barcode.FORMAT_EAN_8,
            Barcode.FORMAT_CODABAR,
            Barcode.FORMAT_UPC_A,
            Barcode.FORMAT_UPC_E
        )
        assertTrue(formats.containsAll(expected))
    }
}
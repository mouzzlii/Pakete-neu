package at.doubleyou.paketshop

import com.google.mlkit.vision.barcode.common.Barcode
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ScannerFormatsTest {
    @Test
    fun includesCommonParcelLabelFormats() {
        val formats = ScannerFormats.formats.toSet()
        assertTrue(Barcode.FORMAT_CODE_128 in formats)
        assertTrue(Barcode.FORMAT_CODE_39 in formats)
        assertTrue(Barcode.FORMAT_QR_CODE in formats)
        assertTrue(Barcode.FORMAT_PDF417 in formats)
        assertTrue(Barcode.FORMAT_DATA_MATRIX in formats)
        assertTrue(Barcode.FORMAT_ITF in formats)
    }

    @Test
    fun excludesRetailProductCodesThatCanCauseFalseReads() {
        val formats = ScannerFormats.formats.toSet()
        assertFalse(Barcode.FORMAT_EAN_13 in formats)
        assertFalse(Barcode.FORMAT_EAN_8 in formats)
        assertFalse(Barcode.FORMAT_UPC_A in formats)
        assertFalse(Barcode.FORMAT_UPC_E in formats)
        assertFalse(Barcode.FORMAT_CODABAR in formats)
    }
}
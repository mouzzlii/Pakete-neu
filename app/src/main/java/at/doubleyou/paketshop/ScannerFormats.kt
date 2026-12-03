package at.doubleyou.paketshop

import com.google.mlkit.vision.barcode.common.Barcode

/**
 * Supported parcel-label formats. Keep retail-style formats enabled as well:
 * some valid shipment identifiers are encoded as EAN/UPC and must remain readable.
 */
internal object ScannerFormats {
    val formats = intArrayOf(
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
}
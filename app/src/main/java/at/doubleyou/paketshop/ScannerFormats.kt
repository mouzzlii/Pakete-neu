package at.doubleyou.paketshop

import com.google.mlkit.vision.barcode.common.Barcode

/**
 * Parcel-label symbologies only. Retail EAN/UPC and Codabar are intentionally
 * excluded to reduce accidental reads of unrelated product/retail codes.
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
        Barcode.FORMAT_ITF
    )
}
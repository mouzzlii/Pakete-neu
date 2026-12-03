package at.doubleyou.paketshop

/**
 * Tests whether a barcode's vertical center lies inside the visible scan band.
 * ML Kit bounding boxes are evaluated in upright image coordinates.
 */
internal fun isCenterInsideScanBand(
    boundsTop: Int,
    boundsBottom: Int,
    imageWidth: Int,
    imageHeight: Int,
    rotationDegrees: Int,
    windowTopFraction: Float = 0.38f,
    windowBottomFraction: Float = 0.62f
): Boolean {
    if (imageWidth <= 0 || imageHeight <= 0) return false
    if (rotationDegrees !in setOf(0, 90, 180, 270)) return false
    if (windowTopFraction !in 0f..1f ||
        windowBottomFraction !in 0f..1f ||
        windowTopFraction > windowBottomFraction
    ) return false

    val uprightHeight =
        if (rotationDegrees == 90 || rotationDegrees == 270) imageWidth else imageHeight
    val centerY = (boundsTop.toLong() + boundsBottom.toLong()) / 2.0
    val fraction = centerY / uprightHeight.toDouble()
    return fraction >= windowTopFraction && fraction <= windowBottomFraction
}

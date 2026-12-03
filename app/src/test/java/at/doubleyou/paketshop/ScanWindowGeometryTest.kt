package at.doubleyou.paketshop

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ScanWindowGeometryTest {
    @Test
    fun acceptsBarcodeCenterInsideNarrowBand() {
        assertTrue(isCenterInsideScanBand(380, 420, 1000, 1000, 0))
    }

    @Test
    fun rejectsBarcodeCenterOutsideBand() {
        assertFalse(isCenterInsideScanBand(200, 240, 1000, 1000, 0))
        assertFalse(isCenterInsideScanBand(760, 800, 1000, 1000, 0))
    }

    @Test
    fun usesUprightHeightForQuarterTurnRotation() {
        // A 90-degree rotated 1200x800 source has an upright height of 1200.
        assertTrue(isCenterInsideScanBand(456, 504, 1200, 800, 90))
        assertFalse(isCenterInsideScanBand(280, 320, 1200, 800, 90))
    }

    @Test
    fun rejectsInvalidDimensionsRotationAndBand() {
        assertFalse(isCenterInsideScanBand(400, 420, 0, 1000, 0))
        assertFalse(isCenterInsideScanBand(400, 420, 1000, 1000, 45))
        assertFalse(isCenterInsideScanBand(400, 420, 1000, 1000, 0, 0.8f, 0.2f))
    }
}

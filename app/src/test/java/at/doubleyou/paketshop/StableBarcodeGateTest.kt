package at.doubleyou.paketshop

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class StableBarcodeGateTest {
    @Test
    fun acceptsOnlyAfterTwoIdenticalConsecutiveFrames() {
        val gate = StableBarcodeGate()
        assertFalse(gate.accept("Z4EIOR5P"))
        assertTrue(gate.accept("Z4EIOR5P"))
    }

    @Test
    fun differentValueRestartsTheConsecutiveCount() {
        val gate = StableBarcodeGate()
        assertFalse(gate.accept("FIRST"))
        assertFalse(gate.accept("SECOND"))
        assertTrue(gate.accept("SECOND"))
    }

    @Test
    fun emptyFrameResetsCandidate() {
        val gate = StableBarcodeGate()
        assertFalse(gate.accept("TRACK123"))
        assertFalse(gate.accept(null))
        assertFalse(gate.accept("TRACK123"))
        assertTrue(gate.accept("TRACK123"))
    }

    @Test
    fun trimsWhitespaceBeforeComparing() {
        val gate = StableBarcodeGate()
        assertFalse(gate.accept("  TRACK123 "))
        assertTrue(gate.accept("TRACK123"))
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsInvalidMatchCount() {
        StableBarcodeGate(requiredMatches = 0)
    }
}

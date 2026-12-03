package at.doubleyou.paketshop

import org.junit.Assert.assertEquals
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

    @Test
    fun distinctValuesIgnoreBlanksAndDuplicateDecodes() {
        assertEquals(
            listOf("Z4EIOR5P", "1041606105947440140304"),
            distinctBarcodeValues(listOf(" Z4EIOR5P ", null, "", "Z4EIOR5P", "1041606105947440140304"))
        )
    }

    @Test
    fun distinctValuesReturnNoCandidateForEmptyFrame() {
        assertTrue(distinctBarcodeValues(listOf(null, " ", "")).isEmpty())
    }
}

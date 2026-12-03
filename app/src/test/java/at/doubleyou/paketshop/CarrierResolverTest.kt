package at.doubleyou.paketshop

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CarrierResolverTest {
    @Test
    fun unknownTrackingCodeNeverGetsGuessedToCarrier() {
        val result = CarrierResolver.resolve("8721335813708", "EAN_13")
        assertEquals(ResolutionStatus.NEEDS_CARRIER_CONFIRMATION, result.status)
        assertEquals("8721335813708", result.normalizedCode)
        assertNull(result.detectedCarrier)
    }

    @Test
    fun alphanumericGlsTrackIdIsPreservedWithoutGuessing() {
        val code = "Z4EIOR5P"
        val result = CarrierResolver.resolve(code, "CODE_128")
        assertEquals(ResolutionStatus.NEEDS_CARRIER_CONFIRMATION, result.status)
        assertEquals(code, result.normalizedCode)
        assertNull(result.detectedCarrier)
    }

    @Test
    fun validAustrianPostIdentCodeIsDetectedUsingPublishedChecksum() {
        val code = "1041606105947440140304"
        val result = CarrierResolver.resolve(code, "CODE_128")
        assertEquals(ResolutionStatus.AUTO_DETECTED, result.status)
        assertEquals(code, result.normalizedCode)
        assertEquals("Österreichische Post", result.detectedCarrier)
    }

    @Test
    fun validAustrianPostIdentCodeCanAlsoBeRecognizedFromManualEntry() {
        val result = CarrierResolver.resolve("1041606105947440140304", "MANUAL")
        assertEquals(ResolutionStatus.AUTO_DETECTED, result.status)
        assertEquals("Österreichische Post", result.detectedCarrier)
    }

    @Test
    fun wrongAustrianPostChecksumNeverTriggersAutomaticDetection() {
        val result = CarrierResolver.resolve("1041606105947440140305", "CODE_128")
        assertEquals(ResolutionStatus.NEEDS_CARRIER_CONFIRMATION, result.status)
        assertNull(result.detectedCarrier)
    }

    @Test
    fun unsupportedSymbologyNeverTriggersAutomaticPostDetection() {
        val result = CarrierResolver.resolve("1041606105947440140304", "QR")
        assertEquals(ResolutionStatus.NEEDS_CARRIER_CONFIRMATION, result.status)
        assertNull(result.detectedCarrier)
    }

    @Test
    fun ambiguousAndUnverifiedExamplesNeverGetGuessed() {
        val examples = listOf("31220879741", "0400932541", "12345678901234")
        examples.forEach { code ->
            val result = CarrierResolver.resolve(code, "CODE_128")
            assertEquals(
                "Example $code must require explicit carrier confirmation",
                ResolutionStatus.NEEDS_CARRIER_CONFIRMATION,
                result.status
            )
            assertNull(result.detectedCarrier)
        }
    }

    @Test
    fun gs1ReferencePayloadIsRejected() {
        val result = CarrierResolver.resolve("]C1ABC123456789")
        assertEquals(ResolutionStatus.INVALID, result.status)
    }

    @Test
    fun blankCodeIsRejected() {
        assertEquals(ResolutionStatus.INVALID, CarrierResolver.resolve("   ").status)
    }

    @Test
    fun controlCharactersAreRejected() {
        assertEquals(ResolutionStatus.INVALID, CarrierResolver.resolve("123\n456").status)
    }

    @Test
    fun oversizedPayloadIsRejected() {
        assertEquals(ResolutionStatus.INVALID, CarrierResolver.resolve("A".repeat(2049)).status)
    }
}

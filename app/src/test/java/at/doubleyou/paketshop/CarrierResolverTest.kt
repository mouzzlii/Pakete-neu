package at.doubleyou.paketshop

import org.junit.Assert.assertEquals
import org.junit.Test

class CarrierResolverTest {
    @Test
    fun unknownTrackingCodeNeverGetsGuessedToCarrier() {
        val result = CarrierResolver.resolve("8721335813708", "EAN_13")
        assertEquals(ResolutionStatus.NEEDS_CARRIER_CONFIRMATION, result.status)
        assertEquals("8721335813708", result.normalizedCode)
    }

    @Test
    fun alphanumericCodeIsPreservedExactly() {
        val code = "Z4EIOR5P"
        val result = CarrierResolver.resolve(code, "CODE_128")
        assertEquals(ResolutionStatus.NEEDS_CARRIER_CONFIRMATION, result.status)
        assertEquals(code, result.normalizedCode)
    }

    @Test
    fun knownParcelExamplesAreNeverUsedAsUnverifiedAutoDetectionRules() {
        val examples = listOf(
            "31220879741",
            "1041606105947440140304",
            "0400932541"
        )
        examples.forEach { code ->
            val result = CarrierResolver.resolve(code)
            assertEquals(
                "Example $code must require explicit carrier confirmation",
                ResolutionStatus.NEEDS_CARRIER_CONFIRMATION,
                result.status
            )
            assertEquals(code, result.normalizedCode)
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

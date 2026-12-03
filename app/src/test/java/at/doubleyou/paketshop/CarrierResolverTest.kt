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
    fun knownHermesExampleWithPostLike22DigitStructureIsNeverAutoAssignedToPost() {
        val code = "1041606105947440140304"
        val result = CarrierResolver.resolve(code, "CODE_128")
        assertEquals(ResolutionStatus.NEEDS_CARRIER_CONFIRMATION, result.status)
        assertEquals(code, result.normalizedCode)
        assertNull(result.detectedCarrier)
    }

    @Test
    fun officialHermesTrackingExampleWithPostLike22DigitStructureIsNeverAutoAssignedToPost() {
        val code = "1041616123737650294004"
        val result = CarrierResolver.resolve(code, "CODE_128")
        assertEquals(ResolutionStatus.NEEDS_CARRIER_CONFIRMATION, result.status)
        assertEquals(code, result.normalizedCode)
        assertNull(result.detectedCarrier)
    }

    @Test
    fun numeric22DigitCodeRequiresConfirmationEvenWhenEnteredManually() {
        val result = CarrierResolver.resolve("1041606105947440140304", "MANUAL")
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
    fun knownGlsTrackIdGetsOnlyANonBindingHint() {
        val result = CarrierResolver.resolve("Z4EIOR5P", "CODE_128")
        assertEquals(ResolutionStatus.NEEDS_CARRIER_CONFIRMATION, result.status)
        assertNull(result.detectedCarrier)
        assertEquals("GLS", result.suggestedCarrier)
    }

    @Test
    fun documentedGlsElevenDigitParcelNumberGetsOnlyANonBindingHint() {
        val result = CarrierResolver.resolve("31220879741", "CODE_128")
        assertEquals(ResolutionStatus.NEEDS_CARRIER_CONFIRMATION, result.status)
        assertNull(result.detectedCarrier)
        assertEquals("GLS", result.suggestedCarrier)
    }

    @Test
    fun dpdCode128PayloadGetsOnlyANonBindingHint() {
        val result = CarrierResolver.resolve("A123456700001234567890123456", "CODE_128")
        assertEquals(ResolutionStatus.NEEDS_CARRIER_CONFIRMATION, result.status)
        assertNull(result.detectedCarrier)
        assertEquals("DPD", result.suggestedCarrier)
    }

    @Test
    fun dpdShapeInOtherSymbologyDoesNotGetHint() {
        val result = CarrierResolver.resolve("A123456700001234567890123456", "QR")
        assertEquals(ResolutionStatus.NEEDS_CARRIER_CONFIRMATION, result.status)
        assertNull(result.suggestedCarrier)
    }

    @Test
    fun upsOneZTrackingShapeGetsOnlyANonBindingHint() {
        val result = CarrierResolver.resolve("1Z999AA10123456784", "CODE_128")
        assertEquals(ResolutionStatus.NEEDS_CARRIER_CONFIRMATION, result.status)
        assertNull(result.detectedCarrier)
        assertEquals("UPS", result.suggestedCarrier)
    }

    @Test
    fun ordinaryEighteenCharacterCodeDoesNotGetUpsHint() {
        val result = CarrierResolver.resolve("999AA1012345678400", "CODE_128")
        assertEquals(ResolutionStatus.NEEDS_CARRIER_CONFIRMATION, result.status)
        assertNull(result.suggestedCarrier)
    }

    @Test
    fun ambiguousTenDigitCodeDoesNotGetGlsHint() {
        val result = CarrierResolver.resolve("0400932541", "CODE_128")
        assertEquals(ResolutionStatus.NEEDS_CARRIER_CONFIRMATION, result.status)
        assertNull(result.detectedCarrier)
        assertNull(result.suggestedCarrier)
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

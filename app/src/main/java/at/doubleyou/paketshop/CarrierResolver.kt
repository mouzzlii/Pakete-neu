package at.doubleyou.paketshop

enum class ResolutionStatus {
    NEEDS_CARRIER_CONFIRMATION,
    INVALID
}

data class CarrierResolution(
    val status: ResolutionStatus,
    val normalizedCode: String = "",
    val reason: String = ""
)

/**
 * Deliberately fail-closed. No carrier is inferred from code length or a guessed prefix.
 * Automatic rules may only be added with verified, provider-specific sample evidence.
 */
object CarrierResolver {
    private const val MAX_CODE_LENGTH = 2048

    fun resolve(rawValue: String?, symbology: String? = null): CarrierResolution {
        val code = rawValue?.trim().orEmpty()
        if (code.isEmpty()) {
            return CarrierResolution(ResolutionStatus.INVALID, reason = "Kein lesbarer Code.")
        }
        if (code.length > MAX_CODE_LENGTH) {
            return CarrierResolution(ResolutionStatus.INVALID, reason = "Der Code ist zu lang.")
        }
        if (code.any { it.isISOControl() }) {
            return CarrierResolution(ResolutionStatus.INVALID, reason = "Der Code enthält ungültige Steuerzeichen.")
        }
        // GS1-128 application identifier payloads are not accepted as shipment IDs.
        if (code.startsWith("]C1", ignoreCase = true)) {
            return CarrierResolution(
                ResolutionStatus.INVALID,
                reason = "GS1-128-Referenzcode ist keine bestätigte Paket-Sendungsnummer."
            )
        }
        return CarrierResolution(
            status = ResolutionStatus.NEEDS_CARRIER_CONFIRMATION,
            normalizedCode = code,
            reason = "Paketdienst muss bestätigt werden."
        )
    }
}

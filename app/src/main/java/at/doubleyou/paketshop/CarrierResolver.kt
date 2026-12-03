package at.doubleyou.paketshop

enum class ResolutionStatus {
    AUTO_DETECTED,
    NEEDS_CARRIER_CONFIRMATION,
    INVALID
}

data class CarrierResolution(
    val status: ResolutionStatus,
    val normalizedCode: String = "",
    val reason: String = "",
    val detectedCarrier: String? = null
)

/**
 * Fail-closed carrier detection.
 *
 * A 22-digit numeric code with the Austrian Post layout and checksum is not
 * sufficient to identify the carrier: official Hermes tracking examples use
 * the same overlapping structure. Keep carrier assignment manual until a
 * verified carrier-specific discriminator is available.
 */
object CarrierResolver {
    private const val MAX_CODE_LENGTH = 2048

    fun resolve(
        rawValue: String?,
        @Suppress("UNUSED_PARAMETER") symbology: String? = null
    ): CarrierResolution {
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
            reason = "Paketdienst muss bestätigt werden. Barcodeformat und Prüfziffer reichen nicht für eine eindeutige Zuordnung."
        )
    }
}

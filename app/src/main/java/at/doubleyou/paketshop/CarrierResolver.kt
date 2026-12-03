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
    val detectedCarrier: String? = null,
    val suggestedCarrier: String? = null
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

        // Format hints are advisory only. Never preselect or auto-route a carrier:
        // customer references and other carrier identifiers can overlap.
        val glsShape = (code.length == 8 && code.any(Char::isLetter) && code.all(Char::isLetterOrDigit)) ||
            (code.length in 11..12 && code.all(Char::isDigit))
        // DPD's documented Code 128 payload contains 28 characters:
        // ID(1) + postcode(7) + tracking(14) + service(3) + country(3).
        val dpdShape = symbology.equals("CODE_128", ignoreCase = true) &&
            code.matches(Regex("[A-Z0-9]{12}[0-9]{16}"))
        // UPS standard tracking IDs are 1Z followed by 16 alphanumeric characters.
        val upsShape = code.matches(Regex("1Z[A-Z0-9]{16}", RegexOption.IGNORE_CASE))
        val suggestedCarrier = when {
            glsShape -> "GLS"
            dpdShape -> "DPD"
            upsShape -> "UPS"
            else -> null
        }
        val hint = when (suggestedCarrier) {
            "GLS" -> "Codeformat passt zu einer GLS-TrackID oder GLS-Paketnummer."
            "DPD" -> "Codeformat passt zum dokumentierten DPD-Code-128-Label."
            "UPS" -> "Codeformat passt zu einer UPS-1Z-Sendungsnummer."
            else -> "Paketdienst muss bestätigt werden. Barcodeformat und Prüfziffer reichen nicht für eine eindeutige Zuordnung."
        }
        return CarrierResolution(
            status = ResolutionStatus.NEEDS_CARRIER_CONFIRMATION,
            normalizedCode = code,
            reason = "$hint Bitte Paketdienst bestätigen.",
            suggestedCarrier = suggestedCarrier
        )
    }
}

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
 * The Austrian Post rule follows its published July 2025 business-label manual:
 * 22-digit IdentCode, partner ID 10, documented PPC and Modulo-10 3/1 checksum.
 * Other carriers are not inferred from length or guessed prefixes.
 */
object CarrierResolver {
    private const val MAX_CODE_LENGTH = 2048
    private const val AUSTRIAN_POST = "Österreichische Post"
    private val AUSTRIAN_POST_PRODUCT_CODES = setOf("01", "02", "07", "08", "10", "12", "30", "39")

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

        if (isAustrianPostIdentCode(code, symbology)) {
            return CarrierResolution(
                status = ResolutionStatus.AUTO_DETECTED,
                normalizedCode = code,
                reason = "Österreichische Post anhand IdentCode-Struktur und Prüfziffer erkannt.",
                detectedCarrier = AUSTRIAN_POST
            )
        }

        return CarrierResolution(
            status = ResolutionStatus.NEEDS_CARRIER_CONFIRMATION,
            normalizedCode = code,
            reason = "Paketdienst muss bestätigt werden."
        )
    }

    private fun isAustrianPostIdentCode(code: String, symbology: String?): Boolean {
        if (symbology != "CODE_128" && symbology != "MANUAL") return false
        if (code.length != 22 || code.any { !it.isDigit() } || !code.startsWith("10")) return false

        val productCode = code.substring(15, 17)
        if (productCode !in AUSTRIAN_POST_PRODUCT_CODES) return false

        val weightedSum = code.take(21).mapIndexed { index, char ->
            char.digitToInt() * if (index % 2 == 0) 3 else 1
        }.sum()
        val expectedChecksum = (10 - (weightedSum % 10)) % 10
        return code.last().digitToInt() == expectedChecksum
    }
}

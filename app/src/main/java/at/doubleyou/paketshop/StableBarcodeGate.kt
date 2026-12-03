package at.doubleyou.paketshop

/**
 * Accepts a decoded value only after it has appeared identically in consecutive
 * analyzed frames. This reduces one-frame false reads from motion or glare.
 */
internal class StableBarcodeGate(
    private val requiredMatches: Int = 2
) {
    private var previousValue: String = ""
    private var consecutiveMatches: Int = 0

    init {
        require(requiredMatches >= 1) { "requiredMatches must be at least one" }
    }

    fun accept(rawValue: String?): Boolean {
        val value = rawValue?.trim().orEmpty()
        if (value.isEmpty()) {
            reset()
            return false
        }
        if (value == previousValue) {
            consecutiveMatches += 1
        } else {
            previousValue = value
            consecutiveMatches = 1
        }
        return consecutiveMatches >= requiredMatches
    }

    fun reset() {
        previousValue = ""
        consecutiveMatches = 0
    }
}

/**
 * Never choose an arbitrary barcode when a label contains multiple distinct
 * decoded values. The user can move closer to isolate the intended shipment code.
 */
internal fun distinctBarcodeValues(values: Iterable<String?>): List<String> =
    values.mapNotNull { it?.trim()?.takeIf(String::isNotEmpty) }.distinct()

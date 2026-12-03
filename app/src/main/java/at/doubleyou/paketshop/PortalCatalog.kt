package at.doubleyou.paketshop

/**
 * Only the five parcel partners explicitly in the agreed Austrian shop scope.
 * URLs point to official business-facing portals/login entry points, not consumer tracking pages.
 */
object PortalCatalog {
    val carriers = listOf(
        "Österreichische Post",
        "Hermes",
        "DPD",
        "GLS",
        "UPS"
    )

    private val businessPortals = mapOf(
        "Österreichische Post" to "https://ella.post.at/",
        "Hermes" to "https://www.myhermes.at/geschaeftskunden/uebersicht/",
        "DPD" to "https://business.dpd.at/",
        "GLS" to "https://gls-group.com/authenticate?allowed_locales=en-AT%2Cde-AT&locale=de-AT",
        "UPS" to "https://www.ups.com/at/de/business-solutions/business-shipping-tools"
    )

    fun businessPortal(carrier: String): String? = businessPortals[carrier]
}

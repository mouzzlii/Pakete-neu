package at.doubleyou.paketshop

object PortalCatalog {
    val carriers = listOf(
        "Österreichische Post",
        "Hermes",
        "DPD",
        "GLS",
        "UPS",
        "DHL",
        "FedEx",
        "Sonstige"
    )

    private val businessPortals = mapOf(
        "Österreichische Post" to "https://plc.post.at/",
        "Hermes" to "https://www.myhermes.at/geschaeftskunden/uebersicht/",
        "DPD" to "https://business.dpd.at/",
        "GLS" to "https://gls-one.at/",
        "UPS" to "https://www.ups.com/at/de/business-solutions/business-shipping-tools/ups-campuship",
        "DHL" to "https://www.dhl.com/at-de/home/anmelden.html",
        "FedEx" to "https://www.fedex.com/de-at/shipping-tools/online-shipping.html"
    )

    fun businessPortal(carrier: String): String? = businessPortals[carrier]
}

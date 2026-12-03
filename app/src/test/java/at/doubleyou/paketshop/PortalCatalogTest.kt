package at.doubleyou.paketshop

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertNotNull
import org.junit.Test

class PortalCatalogTest {
    @Test
    fun onlyApprovedAustrianParcelPartnersAreSelectable() {
        assertEquals(
            listOf("Österreichische Post", "Hermes", "DPD", "GLS", "UPS"),
            PortalCatalog.carriers
        )
    }

    @Test
    fun everyApprovedPartnerHasABusinessPortal() {
        PortalCatalog.carriers.forEach { carrier ->
            assertNotNull("Missing business portal for $carrier", PortalCatalog.businessPortal(carrier))
        }
    }

    @Test
    fun unapprovedPartnersCannotBeRouted() {
        assertNull(PortalCatalog.businessPortal("DHL"))
        assertNull(PortalCatalog.businessPortal("FedEx"))
        assertNull(PortalCatalog.businessPortal("Sonstige"))
    }

    @Test
    fun portalUrlsAreHttps() {
        PortalCatalog.carriers.forEach { carrier ->
            assertEquals(true, PortalCatalog.businessPortal(carrier)?.startsWith("https://") == true)
        }
    }
}

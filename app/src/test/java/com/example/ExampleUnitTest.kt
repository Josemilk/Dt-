package com.example

import com.example.data.AppCategories
import com.example.data.CubaGeography
import com.example.ui.components.extractEightCubanDigits
import com.example.ui.components.formatCubanPhone
import com.example.util.ExternalIntents
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun cubaProvincesAndMunicipalities_areCompleteAndDisjointPerProvince() {
        assertEquals(16, CubaGeography.provinces.size)
        assertEquals(15, CubaGeography.municipalitiesFor("La Habana").size)
        assertEquals(11, CubaGeography.municipalitiesFor("Pinar del Río").size)
        assertEquals(1, CubaGeography.municipalitiesFor("Isla de la Juventud").size)
        assertTrue(CubaGeography.municipalitiesFor("Santiago de Cuba").contains("Palma Soriano"))
        assertFalse(CubaGeography.municipalitiesFor("Matanzas").contains("Trinidad"))
        assertTrue(CubaGeography.municipalitiesFor("Sancti Spíritus").contains("Trinidad"))
    }

    @Test
    fun categoriesAndUnits_matchRequirements() {
        assertEquals(11, AppCategories.businessCategories.size)
        assertEquals(11, AppCategories.productCategories.size)
        assertEquals(6, AppCategories.measureUnits.size)
    }

    @Test
    fun cubanPhoneFormatting_extractsAndFormatsEightDigitsWithPrefix53() {
        assertEquals("51234567", extractEightCubanDigits("+53 51234567"))
        assertEquals("51234567", extractEightCubanDigits("5351234567"))
        assertEquals("51234567", extractEightCubanDigits("51234567"))
        assertEquals("+53 51234567", formatCubanPhone("51234567"))
        assertEquals("+53 51234567", formatCubanPhone("51-23-45-67-99"))
    }

    @Test
    fun googleMapsUrlBuilder_generatesCoordinateAndFallbackUrls() {
        val coordUrl = ExternalIntents.buildGoogleMapsUrl(
            latitude = 23.1136,
            longitude = -82.3666,
            label = "Café Habana",
            fallbackAddress = "Calle 23"
        )
        assertEquals("https://www.google.com/maps/search/?api=1&query=23.1136,-82.3666", coordUrl)

        val fallbackUrl = ExternalIntents.buildGoogleMapsUrl(
            latitude = null,
            longitude = null,
            label = "Café Habana",
            fallbackAddress = "Calle 23"
        )
        assertTrue(fallbackUrl.startsWith("https://www.google.com/maps/search/?api=1&query="))
        assertTrue(fallbackUrl.contains("Cuba"))
    }
}




package com.inventsolutions.cineverse.core.preferences

import org.junit.Assert.assertEquals
import org.junit.Test

class ThemeModeTest {

    @Test
    fun unknownOrMissingPreferenceFallsBackToSystem() {
        assertEquals(ThemeMode.SYSTEM, ThemeMode.fromPreference(null))
        assertEquals(ThemeMode.SYSTEM, ThemeMode.fromPreference("unsupported"))
    }

    @Test
    fun mapsStoredValuesToThemeModes() {
        assertEquals(ThemeMode.SYSTEM, ThemeMode.fromPreference("system"))
        assertEquals(ThemeMode.LIGHT, ThemeMode.fromPreference("light"))
        assertEquals(ThemeMode.DARK, ThemeMode.fromPreference("dark"))
    }
}

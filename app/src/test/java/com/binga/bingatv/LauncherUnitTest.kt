package com.binga.bingatv

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LauncherUnitTest {

    @Test
    fun testFavoriteKeywordsMatching() {
        val favourites = listOf(
            "youtube",
            "netflix",
            "spotify",
            "streamflix",
            "youcine",
            "playfy"
        )

        val appName1 = "YouTube TV"
        val appName2 = "Spotify Music"
        val appName3 = "Random Calculator"

        assertTrue(favourites.any { appName1.lowercase().contains(it) })
        assertTrue(favourites.any { appName2.lowercase().contains(it) })
        assertTrue(favourites.none { appName3.lowercase().contains(it) })
    }

    @Test
    fun testFavoriteSortingOrder() {
        val favourites = listOf(
            "youtube",
            "netflix",
            "spotify",
            "streamflix",
            "youcine",
            "playfy"
        )

        val installedAppNames = listOf("Spotify", "Netflix", "YouTube")

        val sorted = installedAppNames.sortedBy { app ->
            favourites.indexOfFirst { app.lowercase().contains(it) }
        }

        assertEquals(listOf("YouTube", "Netflix", "Spotify"), sorted)
    }
}

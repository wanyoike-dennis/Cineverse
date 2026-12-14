package com.inventsolutions.cineverse.feature.settings.presentation

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollTo
import org.junit.Rule
import org.junit.Test

class AboutPrivacyScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun aboutScreenShowsRequiredTmdbAttributionNotice() {
        composeRule.setContent {
            AboutScreen(onBack = {})
        }

        composeRule.onNodeWithText(
            "This product uses the TMDB API but is not endorsed or certified by TMDB."
        ).assertIsDisplayed()
    }

    @Test
    fun privacyScreenExplainsLocalCollectionsAndTmdbRequests() {
        composeRule.setContent {
            PrivacyScreen(onBack = {})
        }

        composeRule.onNodeWithText("No Cineverse account required").assertIsDisplayed()
        composeRule.onNodeWithText("Information stored on your device").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Information sent to TMDB").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Your choices").performScrollTo().assertIsDisplayed()
    }
}

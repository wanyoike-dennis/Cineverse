package com.inventsolutions.cineverse.feature.settings.presentation

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.inventsolutions.cineverse.core.designsystem.theme.CineverseTheme
import com.inventsolutions.cineverse.testing.ComposeTestActivity
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AboutPrivacyScreenTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComposeTestActivity>()

    @Test
    fun aboutScreenShowsRequiredTmdbAttributionNotice() {
        composeRule.setContent {
            CineverseTheme {
                AboutScreen(onBack = {})
            }
        }

        composeRule.onNodeWithText(
            "This product uses the TMDB API but is not endorsed or certified by TMDB."
        ).assertIsDisplayed()
    }

    @Test
    fun privacyScreenExplainsLocalCollectionsAndTmdbRequests() {
        composeRule.setContent {
            CineverseTheme {
                PrivacyScreen(onBack = {})
            }
        }

        composeRule.onNodeWithText("No Cineverse account required").assertIsDisplayed()
        composeRule.onNodeWithText("Information stored on your device").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Information sent to TMDB").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Your choices").performScrollTo().assertIsDisplayed()
    }
}

package com.inventsolutions.cineverse.core.designsystem.components

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.inventsolutions.cineverse.core.designsystem.theme.CineverseTheme
import com.inventsolutions.cineverse.core.navigation.AppDestination
import com.inventsolutions.cineverse.testing.ComposeTestActivity
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class CineverseBottomBarTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComposeTestActivity>()

    @Test
    fun displaysNavigationLabelsAndNavigatesToSelectedDestination() {
        var selectedRoute: String? = null

        composeRule.setContent {
            CineverseTheme {
                CineverseBottomBar(
                    currentRoute = AppDestination.Home,
                    onDestinationClick = { selectedRoute = it }
                )
            }
        }

        composeRule.onNodeWithText("Home").assertIsDisplayed()
        composeRule.onNodeWithText("Search").assertIsDisplayed()
        composeRule.onNodeWithText("My List").assertIsDisplayed()
        composeRule.onNodeWithText("Settings").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Explore").assertIsDisplayed()

        composeRule.onNodeWithContentDescription("Search").performClick()
        composeRule.runOnIdle {
            assertEquals(AppDestination.Search, selectedRoute)
        }
    }
}

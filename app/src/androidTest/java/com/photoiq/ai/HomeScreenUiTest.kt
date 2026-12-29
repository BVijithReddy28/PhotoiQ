package com.photoiq.ai

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.photoiq.ai.core.theme.PhotoIQTheme
import com.photoiq.ai.data.repository.PhotographyCatalog
import com.photoiq.ai.presentation.home.HomeScreen
import org.junit.Rule
import org.junit.Test

class HomeScreenUiTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun homeScreenDisplaysBrandHeadlineActionCardsAndCreatorCredit() {
        composeRule.setContent {
            PhotoIQTheme {
                HomeScreen(
                    recentShots = emptyList(),
                    hasMediaPermission = false,
                    dailyTip = PhotographyCatalog.dailyTips.first(),
                    unreadTipBadge = true,
                    onRequestMediaPermission = {},
                    onOpenCamera = {},
                    onOpenAskAi = {},
                    onOpenPoseDirector = {},
                    onOpenSceneGuide = {},
                    onOpenStudio = {},
                    onOpenGallery = {},
                    onOpenSettings = {},
                    onOpenMode = {},
                    onOpenPhoto = {},
                    onTipInteracted = {}
                )
            }
        }

        composeRule.onNodeWithText("Capture").assertIsDisplayed()
        composeRule.onNodeWithText("Better Photos").assertIsDisplayed()
        composeRule.onNodeWithText("AI Camera").assertIsDisplayed()
        composeRule.onNodeWithText("Ask AI").assertIsDisplayed()
        composeRule.onNodeWithText("Use the Rule of Thirds").assertIsDisplayed()
        composeRule.onNodeWithText("Designed & Developed by B. Vijith Reddy").assertIsDisplayed()
    }
}

package com.example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class MainActivityLaunchRobolectricTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun `main activity separates videos and songs tabs with no library tab`() {
        composeRule.mainClock.autoAdvance = false
        composeRule.mainClock.advanceTimeBy(250L)
        composeRule.waitForIdle()
        composeRule.onNodeWithText("CRYSTAL GLASS • HI-FI & 4K").assertIsDisplayed()

        composeRule.mainClock.advanceTimeBy(1400L)
        composeRule.waitForIdle()

        // Videos tab is start destination; Songs are not mixed here
        composeRule.onNodeWithTag("videos_screen_root").assertIsDisplayed()
        composeRule.onNodeWithTag("quick_pick_video").assertIsDisplayed()
        composeRule.onNodeWithTag("videos_search_input").assertIsDisplayed()
        assert(composeRule.onAllNodesWithTag("nav_LibraryRoute").fetchSemanticsNodes().isEmpty())

        // Switch to Songs tab: shows Songs UI + built-in sample songs only
        composeRule.onNodeWithTag("nav_SongsRoute").performClick()
        composeRule.mainClock.advanceTimeBy(300L)
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("songs_screen_root").assertIsDisplayed()
        composeRule.onNodeWithTag("quick_pick_audio").assertIsDisplayed()
        composeRule.onNodeWithTag("songs_search_input").assertIsDisplayed()

        // Switch to Playlists tab
        composeRule.onNodeWithTag("nav_PlaylistsRoute").performClick()
        composeRule.mainClock.advanceTimeBy(300L)
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("create_playlist_btn").assertIsDisplayed()

        // Switch to Equalizer tab
        composeRule.onNodeWithTag("nav_EqualizerRoute").performClick()
        composeRule.mainClock.advanceTimeBy(300L)
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("eq_master_switch").assertIsDisplayed()

        // Switch to Settings tab
        composeRule.onNodeWithTag("nav_SettingsRoute").performClick()
        composeRule.mainClock.advanceTimeBy(300L)
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("language_picker_card").assertIsDisplayed()
        composeRule.onNodeWithTag("settings_media_sources_card").assertIsDisplayed()

        // Switch back to Videos tab
        composeRule.onNodeWithTag("nav_VideosRoute").performClick()
        composeRule.mainClock.advanceTimeBy(300L)
        composeRule.waitForIdle()
        assert(composeRule.onAllNodesWithTag("videos_screen_root").fetchSemanticsNodes().isNotEmpty())
    }
}

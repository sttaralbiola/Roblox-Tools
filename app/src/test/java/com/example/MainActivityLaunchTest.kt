package com.example

import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class MainActivityLaunchTest {

  @get:Rule
  val composeRule = createAndroidComposeRule<MainActivity>()

  @Test
  fun launchesAndNavigatesAllTabsAndSubTabsWithoutCrash() {
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("warning_ack_checkbox").performClick()
    composeRule.onNodeWithTag("acknowledge_warning_button").performClick()
    composeRule.waitForIdle()

    // Tools tab + every sub-tab
    composeRule.onNodeWithTag("nav_tools").performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("tools_tab_economy").performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("tools_tab_friends").performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("tools_tab_requests").performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("tools_tab_groups").performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("tools_tab_utils").performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("tools_tab_lookup").performClick()
    composeRule.waitForIdle()

    // Changers, Auto, Safety, Vault
    composeRule.onNodeWithTag("nav_changers").performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("nav_auto").performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("nav_safety").performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("nav_vault").performClick()
    composeRule.waitForIdle()

    // Open & close connect cookie sheet
    composeRule.onNodeWithTag("hero_connect_cookie_button").performClick()
    composeRule.waitForIdle()
    composeRule.mainClock.advanceTimeBy(500L)
    composeRule.waitForIdle()
  }
}

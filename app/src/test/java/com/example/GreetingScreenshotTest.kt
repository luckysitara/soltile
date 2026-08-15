package com.example

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import com.example.data.db.UserStats
import com.example.ui.components.TopBar
import com.example.ui.theme.MyApplicationTheme
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = RobolectricDeviceQualifiers.Pixel8, sdk = [36])
class GreetingScreenshotTest {

  @get:Rule val composeTestRule = createComposeRule()

  @Test
  fun topbar_screenshot() {
    composeTestRule.setContent {
      MyApplicationTheme {
        TopBar(
          userStats = UserStats(
            id = 1,
            coins = 1500,
            diamonds = 45,
            playerLevel = 5,
            currentExp = 250,
            seekerWalletAddress = "SKR123456789seek",
            seekerUsername = "maestro.skr",
            isSeekerConnected = true
          ),
          onSettingsClick = {},
          onProfileClick = {},
          onSeekerClick = {}
        )
      }
    }

    composeTestRule.onRoot().captureRoboImage(filePath = "src/test/screenshots/topbar.png")
  }
}


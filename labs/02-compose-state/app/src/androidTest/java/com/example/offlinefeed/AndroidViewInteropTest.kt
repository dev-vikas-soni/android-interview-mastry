package com.example.offlinefeed

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.example.offlinefeed.ui.LegacyStatusBridge
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.isDisplayed
import androidx.test.espresso.matcher.ViewMatchers.withText
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

/** Uses a clean Activity so the test owns the only Compose setContent call. */
class AndroidViewInteropTest {
    @get:Rule val compose = createAndroidComposeRule<InteropTestActivity>()

    @Test fun bridgeUpdatesFromComposeStateAndReleasesWhenRemoved() {
        val status = mutableStateOf("Legacy: loading")
        val showLegacyView = mutableStateOf(true)
        var releaseCount = 0

        compose.setContent {
            Column {
                if (showLegacyView.value) {
                    LegacyStatusBridge(
                        status = status.value,
                        modifier = Modifier.fillMaxWidth().heightIn(min = 24.dp),
                        onReleased = { releaseCount += 1 },
                    )
                }
                Button(onClick = { showLegacyView.value = false }) {
                    Text("Remove legacy view")
                }
            }
        }

        onView(withText("Legacy: loading")).check(matches(isDisplayed()))
        compose.runOnIdle { status.value = "Legacy: loaded" }
        onView(withText("Legacy: loaded")).check(matches(isDisplayed()))

        compose.onNodeWithText("Remove legacy view").performClick()
        compose.runOnIdle { assertEquals(1, releaseCount) }
    }
}

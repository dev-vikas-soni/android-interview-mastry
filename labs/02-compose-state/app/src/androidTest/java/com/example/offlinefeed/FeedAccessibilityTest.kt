package com.example.offlinefeed

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.assertDoesNotExist
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.example.offlinefeed.ui.LegacyStatusBridge
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class FeedAccessibilityTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()

    @Test fun primaryScreenAndSearchHaveAccessibleLabels() {
        compose.onNodeWithText("Offline-first feed").assertIsDisplayed()
        compose.onNodeWithText("Search post titles").assertIsDisplayed()
        compose.onNodeWithText("Refresh", substring = true).assertIsDisplayed()
    }

    @Test fun visibleClickTargetsExposeReadableTextOrDescription() {
        compose.waitForIdle()
        val buttons = compose.onAllNodes(hasClickAction()).fetchSemanticsNodes().filter { node ->
            node.config.contains(SemanticsProperties.Role) &&
                node.config[SemanticsProperties.Role] == Role.Button
        }
        assertTrue("Expected at least one accessible button", buttons.isNotEmpty())
        buttons.forEach { node ->
            val hasText = node.config.contains(SemanticsProperties.Text) &&
                node.config[SemanticsProperties.Text].isNotEmpty()
            val hasDescription = node.config.contains(SemanticsProperties.ContentDescription) &&
                node.config[SemanticsProperties.ContentDescription].isNotEmpty()
            assertTrue(
                "Button must expose text or contentDescription: $node, config=${node.config}",
                hasText || hasDescription,
            )
        }
    }

    @Test fun androidViewBridgeUpdatesAndReleasesLegacyView() {
        val status = mutableStateOf("Legacy: loading")
        val showLegacyView = mutableStateOf(true)
        var releaseCount = 0

        compose.setContent {
            Column {
                if (showLegacyView.value) {
                    LegacyStatusBridge(
                        status = status.value,
                        onReleased = { releaseCount += 1 },
                    )
                }
                Button(onClick = { showLegacyView.value = false }) {
                    Text("Remove legacy view")
                }
            }
        }

        compose.onNodeWithText("Legacy: loading").assertIsDisplayed()
        compose.runOnIdle { status.value = "Legacy: loaded" }
        compose.onNodeWithText("Legacy: loaded").assertIsDisplayed()
        compose.onNodeWithText("Legacy: loading").assertDoesNotExist()

        compose.onNodeWithText("Remove legacy view").performClick()
        compose.runOnIdle { assertEquals(1, releaseCount) }
    }
}

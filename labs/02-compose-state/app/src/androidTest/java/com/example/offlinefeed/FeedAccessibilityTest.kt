package com.example.offlinefeed

import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.assertDoesNotExist
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText\nimport androidx.compose.ui.test.performClick
import org.junit.Assert.assertEquals\nimport org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test\nimport com.example.offlinefeed.ui.LegacyStatusBridge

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
            node.config.contains(SemanticsProperties.Role) && node.config[SemanticsProperties.Role] == Role.Button
        }
        assertTrue("Expected at least one accessible button", buttons.isNotEmpty())
        buttons.forEach { node ->
            val hasText = node.config.contains(SemanticsProperties.Text) && node.config[SemanticsProperties.Text].isNotEmpty()
            val hasDescription = node.config.contains(SemanticsProperties.ContentDescription) && node.config[SemanticsProperties.ContentDescription].isNotEmpty()
            val isLabeledEditableControl = node.config.contains(SemanticsProperties.EditableText)
            assertTrue("Button must expose text or contentDescription: $node, config=${node.config}", hasText || hasDescription)
        }
    }
}

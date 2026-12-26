package com.example.app.compose

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.junit4.ComposeTestRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag

/** EN The text of the element with this tag, if the screen shows one. PT O texto do elemento com esta tag, se houver. */
internal fun ComposeTestRule.textOrNull(tag: String): String? =
    onAllNodesWithTag(tag).fetchSemanticsNodes().singleOrNull()
        ?.config?.get(SemanticsProperties.Text)?.joinToString("")

/** EN The first "12.3 dp" or "12.3 px" in that text. PT O primeiro "12.3 dp" ou "12.3 px" nesse texto. */
internal fun ComposeTestRule.number(tag: String): Float {
    onNodeWithTag(tag).assertExists()
    val text = checkNotNull(textOrNull(tag))
    return checkNotNull(Regex("""(\d+\.\d) (dp|px)""").find(text)) { text }.groupValues[1].toFloat()
}

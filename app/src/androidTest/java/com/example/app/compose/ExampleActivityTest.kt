package com.example.app.compose

import android.content.Intent
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ActivityScenario
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.withSubstring
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

/**
 * EN Opens the sample and checks every feature it promises, in the minified app.
 * PT Abre o exemplo e confere cada recurso prometido, no app minificado.
 */
class ExampleActivityTest {

    @get:Rule
    val rule = createAndroidComposeRule<ExampleActivity>()

    private val instrumentation = InstrumentationRegistry.getInstrumentation()

    @After
    fun restoreFontScale() = setSystemFontScale("1.0")

    @Test
    fun showsEveryStrategyCustomJsonAndPhysicalUnits() {
        val strategies = listOf(
            "Scaled (default)", "Percent", "Power", "Auto", "Logarithmic", "Fluid",
            "Interpolated", "Diagonal", "Perimeter", "Fit", "Fill", "Density"
        )
        (strategies + listOf("sampleBrand", "sampleHud")).forEach { assertTrue(it, number("value:$it") > 0f) }

        // 2 cm = 20 mm and 1 inch = 25.4 mm; the screen shows one decimal.
        val tenMm = number("value:10.mm")
        assertEquals(2f * tenMm, number("value:2.cm"), 0.2f)
        assertEquals(2.54f * tenMm, number("value:1.inch"), 0.3f)
        assertEquals(2.4f * tenMm, number("value:48 mm diameter → radius"), 0.3f)
    }

    @Test
    fun textFollowsIgnoresOrLimitsTheSystemFontSize() {
        val ssp = number("text:ssp")
        val sem = number("text:sem")
        val csp = number("text:csp")

        setSystemFontScale("2.0")
        rule.waitUntil(timeoutMillis = 20_000) { textOrNull("fontScale") == "Font scale: 2.0" }

        // Android 14+ enlarges big text by less than the chosen scale, so only the order is exact.
        val largeSsp = number("text:ssp")
        val largeCsp = number("text:csp")
        assertTrue("ssp $ssp → $largeSsp", largeSsp > ssp * 1.4f)
        assertEquals("sem", sem, number("text:sem"), sem * 0.1f)
        assertTrue("csp $csp → $largeCsp", largeCsp > csp && largeCsp < largeSsp)
    }

    @Test
    fun recalculatesWhenTheScreenRotates() {
        val portrait = number("value:rotate")
        rule.onNodeWithText("Turn to landscape").performScrollTo().performClick()
        rule.waitUntil(timeoutMillis = 20_000) { textOrNull("window")?.startsWith("Landscape") == true }
        assertEquals(2f * portrait, number("value:rotate"), 0.2f)
    }

    @Test
    fun opensTheViewScreens() {
        val context = instrumentation.targetContext
        listOf("com.example.app.kotlin.ExampleActivity", "com.example.app.java.ExampleActivity").forEach { name ->
            val intent = Intent().setClassName(context, name).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            ActivityScenario.launch<android.app.Activity>(intent).use {
                onView(withSubstring("9. Custom JSON")).check(matches(withSubstring("8. Density — 48")))
            }
        }
    }

    private fun textOrNull(tag: String): String? =
        rule.onAllNodesWithTag(tag).fetchSemanticsNodes().singleOrNull()
            ?.config?.get(SemanticsProperties.Text)?.joinToString("")

    private fun number(tag: String): Float {
        rule.onNodeWithTag(tag).assertExists()
        val text = checkNotNull(textOrNull(tag))
        return checkNotNull(Regex("""(\d+\.\d) (dp|px)""").find(text)) { text }.groupValues[1].toFloat()
    }

    private fun setSystemFontScale(scale: String) {
        instrumentation.uiAutomation.executeShellCommand("settings put system font_scale $scale").close()
    }
}

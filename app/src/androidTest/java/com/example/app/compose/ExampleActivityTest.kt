package com.example.app.compose

import android.os.ParcelFileDescriptor
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.platform.app.InstrumentationRegistry
import com.example.app.HangGuard
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

/**
 * EN Opens the sample and checks every feature it promises, in the minified app.
 * PT Abre o exemplo e confere cada recurso prometido, no app minificado.
 */
class ExampleActivityTest {

    @get:Rule(order = 0)
    val hangGuard = HangGuard()

    @get:Rule(order = 1)
    val rule = createAndroidComposeRule<ExampleActivity>()

    private val instrumentation = InstrumentationRegistry.getInstrumentation()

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

        try {
            setSystemFontScale("2.0")

            // Android 14+ enlarges big text by less than the chosen scale, so only the order is exact.
            val largeSsp = number("text:ssp")
            val largeCsp = number("text:csp")
            assertTrue("ssp $ssp → $largeSsp", largeSsp > ssp * 1.4f)
            assertEquals("sem", sem, number("text:sem"), sem * 0.1f)
            assertTrue("csp $csp → $largeCsp", largeCsp > csp && largeCsp < largeSsp)
        } finally {
            setSystemFontScale("1.0")
        }
    }

    @Test
    fun recalculatesWhenTheScreenRotates() {
        val portrait = number("value:rotate")
        rule.onNodeWithText("Turn to landscape").performScrollTo().performClick()
        rule.waitUntil(timeoutMillis = 20_000) { textOrNull("window")?.startsWith("Landscape") == true }
        assertEquals(2f * portrait, number("value:rotate"), 0.2f)
    }

    private fun textOrNull(tag: String): String? =
        rule.onAllNodesWithTag(tag).fetchSemanticsNodes().singleOrNull()
            ?.config?.get(SemanticsProperties.Text)?.joinToString("")

    private fun number(tag: String): Float {
        rule.onNodeWithTag(tag).assertExists()
        val text = checkNotNull(textOrNull(tag))
        return checkNotNull(Regex("""(\d+\.\d) (dp|px)""").find(text)) { text }.groupValues[1].toFloat()
    }

    /**
     * EN Returns only when the screen shows the new scale. The system recreates the activity for it, so the
     *    test must not end, and close the activity, in the middle of that.
     * PT Só retorna quando a tela mostra a nova escala. O sistema recria a activity para isso, então o teste
     *    não pode terminar, e fechar a activity, no meio do processo.
     */
    private fun setSystemFontScale(scale: String) {
        val output = instrumentation.uiAutomation.executeShellCommand("settings put system font_scale $scale")
        ParcelFileDescriptor.AutoCloseInputStream(output).use { it.readBytes() }
        rule.waitUntil(timeoutMillis = 20_000) { textOrNull("fontScale") == "Font scale: $scale" }
    }
}

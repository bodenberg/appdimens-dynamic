package com.example.app.compose

import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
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

    @Test
    fun showsEveryStrategyCustomJsonAndPhysicalUnits() {
        val strategies = listOf(
            "Scaled (default)", "Percent", "Power", "Auto", "Logarithmic", "Fluid",
            "Interpolated", "Diagonal", "Perimeter", "Fit", "Fill", "Density"
        )
        (strategies + listOf("sampleBrand", "sampleHud")).forEach { assertTrue(it, rule.number("value:$it") > 0f) }

        // 2 cm = 20 mm and 1 inch = 25.4 mm; the screen shows one decimal.
        val tenMm = rule.number("value:10.mm")
        assertEquals(2f * tenMm, rule.number("value:2.cm"), 0.2f)
        assertEquals(2.54f * tenMm, rule.number("value:1.inch"), 0.3f)
        assertEquals(2.4f * tenMm, rule.number("value:48 mm diameter → radius"), 0.3f)
    }

    @Test
    fun recalculatesWhenTheScreenRotates() {
        val portrait = rule.number("value:rotate")
        rule.onNodeWithText("Turn to landscape").performScrollTo().performClick()
        rule.waitUntil(timeoutMillis = 20_000) { rule.textOrNull("window")?.startsWith("Landscape") == true }
        assertEquals(2f * portrait, rule.number("value:rotate"), 0.2f)
    }
}

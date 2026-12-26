package com.example.app.compose

import android.os.ParcelFileDescriptor
import android.os.SystemClock
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.test.core.app.ActivityScenario
import androidx.test.platform.app.InstrumentationRegistry
import com.example.app.HangGuard
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

/**
 * EN The font size changes while no screen is open. Android recreates an open one, and the Compose test rule
 *    then waited forever for the next frame.
 * PT O tamanho da fonte muda sem nenhuma tela aberta. O Android recria a que estiver aberta, e a regra de teste
 *    do Compose ficava esperando para sempre o próximo quadro.
 */
class FontSizeTest {

    @get:Rule(order = 0)
    val hangGuard = HangGuard()

    @get:Rule(order = 1)
    val rule = createEmptyComposeRule()

    private val instrumentation = InstrumentationRegistry.getInstrumentation()

    private class Sizes(val ssp: Float, val sem: Float, val csp: Float)

    @Test
    fun textFollowsIgnoresOrLimitsTheSystemFontSize() {
        val normal = open()
        val large = try {
            setSystemFontScale(2f)
            open()
        } finally {
            setSystemFontScale(1f)
        }

        // Android 14+ enlarges big text by less than the chosen scale, so only the order is exact.
        assertTrue("ssp ${normal.ssp} → ${large.ssp}", large.ssp > normal.ssp * 1.4f)
        assertEquals("sem", normal.sem, large.sem, normal.sem * 0.1f)
        assertTrue("csp ${normal.csp} → ${large.csp}", large.csp > normal.csp && large.csp < large.ssp)
    }

    private fun open(): Sizes = ActivityScenario.launch(ExampleActivity::class.java).use {
        Sizes(rule.number("text:ssp"), rule.number("text:sem"), rule.number("text:csp"))
    }

    private fun setSystemFontScale(scale: Float) {
        val output = instrumentation.uiAutomation.executeShellCommand("settings put system font_scale $scale")
        ParcelFileDescriptor.AutoCloseInputStream(output).use { it.readBytes() }
        val end = SystemClock.uptimeMillis() + 20_000
        while (instrumentation.targetContext.resources.configuration.fontScale != scale) {
            check(SystemClock.uptimeMillis() < end) { "The app did not receive the font scale $scale" }
            SystemClock.sleep(50)
        }
    }
}

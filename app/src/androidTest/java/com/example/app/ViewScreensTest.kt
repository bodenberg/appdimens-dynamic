package com.example.app

import android.app.Activity
import android.content.Intent
import androidx.test.core.app.ActivityScenario
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.withSubstring
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Rule
import org.junit.Test

/**
 * EN Opens the Kotlin and Java twins of the sample, each one alone on the screen.
 * PT Abre os equivalentes em Kotlin e Java do exemplo, cada um sozinho na tela.
 */
class ViewScreensTest {

    @get:Rule
    val hangGuard = HangGuard()

    @Test
    fun opensTheKotlinScreen() = opens("com.example.app.kotlin.ExampleActivity")

    @Test
    fun opensTheJavaScreen() = opens("com.example.app.java.ExampleActivity")

    private fun opens(name: String) {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val intent = Intent().setClassName(context, name).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        ActivityScenario.launch<Activity>(intent).use {
            onView(withSubstring("9. Custom JSON")).check(matches(withSubstring("8. Density — 48")))
        }
    }
}

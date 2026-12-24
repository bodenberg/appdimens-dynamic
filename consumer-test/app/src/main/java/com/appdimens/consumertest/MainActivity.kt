package com.appdimens.consumertest

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent

/** Runs one module per launch (`--es module power`), so that a crash names the module that caused it. */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val module = intent.getStringExtra("module") ?: "scaled"
        setContent {
            ModuleChecks(module) { checks ->
                for (c in checks) Log.i(TAG, "${if (c.ok) "ok  " else "FAIL"} $module ${c.name}: expected ${c.expected}, got ${c.actual}")
                Log.i(TAG, "DONE $module ${if (checks.all { it.ok }) "PASS" else "FAIL"}")
            }
        }
    }

    private companion object {
        const val TAG = "CONSUMERTEST"
    }
}

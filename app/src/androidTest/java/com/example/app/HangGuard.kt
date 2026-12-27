package com.example.app

import android.os.Looper
import org.junit.rules.TestRule
import org.junit.rules.Timeout
import org.junit.runner.Description
import org.junit.runners.model.Statement
import org.junit.runners.model.TestTimedOutException

/**
 * EN Fails a stuck test instead of holding the device until the job is cancelled, and shows where the
 *    main thread was. Use it as the outermost rule, so that opening and closing the screen count too.
 * PT Faz um teste travado falhar em vez de prender o aparelho até o job ser cancelado, e mostra onde a
 *    thread principal estava. Use como a regra mais externa, para incluir a abertura e o fechamento da tela.
 */
class HangGuard(private val seconds: Long = 120) : TestRule {
    override fun apply(base: Statement, description: Description): Statement {
        val limited = Timeout.seconds(seconds).apply(base, description)
        return object : Statement() {
            override fun evaluate() = try {
                limited.evaluate()
            } catch (e: TestTimedOutException) {
                // As a message, because the Gradle report leaves out the frames of a suppressed exception.
                val main = Looper.getMainLooper().thread.stackTrace.joinToString("\n    ")
                e.addSuppressed(Throwable("Main thread:\n    $main"))
                throw e
            }
        }
    }
}

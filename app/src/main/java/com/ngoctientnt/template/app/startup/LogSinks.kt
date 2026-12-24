package com.ngoctientnt.template.app.startup

import android.util.Log
import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.ngoctientnt.template.core.common.logging.AppLogger
import com.ngoctientnt.template.core.common.logging.LogSink

/** Debug builds log to Logcat only. Release builds send crashes, warnings and errors to Crashlytics. */
fun installLogSink(isDebug: Boolean) {
    val crashlytics = FirebaseCrashlytics.getInstance()
    crashlytics.setCrashlyticsCollectionEnabled(!isDebug)
    AppLogger.init(if (isDebug) logcatSink else crashlyticsSink(crashlytics))
}

private val logcatSink = LogSink { priority, tag, message, throwable ->
    val stackTrace = throwable?.let { "\n" + Log.getStackTraceString(it) }.orEmpty()
    Log.println(priority, tag, message + stackTrace)
}

private fun crashlyticsSink(crashlytics: FirebaseCrashlytics) = LogSink { priority, tag, message, throwable ->
    if (priority < Log.WARN) return@LogSink
    crashlytics.log("$tag: $message")
    if (priority >= Log.ERROR && throwable != null) crashlytics.recordException(throwable)
}

package com.ngoctientnt.template.core.common.logging

import android.util.Log

/** Destination for app logs. :app installs one at startup: Logcat in debug, Crashlytics in release. */
fun interface LogSink {
    fun log(priority: Int, tag: String, message: String, throwable: Throwable?)
}

object AppLogger {
    @Volatile
    private var sink: LogSink? = null

    fun init(sink: LogSink?) {
        this.sink = sink
    }

    fun d(tag: String, message: String) {
        sink?.log(Log.DEBUG, tag, message, null)
    }

    fun w(tag: String, message: String, throwable: Throwable? = null) {
        sink?.log(Log.WARN, tag, message, throwable)
    }

    fun e(tag: String, message: String, throwable: Throwable? = null) {
        sink?.log(Log.ERROR, tag, message, throwable)
    }
}

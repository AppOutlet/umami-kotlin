@file:Suppress("ForbiddenImport")

package dev.appoutlet.kombu.core.logging

import co.touchlab.kermit.Logger
import co.touchlab.kermit.Severity
import co.touchlab.kermit.mutableLoggerConfigInit
import co.touchlab.kermit.platformLogWriter
import dev.appoutlet.kombu.BuildKonfig

private val loggerConfig = mutableLoggerConfigInit(
    minSeverity = if (BuildKonfig.isDebug) Severity.Debug else Severity.Warn,
    logWriters = arrayOf(
        platformLogWriter(),
    ),
)

fun getLogger(tag: String): Logger {
    return Logger(loggerConfig).withTag(tag)
}

package com.allfreeapps.theballgame.logger

import android.content.Context
import android.util.Log
import com.allfreeapps.theballgame.BuildConfig
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.launch
import java.io.BufferedWriter
import java.io.File
import java.io.FileWriter
import java.io.IOException
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.concurrent.atomic.AtomicBoolean

class AppLoggerImpl(
    private val applicationScope: CoroutineScope,
    private val ioDispatcher: CoroutineDispatcher
) : AppLogger {

    companion object {
        private const val MAX_LOG_SIZE_BYTES = 1 * 1024 * 1024L // 1 MB
        private const val LOG_FILE_NAME = "app_log.txt"
        private const val TAG = "AppLogger"
        private const val CHANNEL_CAPACITY = 256
        private val TIMESTAMP_FORMATTER: DateTimeFormatter =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS")
    }

    private data class LogEntry(
        val line: String,
        val flushImmediately: Boolean
    )

    private val initialized = AtomicBoolean(false)
    private val logChannel = Channel<LogEntry>(
        capacity = CHANNEL_CAPACITY,
        onBufferOverflow = BufferOverflow.DROP_OLDEST
    )

    @Volatile
    private var currentLogFile: File? = null

    @OptIn(ExperimentalCoroutinesApi::class)
    override fun initialize(context: Context) {
        if (!initialized.compareAndSet(false, true)) return

        val appContext = context.applicationContext
        val singleIoDispatcher = ioDispatcher.limitedParallelism(1)

        applicationScope.launch(singleIoDispatcher) {
            var writer: BufferedWriter? = null
            try {
                val logDir = File(appContext.filesDir, "logs")
                if (!logDir.exists()) logDir.mkdirs()

                var logFile = File(logDir, LOG_FILE_NAME)
                if (logFile.exists() && logFile.length() > MAX_LOG_SIZE_BYTES) {
                    val archiveFile =
                        File(logDir, "${LOG_FILE_NAME}_old_${System.currentTimeMillis()}.txt")
                    logFile.renameTo(archiveFile)
                    logFile = File(logDir, LOG_FILE_NAME)
                }

                currentLogFile = logFile
                writer = BufferedWriter(FileWriter(logFile, true))
                val version = getAppVersion(appContext)
                writer.write("${timestamp()} I/$TAG: Logger initialized. App Version: $version\n")
                writer.flush()

                var pendingWrites = 0
                for (entry in logChannel) {
                    writer.write(entry.line)
                    pendingWrites++
                    if (entry.flushImmediately || pendingWrites >= 16 || logChannel.isEmpty) {
                        writer.flush()
                        pendingWrites = 0
                    }
                }
            } catch (e: IOException) {
                Log.e(TAG, "File logger I/O failure", e)
            } finally {
                try {
                    writer?.flush()
                    writer?.close()
                } catch (e: IOException) {
                    Log.e(TAG, "Failed to close log writer", e)
                }
            }
        }
    }

    private fun getAppVersion(context: Context): String {
        return try {
            val packageInfo = context.packageManager.getPackageInfo(context.packageName, 0)
            "${packageInfo.versionName} (${packageInfo.longVersionCode})"
        } catch (e: Exception) {
            "Unknown"
        }
    }

    override fun i(tag: String, message: String) {
        if (BuildConfig.DEBUG) {
            Log.i(tag, message)
        }
        enqueue("I", tag, message, flushImmediately = false)
    }

    override fun w(tag: String, message: String) {
        if (BuildConfig.DEBUG) {
            Log.w(tag, message)
        }
        enqueue("W", tag, message, flushImmediately = false)
    }

    override fun e(tag: String, message: String, throwable: Throwable?) {
        val fullMessage = if (throwable != null) {
            "$message\n${Log.getStackTraceString(throwable)}"
        } else {
            message
        }
        if (BuildConfig.DEBUG) {
            Log.e(tag, message, throwable)
        }
        enqueue("E", tag, fullMessage, flushImmediately = true)
    }

    private fun enqueue(level: String, tag: String, message: String, flushImmediately: Boolean) {
        if (!initialized.get()) return
        val formattedLine = "${timestamp()} $level/$tag: $message\n"
        logChannel.trySend(LogEntry(formattedLine, flushImmediately))
    }

    private fun timestamp(): String = LocalDateTime.now().format(TIMESTAMP_FORMATTER)

    override fun getLogFile(): File? = currentLogFile

    override fun close() {
        if (initialized.compareAndSet(true, false)) {
            logChannel.close()
        }
    }
}

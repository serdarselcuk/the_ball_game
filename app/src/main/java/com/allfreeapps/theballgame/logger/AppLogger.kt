package com.allfreeapps.theballgame.logger

import android.content.Context
import java.io.File

interface AppLogger {
    fun initialize(context: Context)
    fun i(tag: String = "AppInfo", message: String)
    fun w(tag: String = "AppWarning", message: String)
    fun e(tag: String = "AppError", message: String, throwable: Throwable? = null)
    fun getLogFile(): File?
    fun close()
}

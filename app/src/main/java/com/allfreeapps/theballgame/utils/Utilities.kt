package com.allfreeapps.theballgame.utils

import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import com.allfreeapps.theballgame.ui.theme.GameColorScale
import com.allfreeapps.theballgame.ui.theme.reflectingSunLightColorOnTheBall
import java.io.File

fun Int.toBallColor(): Color {
    val num = (this % 10).coerceIn(0, GameColorScale.lastIndex)
    return GameColorScale[num]
}

fun Density.getRadialGradientBrush(
    animatedSize: Dp = 1.dp,
    baseColor: Color
): Brush {
    val sizePx = if (animatedSize <= 0.dp) 1f else animatedSize.toPx().coerceAtLeast(1f)
    return createBallRadialGradient(sizePx = sizePx, baseColor = baseColor)
}

fun createBallRadialGradient(
    sizePx: Float,
    baseColor: Color
): Brush {
    val safeSize = sizePx.coerceAtLeast(1f)
    val edgeColor = reflectingSunLightColorOnTheBall.copy(
        red = (baseColor.red * 0.45f).coerceIn(0f, 1f),
        green = (baseColor.green * 0.45f).coerceIn(0f, 1f),
        blue = (baseColor.blue * 0.45f).coerceIn(0f, 1f)
    )
    val centerColor = reflectingSunLightColorOnTheBall.copy(
        red = (baseColor.red * 3.5f).coerceIn(0f, 1f),
        green = (baseColor.green * 3.5f).coerceIn(0f, 1f),
        blue = (baseColor.blue * 3.5f).coerceIn(0f, 1f)
    )
    return Brush.radialGradient(
        colors = listOf(
            centerColor,
            baseColor,
            edgeColor
        ),
        radius = safeSize * 1.4f,
        center = Offset(
            x = safeSize * 0.25f,
            y = safeSize * 0.25f
        ),
        tileMode = TileMode.Clamp
    )
}

fun shareLogFile(context: Context, logFile: File?) {
    if (logFile == null || !logFile.exists()) {
        Log.e("ShareLog", "Log file is null or does not exist.")
        return
    }

    val logFileUri = try {
        FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            logFile
        )
    } catch (e: IllegalArgumentException) {
        Log.e("ShareLog", "FileProvider error: ${e.message}")
        return
    }

    val shareIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_STREAM, logFileUri)
        putExtra(Intent.EXTRA_SUBJECT, "App Log File")
        putExtra(Intent.EXTRA_TEXT, "Please find the attached app log file.")
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }

    if (shareIntent.resolveActivity(context.packageManager) != null) {
        context.startActivity(Intent.createChooser(shareIntent, "Share Log File Via"))
    } else {
        Log.e("ShareLog", "No app found to handle sharing.")
    }
}

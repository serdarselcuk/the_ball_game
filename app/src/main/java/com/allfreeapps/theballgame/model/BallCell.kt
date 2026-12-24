package com.allfreeapps.theballgame.model

import androidx.compose.runtime.Immutable
import com.allfreeapps.theballgame.utils.Constants
import com.allfreeapps.theballgame.utils.Markers

@Immutable
data class BallCell(
    val color: Int = Constants.NO_BALL,
    val marker: Markers = Markers.BALL_NOT_MARKED
) {
    val isEmpty: Boolean
        get() = color == Constants.NO_BALL

    val isInteractive: Boolean
        get() = !isEmpty && marker == Markers.BALL_NOT_MARKED
}

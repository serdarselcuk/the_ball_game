package com.allfreeapps.theballgame.model

import androidx.annotation.StringRes
import androidx.compose.runtime.Immutable
import androidx.compose.ui.unit.IntOffset
import com.allfreeapps.theballgame.R

@Immutable
data class LearningMessage(
    @StringRes val textResId: Int,
    val offset: IntOffset
)

object LearningMessages {
    val BEFORE_START: List<LearningMessage> = listOf(
        LearningMessage(R.string.first_message, IntOffset(50, 210)),
        LearningMessage(R.string.second_message, IntOffset(50, 450)),
        LearningMessage(R.string.third_message, IntOffset(50, 450)),
        LearningMessage(R.string.forth_message, IntOffset(50, 450))
    )

    val AFTER_START: List<LearningMessage> = listOf(
        LearningMessage(R.string.sixth_message, IntOffset(250, 250)),
        LearningMessage(R.string.seventh_message, IntOffset(250, 250)),
        LearningMessage(R.string.eight_message, IntOffset(350, 350))
    )
}

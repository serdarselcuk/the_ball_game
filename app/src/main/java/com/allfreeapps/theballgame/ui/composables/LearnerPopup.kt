package com.allfreeapps.theballgame.ui.composables

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import com.allfreeapps.theballgame.R
import com.allfreeapps.theballgame.model.LearningMessage
import com.allfreeapps.theballgame.ui.composables.coreAppComposables.GameText

@Composable
fun LearnerPopup(
    modifier: Modifier,
    color: Color,
    messages: List<LearningMessage>,
    isFreshUser: Boolean,
    onDontShowAgainChanged: (Boolean) -> Unit,
    onNextClicked: () -> Unit,
    onDismissAll: () -> Unit
) {
    val currentMessage = messages.firstOrNull()
    if (!isFreshUser || currentMessage == null) return

    var doNotShowAgainChecked by remember { mutableStateOf(false) }

    val backgroundBrush = remember(color) {
        Brush.horizontalGradient(colors = listOf(color, Color.White))
    }
    val borderBrush = remember {
        Brush.sweepGradient(colors = listOf(Color.Black, Color.White))
    }

    Popup(
        alignment = Alignment.TopStart,
        offset = currentMessage.offset,
        onDismissRequest = onDismissAll
    ) {
        Box(
            modifier = modifier
                .background(
                    shape = RoundedCornerShape(10.dp),
                    brush = backgroundBrush,
                    alpha = 0.85f
                )
                .width(350.dp)
                .wrapContentHeight()
                .border(
                    width = 2.dp,
                    brush = borderBrush,
                    shape = RoundedCornerShape(10.dp)
                )
        ) {
            Column(Modifier.padding(24.dp)) {
                GameText(text = stringResource(currentMessage.textResId))
                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Start
                    ) {
                        Checkbox(
                            checked = doNotShowAgainChecked,
                            onCheckedChange = { isChecked ->
                                doNotShowAgainChecked = isChecked
                                onDontShowAgainChanged(isChecked)
                            }
                        )

                        GameText(
                            modifier = Modifier.padding(start = 2.dp),
                            text = stringResource(R.string.dont_show_again),
                            maxLines = 2,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    if (messages.size > 1) {
                        ButtonWithText(
                            buttonText = stringResource(R.string.next),
                            onclick = onNextClicked
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                    }

                    ButtonWithText(
                        buttonText = stringResource(
                            if (messages.size > 1) R.string.skip_all else R.string.close
                        ),
                        onclick = onDismissAll
                    )
                }
            }
        }
    }
}

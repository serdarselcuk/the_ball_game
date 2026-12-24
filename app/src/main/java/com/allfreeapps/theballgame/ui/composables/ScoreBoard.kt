package com.allfreeapps.theballgame.ui.composables

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.allfreeapps.theballgame.R
import com.allfreeapps.theballgame.model.entities.Score
import com.allfreeapps.theballgame.ui.composables.coreAppComposables.GameText
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Date
import java.util.Locale

private val SCORE_DATE_FORMATTER: DateTimeFormatter =
    DateTimeFormatter.ofPattern("EEE MMM dd", Locale.getDefault())

@Composable
fun ScoresTable(
    modifier: Modifier = Modifier,
    scores: List<Score>,
    onDeleteClicked: (Int?) -> Unit
) {
    Column(modifier.background(MaterialTheme.colorScheme.background)) {
        if (scores.isEmpty()) {
            GameText(
                text = stringResource(R.string.no_previous_scores_yet),
                modifier = Modifier.padding(16.dp)
            )
        } else {
            ScoreRow(
                modifier = Modifier
                    .wrapContentHeight()
                    .fillMaxWidth(),
                playerName = stringResource(R.string.player),
                score = stringResource(R.string.score),
                date = stringResource(R.string.date),
                isHeader = true,
                onDeleteClicked = { onDeleteClicked(null) }
            )
            HorizontalDivider(color = MaterialTheme.colorScheme.onPrimary)

            LazyColumn(modifier = Modifier.weight(1f)) {
                items(
                    items = scores,
                    key = { score -> score.id ?: score.hashCode() }
                ) { scoreItem ->
                    val formattedDate = remember(scoreItem.date) { formatDate(scoreItem.date) }
                    ScoreRow(
                        modifier = Modifier.wrapContentHeight(),
                        playerName = scoreItem.firstName,
                        score = scoreItem.score.toString(),
                        date = formattedDate,
                        onDeleteClicked = { scoreItem.id?.let(onDeleteClicked) }
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.onPrimary)
                }
            }
        }
    }
}

private fun formatDate(date: Date): String {
    val localDate = date.toInstant().atZone(ZoneId.systemDefault()).toLocalDate()
    return SCORE_DATE_FORMATTER.format(localDate)
}

@Composable
fun ScoreRow(
    modifier: Modifier = Modifier,
    playerName: String,
    score: String,
    date: String,
    isHeader: Boolean = false,
    onDeleteClicked: () -> Unit = {}
) {
    val style = if (isHeader) MaterialTheme.typography.titleSmall else MaterialTheme.typography.bodyMedium
    val fontWeight = if (isHeader) FontWeight.Bold else FontWeight.Normal

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        GameText(
            text = playerName,
            modifier = Modifier
                .weight(0.8f)
                .padding(horizontal = 4.dp),
            fontWeight = fontWeight,
            style = style
        )
        GameText(
            text = score,
            modifier = Modifier
                .weight(0.8f)
                .padding(horizontal = 4.dp),
            textAlign = TextAlign.End,
            fontWeight = fontWeight,
            style = style
        )
        GameText(
            text = date,
            modifier = Modifier
                .weight(0.8f)
                .padding(horizontal = 10.dp),
            textAlign = TextAlign.End,
            fontWeight = fontWeight,
            style = style
        )
        DeleteButton(
            modifier = Modifier
                .weight(0.2f)
                .padding(horizontal = 5.dp),
            onClicked = onDeleteClicked
        )
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewScoreBoard() {
    val sampleScores = listOf(
        Score(1, "player_1", "", 1224, Date()),
        Score(2, "player_2", "", 1234, Date()),
        Score(3, "player_3", "", 1244, Date())
    )
    ScoresTable(
        modifier = Modifier
            .height(200.dp)
            .fillMaxWidth(),
        scores = sampleScores,
        onDeleteClicked = {}
    )
}

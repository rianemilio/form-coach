package dev.formcoach.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.formcoach.app.R
import dev.formcoach.app.feedback.labelRes
import dev.formcoach.app.feedback.messageRes
import dev.formcoach.domain.exercise.Exercise
import dev.formcoach.domain.exercise.FormIssue
import dev.formcoach.domain.session.SessionState

private val Scrim = Color.Black.copy(alpha = 0.55f)
private val Warning = Color(0xFFE53935)

@Composable
fun ExercisePicker(selected: Exercise, onSelect: (Exercise) -> Unit, modifier: Modifier = Modifier) {
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        for (exercise in Exercise.entries) {
            FilterChip(
                selected = exercise == selected,
                onClick = { onSelect(exercise) },
                label = { Text(stringResource(exercise.labelRes)) },
                colors = FilterChipDefaults.filterChipColors(
                    containerColor = Scrim,
                    labelColor = Color.White,
                ),
            )
        }
    }
}

/** Current corrections, big enough to read from the floor. */
@Composable
fun IssueBanner(issues: Set<FormIssue>, modifier: Modifier = Modifier) {
    if (issues.isEmpty()) return
    Column(
        modifier
            .background(Warning, RoundedCornerShape(12.dp))
            .padding(horizontal = 16.dp, vertical = 8.dp),
    ) {
        for (issue in issues) {
            Text(
                stringResource(issue.messageRes),
                color = Color.White,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

@Composable
fun SessionPanel(session: SessionState, modifier: Modifier = Modifier) {
    Column(
        modifier
            .background(Scrim, RoundedCornerShape(12.dp))
            .padding(horizontal = 16.dp, vertical = 8.dp),
    ) {
        val white = Color.White
        Text(stringResource(session.view.labelRes), color = white, style = MaterialTheme.typography.labelMedium)
        Row(verticalAlignment = Alignment.Bottom) {
            Text("${session.reps}", color = white, style = MaterialTheme.typography.displayMedium)
            Text(
                " " + stringResource(R.string.reps_label),
                color = white,
                modifier = Modifier.padding(bottom = 8.dp),
            )
        }
        Text(stringResource(R.string.set_label, session.completedSets.size + 1), color = white)
        if (session.completedSets.isNotEmpty()) {
            Text(
                stringResource(R.string.previous_sets, session.completedSets.joinToString(", ")),
                color = white,
                style = MaterialTheme.typography.labelMedium,
            )
        }
        session.hands?.let { Text(stringResource(it.labelRes), color = white) }
    }
}

package com.example.gymtracker

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.gymtracker.ui.theme.GymTrackerTheme

data class Challenge(val name: String, val description: String)

// Suggestions the user can tick off when done.
// TODO: load challenges from the database.
val challenges = listOf(
    Challenge("50 push-ups", "Split them into as many sets as you need."),
    Challenge("2-minute plank", "Hold one plank for two minutes."),
    Challenge("10k steps", "Walk 10,000 steps today."),
    Challenge("No added sugar", "Skip added sugar for the whole day.")
)

@Composable
fun ChallengesPage(
    completed: List<String>,
    onToggle: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        PageTopBar(title = "Challenges", onBack = onBack)

        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .padding(horizontal = ScreenPadding, vertical = 8.dp)
        ) {
            ChallengesCard(completed = completed, onToggle = onToggle)
        }
    }
}

// All challenges in one card, one row each, with a checkbox to tick them off.
@Composable
fun ChallengesCard(
    completed: List<String>,
    onToggle: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    GymCard(modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(vertical = 8.dp)) {
            challenges.forEach { challenge ->
                ChallengeRow(
                    challenge = challenge,
                    isDone = challenge.name in completed,
                    onToggle = { onToggle(challenge.name) }
                )
            }
        }
    }
}

@Composable
fun ChallengeRow(challenge: Challenge, isDone: Boolean, onToggle: () -> Unit) {
    // The whole row is tappable, not just the small checkbox.
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .toggleable(value = isDone, role = Role.Checkbox, onValueChange = { onToggle() })
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(checked = isDone, onCheckedChange = null, modifier = Modifier.padding(12.dp))
        Column {
            Text(
                text = challenge.name,
                style = MaterialTheme.typography.bodyLarge,
                color = if (isDone) MaterialTheme.colorScheme.onSurfaceVariant
                else MaterialTheme.colorScheme.onSurface,
                textDecoration = if (isDone) TextDecoration.LineThrough else null
            )
            Text(
                text = challenge.description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ChallengesPagePreview() {
    GymTrackerTheme(darkTheme = true) {
        ChallengesPage(completed = listOf("10k steps"), onToggle = {}, onBack = {})
    }
}

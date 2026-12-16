package com.example.gymtracker

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.gymtracker.ui.theme.GymTrackerTheme

// How many goals the Home card shows. The rest are on the Daily goals page.
private const val MAX_GOALS_ON_HOME = 5

// How many open challenges the Home card shows.
private const val MAX_CHALLENGES_ON_HOME = 2

@Composable
fun HomeScreen(
    goals: List<DailyGoal>,
    completedChallenges: List<String>,
    onToggleGoal: (id: Int) -> Unit,
    onCalendarClick: () -> Unit,
    onDailyGoalsClick: () -> Unit,
    onChallengesClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(ScreenPadding),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "GymTracker",
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        item {
            HomeCard(title = "Calendar", onClick = onCalendarClick) {
                val month = remember { currentMonth() }
                Text(
                    text = month.title,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                MonthGrid(month = month, compact = true)
            }
        }

        item {
            HomeCard(title = "Daily goals", onClick = onDailyGoalsClick) {
                if (goals.isEmpty()) {
                    PreviewHint("No goals yet")
                } else {
                    // Tapping a checkbox ticks the goal; tapping the rest of the card opens the page.
                    goals.take(MAX_GOALS_ON_HOME).forEach { goal ->
                        GoalCheckRow(
                            goal = goal,
                            onCheckedChange = { onToggleGoal(goal.id) }
                        )
                    }
                }
            }
        }

        item {
            HomeCard(title = "Challenges", onClick = onChallengesClick) {
                // Show the first challenges that are not ticked off yet.
                val openChallenges = challenges
                    .filter { it.name !in completedChallenges }
                    .take(MAX_CHALLENGES_ON_HOME)

                if (openChallenges.isEmpty()) {
                    PreviewHint("All challenges done!")
                } else {
                    openChallenges.forEach { challenge ->
                        ChallengePreview(challenge = challenge)
                    }
                }
            }
        }
    }
}

// A clickable GymCard with a centered titleMedium header and a divider under it.
@Composable
private fun HomeCard(
    title: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    GymCard(modifier = modifier.fillMaxWidth(), onClick = onClick) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = title,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.titleMedium
            )
            HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
            content()
        }
    }
}

// Small gray box with the challenge name and description.
@Composable
private fun ChallengePreview(challenge: Challenge) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.shapes.small)
            .padding(12.dp)
    ) {
        Text(
            text = challenge.name,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = challenge.description,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun PreviewHint(text: String) {
    Text(
        text = text,
        modifier = Modifier.fillMaxWidth(),
        textAlign = TextAlign.Center,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}

@Preview(showBackground = true, heightDp = 1000)
@Composable
fun HomeScreenPreview() {
    GymTrackerTheme {
        HomeScreen(
            goals = listOf(
                DailyGoal(1, "Protein", 150, "g", 90),
                DailyGoal(2, "Water", 3, "L", 1)
            ),
            completedChallenges = emptyList(),
            onToggleGoal = {},
            onCalendarClick = {},
            onDailyGoalsClick = {},
            onChallengesClick = {}
        )
    }
}

@Preview(showBackground = true, heightDp = 1000)
@Composable
fun HomeScreenDarkPreview() {
    GymTrackerTheme(darkTheme = true) {
        HomeScreen(
            goals = emptyList(),
            completedChallenges = emptyList(),
            onToggleGoal = {},
            onCalendarClick = {},
            onDailyGoalsClick = {},
            onChallengesClick = {}
        )
    }
}

package com.example.gymtracker

import androidx.compose.foundation.background
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.gymtracker.ui.theme.GymTrackerTheme

data class RecentWorkout(val id: Int, val name: String, val date: String)

// Suggestions the user can tick off when done.
private val challenges = listOf(
    "50 push-ups",
    "2-minute plank",
    "10k steps",
    "No added sugar"
)

@Composable
fun ProfileScreen(modifier: Modifier = Modifier) {
    // Placeholder data. A mutableStateListOf updates the LazyRow by itself
    // when workouts are added or removed later.
    // Names of the challenges that are ticked off.
    val completedChallenges = remember { mutableStateListOf<String>() }

    val recentWorkouts = remember {
        mutableStateListOf(
            RecentWorkout(1, "Push day", "Dec 14"),
            RecentWorkout(2, "Pull day", "Dec 12"),
            RecentWorkout(3, "Leg day", "Dec 10")
        )
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        item {
            Text(
                text = "Profile",
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        item {
            Section(title = "Challenges") {
                ChallengesCard(
                    completed = completedChallenges,
                    onToggle = { challenge ->
                        if (challenge in completedChallenges) {
                            completedChallenges.remove(challenge)
                        } else {
                            completedChallenges.add(challenge)
                        }
                    },
                    modifier = Modifier.padding(horizontal = ScreenPadding)
                )
            }
        }

        item {
            Section(title = "Recent workouts") {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = ScreenPadding),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(recentWorkouts, key = { it.id }) { workout ->
                        WorkoutCard(workout = workout, modifier = Modifier.animateItem())
                    }
                }
            }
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
                    name = challenge,
                    isDone = challenge in completed,
                    onToggle = { onToggle(challenge) }
                )
            }
        }
    }
}

@Composable
fun ChallengeRow(name: String, isDone: Boolean, onToggle: () -> Unit) {
    // The whole row is tappable, not just the small checkbox.
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .toggleable(value = isDone, role = Role.Checkbox, onValueChange = { onToggle() })
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(checked = isDone, onCheckedChange = null, modifier = Modifier.padding(12.dp))
        Text(
            text = name,
            style = MaterialTheme.typography.bodyLarge,
            color = if (isDone) MaterialTheme.colorScheme.onSurfaceVariant
            else MaterialTheme.colorScheme.onSurface,
            textDecoration = if (isDone) TextDecoration.LineThrough else null
        )
    }
}

@Composable
fun WorkoutCard(workout: RecentWorkout, modifier: Modifier = Modifier) {
    GymCard(modifier = modifier.width(160.dp)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(88.dp)
                .background(
                    Brush.verticalGradient(
                        listOf(
                            MaterialTheme.colorScheme.surfaceVariant,
                            MaterialTheme.colorScheme.surface
                        )
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.CheckCircle,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(36.dp)
            )
        }
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = workout.name,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = workout.date,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Preview(showBackground = true, heightDp = 1200)
@Composable
fun ProfileScreenPreview() {
    GymTrackerTheme {
        ProfileScreen()
    }
}

@Preview(showBackground = true, heightDp = 1200)
@Composable
fun ProfileScreenDarkPreview() {
    GymTrackerTheme(darkTheme = true) {
        ProfileScreen()
    }
}

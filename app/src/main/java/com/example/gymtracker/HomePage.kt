package com.example.gymtracker

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.gymtracker.ui.theme.GymTrackerTheme
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

data class Goal(val name: String, val progress: String)

private val dailyGoals = listOf(
    Goal("Protein", "0 / 150 g"),
    Goal("Water", "0 / 3 L"),
    Goal("Steps", "0 / 10k")
)

@Composable
fun HomeScreen(modifier: Modifier = Modifier) {
    // No horizontal padding on the LazyColumn: the LazyRow
    // uses contentPadding instead, so its cards can scroll to the screen edge.
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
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
            Section(title = "Calendar") {
                CalendarCard(modifier = Modifier.padding(horizontal = ScreenPadding))
            }
        }

        item {
            Section(title = "Daily goals") {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = ScreenPadding),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(dailyGoals, key = { it.name }) { goal ->
                        GoalCard(
                            goal = goal,
                            onClick = { /* Goal details come later */ },
                            modifier = Modifier.animateItem()
                        )
                    }
                }
            }
        }

        item {
            Section(title = "Reminders") {
                RemindersCard(modifier = Modifier.padding(horizontal = ScreenPadding))
            }
        }
    }
}

@Composable
fun GoalCard(goal: Goal, onClick: () -> Unit, modifier: Modifier = Modifier) {
    GymCard(modifier = modifier.width(128.dp), onClick = onClick) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            InitialAvatar(letter = goal.name.first())
            Text(
                text = goal.name,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = goal.progress,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

// Round gray circle with a thin red ring and the first letter inside.
@Composable
fun InitialAvatar(letter: Char, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(48.dp)
            .background(MaterialTheme.colorScheme.surfaceVariant, CircleShape)
            .border(1.dp, MaterialTheme.colorScheme.outline, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = letter.toString(),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun CalendarCard(modifier: Modifier = Modifier) {
    val calendar = remember { Calendar.getInstance() }
    val today = calendar.get(Calendar.DAY_OF_MONTH)
    val daysInMonth = calendar.getActualMaximum(Calendar.DAY_OF_MONTH)
    val monthTitle = remember {
        SimpleDateFormat("LLLL yyyy", Locale.getDefault())
            .format(calendar.time)
            .replaceFirstChar { it.uppercase() }
    }

    val firstOfMonth = (calendar.clone() as Calendar).apply { set(Calendar.DAY_OF_MONTH, 1) }
    val emptyCells = (firstOfMonth.get(Calendar.DAY_OF_WEEK) + 5) % 7

    // null = empty cell, number = day of the month. Split into weeks of 7.
    val cells: List<Int?> = List(emptyCells) { null } + (1..daysInMonth).toList()
    val weeks = cells.chunked(7)

    TitledCard(title = monthTitle, icon = Icons.Default.DateRange, modifier = modifier) {
        Row(modifier = Modifier.fillMaxWidth()) {
            listOf("M", "T", "W", "T", "F", "S", "S").forEach { dayName ->
                Text(
                    text = dayName,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        weeks.forEach { week ->
            Row(modifier = Modifier.fillMaxWidth()) {
                for (i in 0 until 7) {
                    val day = week.getOrNull(i)
                    DayCell(
                        day = day,
                        isToday = day == today,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
fun DayCell(day: Int?, isToday: Boolean, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.aspectRatio(1f).padding(2.dp),
        contentAlignment = Alignment.Center
    ) {
        if (day != null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        color = if (isToday) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.surface,
                        shape = MaterialTheme.shapes.small
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = day.toString(),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal,
                    color = if (isToday) MaterialTheme.colorScheme.onPrimary
                    else MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

// One card with a row per reminder. The section header above it is the title.
@Composable
fun RemindersCard(modifier: Modifier = Modifier) {
    GymCard(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ReminderRow(name = "Protein", value = "0 / 150 g")
            HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
            ReminderRow(name = "Water", value = "0 / 3 L")
        }
    }
}

@Composable
fun ReminderRow(name: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = name,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Preview(showBackground = true, heightDp = 1200)
@Composable
fun HomeScreenPreview() {
    GymTrackerTheme {
        HomeScreen()
    }
}

@Preview(showBackground = true, heightDp = 1200)
@Composable
fun HomeScreenDarkPreview() {
    GymTrackerTheme(darkTheme = true) {
        HomeScreen()
    }
}

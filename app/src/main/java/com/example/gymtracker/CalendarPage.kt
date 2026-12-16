package com.example.gymtracker

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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

data class MonthInfo(
    val title: String,
    val today: Int,
    val daysInMonth: Int,
    val emptyCells: Int
)

fun currentMonth(): MonthInfo {
    val calendar = Calendar.getInstance()
    val firstOfMonth = (calendar.clone() as Calendar).apply { set(Calendar.DAY_OF_MONTH, 1) }
    return MonthInfo(
        title = SimpleDateFormat("LLLL yyyy", Locale.getDefault())
            .format(calendar.time)
            .replaceFirstChar { it.uppercase() },
        today = calendar.get(Calendar.DAY_OF_MONTH),
        daysInMonth = calendar.getActualMaximum(Calendar.DAY_OF_MONTH),
        emptyCells = (firstOfMonth.get(Calendar.DAY_OF_WEEK) + 5) % 7
    )
}

@Composable
fun CalendarPage(onBack: () -> Unit, modifier: Modifier = Modifier) {
    val month = remember { currentMonth() }

    // TODO: read the real workout history from the database.
    val workoutDays = remember(month) { setOf(2, 5, 9, 12, 16).filter { it < month.today }.toSet() }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        PageTopBar(title = "Calendar", onBack = onBack)

        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .padding(horizontal = ScreenPadding, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            GymCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = month.title,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    MonthGrid(month = month, compact = false, workoutDays = workoutDays)
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(16.dp)
                        .border(1.dp, MaterialTheme.colorScheme.outline, MaterialTheme.shapes.small)
                )
                Text(
                    text = "Workout day (sample data)",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun MonthGrid(
    month: MonthInfo,
    compact: Boolean,
    modifier: Modifier = Modifier,
    workoutDays: Set<Int> = emptySet()
) {
    val cells: List<Int?> = List(month.emptyCells) { null } + (1..month.daysInMonth).toList()
    val weeks = cells.chunked(7)

    Column(modifier = modifier.fillMaxWidth()) {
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
                        isToday = day == month.today,
                        isWorkoutDay = day in workoutDays,
                        compact = compact,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun DayCell(
    day: Int?,
    isToday: Boolean,
    isWorkoutDay: Boolean,
    compact: Boolean,
    modifier: Modifier = Modifier
) {
    val sizeModifier = if (compact) Modifier.height(28.dp) else Modifier.aspectRatio(1f)

    Box(
        modifier = modifier
            .then(sizeModifier)
            .padding(2.dp),
        contentAlignment = Alignment.Center
    ) {
        if (day != null) {
            val dayModifier = if (isToday) {
                Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.primary, MaterialTheme.shapes.small)
            } else {
                Modifier.fillMaxSize()
            }
            Box(
                modifier = if (isWorkoutDay && !isToday) {
                    dayModifier.border(1.dp, MaterialTheme.colorScheme.outline, MaterialTheme.shapes.small)
                } else {
                    dayModifier
                },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = day.toString(),
                    style = if (compact) MaterialTheme.typography.labelMedium
                    else MaterialTheme.typography.bodyMedium,
                    fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal,
                    color = if (isToday) MaterialTheme.colorScheme.onPrimary
                    else MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun CalendarPagePreview() {
    GymTrackerTheme(darkTheme = true) {
        CalendarPage(onBack = {})
    }
}

package com.example.gymtracker

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.gymtracker.ui.theme.GymTrackerTheme
import java.io.Serializable

// One personal daily goal, e.g. Protein 90 / 150 g.
// isDone = ticked off for today.
// Serializable so the list can be kept with rememberSaveable (survives rotation).
// TODO: move DailyGoal to the database layer.
// TODO: untick all goals at the start of each new day.
data class DailyGoal(
    val id: Int,
    val name: String,
    val target: Int,
    val unit: String,
    val current: Int,
    val isDone: Boolean = false
) : Serializable

// "90/150 g" (or "90/150" when there is no unit).
fun DailyGoal.progressText(): String = "$current/$target $unit".trim()

@Composable
fun DailyGoalsPage(
    goals: List<DailyGoal>,
    onAddGoal: (name: String, target: Int, unit: String) -> Unit,
    onToggleGoal: (id: Int) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showAddDialog by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        PageTopBar(title = "Daily goals", onBack = onBack)

        LazyColumn(
            contentPadding = PaddingValues(horizontal = ScreenPadding, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // "+ Add goal" row at the top
            item {
                OutlinedButton(
                    onClick = { showAddDialog = true },
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium,
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = MaterialTheme.colorScheme.onSurface
                    )
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Text(text = "Add goal", modifier = Modifier.padding(start = 8.dp))
                }
            }

            if (goals.isEmpty()) {
                item {
                    Text(
                        text = "No goals yet, add your first one",
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 24.dp),
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                // How many are done and how many are left.
                item {
                    val doneCount = goals.count { it.isDone }
                    Text(
                        text = "$doneCount of ${goals.size} done",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                items(goals, key = { it.id }) { goal ->
                    // The whole card ticks the goal on and off.
                    GymCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .animateItem(),
                        onClick = { onToggleGoal(goal.id) }
                    ) {
                        GoalCheckRow(
                            goal = goal,
                            onCheckedChange = null,
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AddGoalDialog(
            onAdd = { name, target, unit ->
                onAddGoal(name, target, unit)
                showAddDialog = false
            },
            onDismiss = { showAddDialog = false }
        )
    }
}

// Checkbox + goal name + progress. Done goals are crossed out and grayed.
// Used on the Daily goals page and on the Home card.
// onCheckedChange = null means something around the row handles the tap (like a card).
@Composable
fun GoalCheckRow(
    goal: DailyGoal,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(checked = goal.isDone, onCheckedChange = onCheckedChange)
        Text(
            text = goal.name,
            style = MaterialTheme.typography.bodyLarge,
            color = if (goal.isDone) MaterialTheme.colorScheme.onSurfaceVariant
            else MaterialTheme.colorScheme.onSurface,
            textDecoration = if (goal.isDone) TextDecoration.LineThrough else null,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = goal.progressText(),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(end = 12.dp)
        )
    }
}

@Composable
private fun AddGoalDialog(
    onAdd: (name: String, target: Int, unit: String) -> Unit,
    onDismiss: () -> Unit
) {
    var name by rememberSaveable { mutableStateOf("") }
    var target by rememberSaveable { mutableStateOf("") }
    var unit by rememberSaveable { mutableStateOf("") }

    // Add is only possible with a name and a whole number above 0.
    val targetNumber = target.toIntOrNull()
    val canAdd = name.isNotBlank() && targetNumber != null && targetNumber > 0

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = MaterialTheme.shapes.large,
        title = { Text("New daily goal") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Goal name") },
                    placeholder = { Text("Protein") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = target,
                        onValueChange = { target = it },
                        label = { Text("Target") },
                        placeholder = { Text("150") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = unit,
                        onValueChange = { unit = it },
                        label = { Text("Unit") },
                        placeholder = { Text("g") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (targetNumber != null) onAdd(name.trim(), targetNumber, unit.trim())
                },
                enabled = canAdd,
                colors = ButtonDefaults.textButtonColors(
                    contentColor = MaterialTheme.colorScheme.onSurface
                )
            ) {
                Text("Add")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    )
}

@Preview(showBackground = true)
@Composable
fun DailyGoalsPagePreview() {
    GymTrackerTheme(darkTheme = true) {
        DailyGoalsPage(
            goals = listOf(
                DailyGoal(1, "Protein", 150, "g", 90, isDone = true),
                DailyGoal(2, "Water", 3, "L", 1)
            ),
            onAddGoal = { _, _, _ -> },
            onToggleGoal = {},
            onBack = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun DailyGoalsPageEmptyPreview() {
    GymTrackerTheme(darkTheme = true) {
        DailyGoalsPage(goals = emptyList(), onAddGoal = { _, _, _ -> }, onToggleGoal = {}, onBack = {})
    }
}

package com.example.gymtracker

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.gymtracker.ui.theme.GymTrackerTheme

// ---------- Data ----------

// Which step of the Add workout flow is showing.
enum class AddWorkoutMode { Choosing, ExistingTemplates, NewTemplate }

data class WorkoutTemplate(
    val id: Int,
    val name: String,
    val focus: String,            // short subtitle, e.g. "Chest + Triceps"
    val exercises: List<String>
)

data class WorkoutSet(val reps: String, val weight: String)

private const val CARDIO = "Cardio"

// Hardcoded exercises per muscle group.
// TODO: load exercises from the database.
private val exercisesByGroup = mapOf(
    "Chest" to listOf(
        "Bench press", "Incline press", "Cable fly", "Push-up",
        "Chest press", "Pec deck", "Dumbbell fly"
    ),
    "Back" to listOf(
        "Lat pulldown", "Seated row", "Pull-up", "Barbell row", "Deadlift", "Face pull"
    ),
    "Legs" to listOf(
        "Squat", "Leg press", "Lunges", "Leg curl", "Leg extension",
        "Calf raise", "Romanian deadlift"
    ),
    "Shoulders" to listOf(
        "Overhead press", "Lateral raise", "Front raise", "Rear delt fly", "Arnold press"
    ),
    "Arms" to listOf(
        "Bicep curl", "Hammer curl", "Tricep pushdown", "Skull crusher", "Preacher curl", "Dips"
    ),
    CARDIO to listOf(
        "Treadmill", "Bike", "Rowing machine", "Elliptical", "Stair climber"
    )
)

private val muscleGroups = exercisesByGroup.keys.toList()

// ---------- Screen ----------

@Composable
fun AddWorkoutScreen(
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    // rememberSaveable keeps the chosen mode when the phone is rotated.
    var mode by rememberSaveable { mutableStateOf(AddWorkoutMode.Choosing) }

    // Placeholder templates.
    // TODO: load saved templates from the database.
    val templates = remember {
        mutableStateListOf(
            WorkoutTemplate(1, "Push day", "Chest + Triceps",
                listOf("Bench press", "Incline press", "Cable fly", "Tricep pushdown", "Dips")),
            WorkoutTemplate(2, "Pull day", "Back + Biceps",
                listOf("Pull-up", "Barbell row", "Bicep curl")),
            WorkoutTemplate(3, "Leg day", "Legs",
                listOf("Squat", "Leg press", "Leg curl", "Calf raise")),
            WorkoutTemplate(4, "Quick cardio", "Cardio",
                listOf("Treadmill", "Bike"))
        )
    }

    // System back goes from a list back to the template question.
    BackHandler(enabled = mode != AddWorkoutMode.Choosing) {
        mode = AddWorkoutMode.Choosing
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        when (mode) {
            AddWorkoutMode.Choosing -> {
                // Empty screen behind the dialog, with only the title.
                ScreenTitle(text = "Add workout")
                TemplatePickerDialog(
                    onUseExisting = { mode = AddWorkoutMode.ExistingTemplates },
                    onCreateNew = { mode = AddWorkoutMode.NewTemplate },
                    onCancel = onClose
                )
            }

            AddWorkoutMode.ExistingTemplates -> TemplateList(
                templates = templates,
                onCreateNew = { mode = AddWorkoutMode.NewTemplate }
            )

            AddWorkoutMode.NewTemplate -> NewTemplateForm(onSaved = onClose)
        }
    }
}

@Composable
private fun ScreenTitle(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 16.dp),
        textAlign = TextAlign.Center,
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onBackground
    )
}

// ---------- Step 1: the question ----------

@Composable
private fun TemplatePickerDialog(
    onUseExisting: () -> Unit,
    onCreateNew: () -> Unit,
    onCancel: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onCancel,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = MaterialTheme.shapes.large,
        title = { Text("Start from a template?") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                PickerOption(
                    icon = Icons.AutoMirrored.Filled.List,
                    title = "Use existing template",
                    subtitle = "Pick one of your saved workouts",
                    onClick = onUseExisting
                )
                PickerOption(
                    icon = Icons.Default.Add,
                    title = "Create new template",
                    subtitle = "Build a workout from scratch",
                    onClick = onCreateNew
                )
            }
        },
        // The two choices are the cards above, so the only button is Cancel.
        confirmButton = {
            TextButton(onClick = onCancel) {
                Text(text = "Cancel", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    )
}

@Composable
private fun PickerOption(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    GymCard(modifier = Modifier.fillMaxWidth(), onClick = onClick) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

// ---------- Step 2a: existing templates ----------

@Composable
private fun TemplateList(
    templates: List<WorkoutTemplate>,
    onCreateNew: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        ScreenTitle(text = "Choose a template")

        if (templates.isEmpty()) {
            // Empty state
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(ScreenPadding),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically)
            ) {
                Text(
                    text = "No templates yet",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                OutlinedButton(onClick = onCreateNew) {
                    Text("Create new template")
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(
                    start = ScreenPadding, end = ScreenPadding, bottom = ScreenPadding
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(templates, key = { it.id }) { template ->
                    TemplateCard(template = template, modifier = Modifier.animateItem())
                }
            }
        }
    }
}

@Composable
private fun TemplateCard(template: WorkoutTemplate, modifier: Modifier = Modifier) {
    val shown = template.exercises.take(3)
    val hiddenCount = template.exercises.size - shown.size

    GymCard(
        modifier = modifier.fillMaxWidth(),
        onClick = { /* TODO: start a workout from this template */ }
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = template.name,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = template.focus,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                shown.forEach { exercise -> ExerciseTag(text = exercise) }
                if (hiddenCount > 0) ExerciseTag(text = "+$hiddenCount more")
            }
        }
    }
}

// Small gray label. Not clickable, so it's a plain Text, not a chip.
@Composable
private fun ExerciseTag(text: String) {
    Text(
        text = text,
        modifier = Modifier
            .background(MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.shapes.small)
            .padding(horizontal = 8.dp, vertical = 4.dp),
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurface
    )
}

// ---------- Step 2b: new template ----------

@Composable
private fun NewTemplateForm(onSaved: () -> Unit) {
    val context = LocalContext.current

    var templateName by rememberSaveable { mutableStateOf("") }
    var selectedGroup by rememberSaveable { mutableStateOf<String?>(null) }
    var selectedExercise by rememberSaveable { mutableStateOf<String?>(null) }

    // Sets for the exercise that is open right now.
    // TODO: keep sets for every exercise in the template, not only the open one.
    val sets = remember { mutableStateListOf(WorkoutSet(reps = "", weight = "")) }
    var cardioMinutes by rememberSaveable { mutableStateOf("") }
    var cardioSpeed by rememberSaveable { mutableStateOf("") }

    // System back from the set entry goes back to the exercise list.
    BackHandler(enabled = selectedExercise != null) {
        selectedExercise = null
    }

    Column(modifier = Modifier.fillMaxSize()) {
        ScreenTitle(text = "New template")

        OutlinedTextField(
            value = templateName,
            onValueChange = { templateName = it },
            label = { Text("Template name") },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = ScreenPadding)
        )

        LazyRow(
            modifier = Modifier.padding(vertical = 12.dp),
            contentPadding = PaddingValues(horizontal = ScreenPadding),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(muscleGroups, key = { it }) { group ->
                MuscleChip(
                    name = group,
                    selected = group == selectedGroup,
                    onClick = {
                        selectedGroup = group
                        selectedExercise = null
                    }
                )
            }
        }

        // The middle part changes with each step and takes all free space.
        Box(modifier = Modifier.weight(1f)) {
            val group = selectedGroup
            val exercise = selectedExercise
            when {
                group == null -> HintText("Pick a muscle group to see its exercises.")

                exercise == null -> ExerciseList(
                    exercises = exercisesByGroup.getValue(group),
                    onExerciseClick = { name ->
                        selectedExercise = name
                        // New exercise starts with one empty set.
                        sets.clear()
                        sets.add(WorkoutSet(reps = "", weight = ""))
                        cardioMinutes = ""
                        cardioSpeed = ""
                    }
                )

                group == CARDIO -> CardioEntry(
                    exercise = exercise,
                    minutes = cardioMinutes,
                    speed = cardioSpeed,
                    onMinutesChange = { cardioMinutes = it },
                    onSpeedChange = { cardioSpeed = it },
                    onDone = { selectedExercise = null }
                )

                else -> SetEntry(
                    exercise = exercise,
                    sets = sets,
                    onSetChange = { index, newSet -> sets[index] = newSet },
                    onAddSet = { sets.add(WorkoutSet(reps = "", weight = "")) },
                    onDone = { selectedExercise = null }
                )
            }
        }

        Button(
            onClick = {
                // TODO: save the template to the database.
                Toast.makeText(context, "Template \"$templateName\" saved", Toast.LENGTH_SHORT).show()
                // TODO: navigate to Home (or the new template) once saving works.
                onSaved()
            },
            enabled = templateName.isNotBlank(),
            shape = MaterialTheme.shapes.large,
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(ScreenPadding)
        ) {
            Text("Save template", style = MaterialTheme.typography.labelLarge)
        }
    }
}

@Composable
private fun HintText(text: String) {
    Text(
        text = text,
        modifier = Modifier
            .fillMaxWidth()
            .padding(ScreenPadding),
        textAlign = TextAlign.Center,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}

// FilterChip that fades between red (selected) and gray (not selected).
@Composable
private fun MuscleChip(
    name: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val containerColor by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.primary
        else MaterialTheme.colorScheme.surface,
        label = "chipContainerColor"
    )
    val labelColor by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.onPrimary
        else MaterialTheme.colorScheme.onSurface,
        label = "chipLabelColor"
    )

    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(text = name, style = MaterialTheme.typography.labelLarge) },
        shape = MaterialTheme.shapes.small,
        colors = FilterChipDefaults.filterChipColors(
            containerColor = containerColor,
            labelColor = labelColor,
            selectedContainerColor = containerColor,
            selectedLabelColor = labelColor
        )
    )
}

@Composable
private fun ExerciseList(
    exercises: List<String>,
    onExerciseClick: (String) -> Unit
) {
    LazyColumn(
        contentPadding = PaddingValues(horizontal = ScreenPadding),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(exercises, key = { it }) { exercise ->
            GymCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .animateItem(),
                onClick = { onExerciseClick(exercise) }
            ) {
                Text(
                    text = exercise,
                    modifier = Modifier.padding(16.dp),
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        }
    }
}

// Exercise name, one row per set, "+ Add set" and "Done".
@Composable
private fun SetEntry(
    exercise: String,
    sets: List<WorkoutSet>,
    onSetChange: (Int, WorkoutSet) -> Unit,
    onAddSet: () -> Unit,
    onDone: () -> Unit
) {
    LazyColumn(
        contentPadding = PaddingValues(horizontal = ScreenPadding),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            Text(
                text = exercise,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
        }
        itemsIndexed(sets) { index, set ->
            SetEntryRow(
                setNumber = index + 1,
                set = set,
                onSetChange = { newSet -> onSetChange(index, newSet) },
                modifier = Modifier.animateItem()
            )
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = onAddSet) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Text("Add set", modifier = Modifier.padding(start = 4.dp))
                }
                TextButton(onClick = onDone) {
                    Text("Done", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
private fun SetEntryRow(
    setNumber: Int,
    set: WorkoutSet,
    onSetChange: (WorkoutSet) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "Set $setNumber",
            modifier = Modifier.width(56.dp),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onBackground
        )
        NumberField(
            value = set.reps,
            onValueChange = { onSetChange(set.copy(reps = it)) },
            label = "Reps",
            modifier = Modifier.weight(1f)
        )
        NumberField(
            value = set.weight,
            onValueChange = { onSetChange(set.copy(weight = it)) },
            label = "Weight (kg)",
            modifier = Modifier.weight(1f)
        )
    }
}

// Cardio has no sets: just time and speed.
@Composable
private fun CardioEntry(
    exercise: String,
    minutes: String,
    speed: String,
    onMinutesChange: (String) -> Unit,
    onSpeedChange: (String) -> Unit,
    onDone: () -> Unit
) {
    Column(
        modifier = Modifier.padding(horizontal = ScreenPadding),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = exercise,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            NumberField(
                value = minutes,
                onValueChange = onMinutesChange,
                label = "Time (min)",
                modifier = Modifier.weight(1f)
            )
            NumberField(
                value = speed,
                onValueChange = onSpeedChange,
                label = "Speed (km/h)",
                modifier = Modifier.weight(1f)
            )
        }
        TextButton(onClick = onDone) {
            Text("Done", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

// Text field that opens the number keyboard.
@Composable
private fun NumberField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun AddWorkoutScreenPreview() {
    GymTrackerTheme {
        AddWorkoutScreen(onClose = {})
    }
}

@Preview(showBackground = true)
@Composable
fun NewTemplateFormPreview() {
    GymTrackerTheme(darkTheme = true) {
        NewTemplateForm(onSaved = {})
    }
}

@Preview(showBackground = true)
@Composable
fun TemplateListPreview() {
    GymTrackerTheme(darkTheme = true) {
        TemplateList(
            templates = listOf(
                WorkoutTemplate(1, "Push day", "Chest + Triceps",
                    listOf("Bench press", "Incline press", "Cable fly", "Tricep pushdown", "Dips"))
            ),
            onCreateNew = {}
        )
    }
}

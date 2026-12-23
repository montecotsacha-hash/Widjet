package com.widjet.app.ui.config

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.widjet.app.ui.MainViewModel
import com.widjet.app.ui.i18n.LocalStrings
import java.util.Locale

private const val MIN_GOAL = 1000
private const val MAX_GOAL = 50000
private const val GOAL_STEP = 500
private val PRESET_GOALS = listOf(4000, 8000, 12000, 20000)

private fun stepNumber(n: Int): String = String.format(Locale.US, "%,d", n).replace(',', ' ')

// ---------------------------------------------------------------------------------------------
// Compteur d'événements
// ---------------------------------------------------------------------------------------------

@Composable
internal fun CounterConfigSection(viewModel: MainViewModel, label: String) {
    val strings = LocalStrings.current
    var edited by rememberSaveable { mutableStateOf(false) }
    var draft by rememberSaveable { mutableStateOf(label) }
    LaunchedEffect(label) { if (!edited) draft = label }

    PreviewFrame {
        CounterPreview(label = draft)
    }

    SurfaceCard(title = strings.cfgCounterName, subtitle = strings.cfgCounterNameDesc) {
        OutlinedTextField(
            value = draft,
            onValueChange = { value ->
                val limited = value.take(24)
                edited = true
                draft = limited
                viewModel.setCounterLabel(limited)
            },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text(strings.cfgCounterPlaceholder) },
            singleLine = true,
            shape = RoundedCornerShape(18.dp),
        )
    }

    InfoNote(icon = Icons.Rounded.Info, text = strings.cfgCounterInfo)
}

@Composable
private fun CounterPreview(label: String) {
    val colors = MaterialTheme.colorScheme
    val strings = LocalStrings.current
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = colors.primaryContainer,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(14.dp)) {
            Text(
                text = strings.cfgCounterEyebrow.uppercase(),
                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp, fontSize = 10.sp),
                color = colors.onPrimaryContainer.copy(alpha = 0.8f),
                maxLines = 1,
            )
            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        text = label.trim().ifBlank { strings.cfgCounterDefault },
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.onPrimaryContainer,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = strings.cfgCounterToday,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onPrimaryContainer.copy(alpha = 0.7f),
                    )
                }
                Text(
                    text = "12",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.onPrimaryContainer,
                )
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = strings.cfgCounterEdit,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                color = colors.onPrimaryContainer.copy(alpha = 0.65f),
            )
        }
    }
}

// ---------------------------------------------------------------------------------------------
// Podomètre
// ---------------------------------------------------------------------------------------------

@Composable
internal fun PedometerConfigSection(viewModel: MainViewModel, goalSteps: Int) {
    val strings = LocalStrings.current
    val colors = MaterialTheme.colorScheme
    var edited by rememberSaveable { mutableStateOf(false) }
    var draftGoal by rememberSaveable { mutableStateOf(goalSteps.coerceIn(MIN_GOAL, MAX_GOAL)) }
    LaunchedEffect(goalSteps) { if (!edited) draftGoal = goalSteps.coerceIn(MIN_GOAL, MAX_GOAL) }
    val goal = draftGoal.coerceIn(MIN_GOAL, MAX_GOAL)

    fun applyGoal(value: Int) {
        edited = true
        draftGoal = value.coerceIn(MIN_GOAL, MAX_GOAL)
        viewModel.setPedometerGoal(draftGoal)
    }

    PreviewFrame {
        PedometerPreview(goalSteps = goal)
    }

    SurfaceCard(title = strings.cfgPedometerGoal, subtitle = strings.cfgPedometerGoalDesc) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            GoalStepButton(Icons.Rounded.Remove, strings.cfgPedometerLess, goal > MIN_GOAL) { applyGoal(goal - GOAL_STEP) }
            Text(
                text = "${stepNumber(goal)} ${strings.cfgStepsUnit}",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.SemiBold,
                color = colors.onSurface,
            )
            GoalStepButton(Icons.Rounded.Add, strings.cfgPedometerMore, goal < MAX_GOAL) { applyGoal(goal + GOAL_STEP) }
        }
        Spacer(Modifier.height(12.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            PRESET_GOALS.forEach { preset ->
                val selected = goal == preset
                Surface(
                    onClick = { applyGoal(preset) },
                    shape = RoundedCornerShape(16.dp),
                    color = if (selected) colors.primary else colors.surfaceContainerHigh,
                    modifier = Modifier.weight(1f),
                ) {
                    Text(
                        text = stepNumber(preset),
                        color = if (selected) colors.onPrimary else colors.onSurfaceVariant,
                        style = MaterialTheme.typography.labelMedium,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        modifier = Modifier.padding(vertical = 9.dp),
                    )
                }
            }
        }
    }

    InfoNote(icon = Icons.Rounded.Info, text = strings.cfgPedometerInfo)
}

@Composable
private fun GoalStepButton(icon: ImageVector, contentDescription: String, enabled: Boolean, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(16.dp),
        color = colors.surfaceContainerHigh,
        modifier = Modifier.size(48.dp),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = if (enabled) colors.onSurface else colors.onSurfaceVariant.copy(alpha = 0.35f),
                modifier = Modifier.size(22.dp),
            )
        }
    }
}

@Composable
private fun PedometerPreview(goalSteps: Int) {
    val colors = MaterialTheme.colorScheme
    val strings = LocalStrings.current
    val sampleSteps = 5432
    val pct = (sampleSteps.toFloat() / goalSteps).coerceIn(0f, 1f)
    val pctInt = (pct * 100).toInt()
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = colors.primaryContainer,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(14.dp)) {
            Text(
                text = strings.cfgPedometerTag.uppercase(),
                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp, fontSize = 10.sp),
                color = colors.onPrimaryContainer.copy(alpha = 0.8f),
                maxLines = 1,
            )
            Spacer(Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = stepNumber(sampleSteps),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.onPrimaryContainer,
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = strings.cfgPedometerOfGoal(stepNumber(goalSteps)),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onPrimaryContainer.copy(alpha = 0.75f),
                    modifier = Modifier.padding(bottom = 4.dp),
                )
            }
            Spacer(Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { pct },
                modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(50)),
                color = colors.primary,
                trackColor = colors.onPrimaryContainer.copy(alpha = 0.15f),
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = strings.cfgPedometerReached(pctInt),
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                color = colors.onPrimaryContainer.copy(alpha = 0.7f),
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = strings.cfgNoteEdit,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                color = colors.onPrimaryContainer.copy(alpha = 0.6f),
            )
        }
    }
}

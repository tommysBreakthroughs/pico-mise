package com.dawnclerk.mise.content

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dawnclerk.mise.logic.CookNavigator
import com.dawnclerk.mise.logic.TimeFormat
import com.dawnclerk.mise.logic.TimerStatus
import com.dawnclerk.mise.model.Recipe
import com.dawnclerk.mise.navigation.MiseWindows
import com.dawnclerk.mise.state.MiseState
import com.dawnclerk.mise.ui.Eyebrow
import com.dawnclerk.mise.ui.MiseButton
import com.dawnclerk.mise.ui.MiseColors
import com.dawnclerk.mise.ui.MiseProgress
import com.dawnclerk.mise.ui.miseBackdrop
import com.dawnclerk.mise.ui.miseCard
import com.dawnclerk.mise.ui.toneColor
import com.pico.spatial.ui.design.Text
import com.pico.spatial.ui.foundation.hover.spatialHoverEffect
import com.pico.spatial.ui.platform.containers.LocalSpatialNavigator

@Composable
fun CookPage(modifier: Modifier = Modifier) {
    val navigator = LocalSpatialNavigator.current
    val recipe = MiseState.cookRecipe

    if (recipe == null || recipe.steps.isEmpty()) {
        EmptyCook(onClose = { navigator.closeWindowContainer() }, modifier = modifier)
        return
    }

    if (MiseState.cookFinished) {
        CookDone(recipe = recipe, onClose = { navigator.closeWindowContainer() }, modifier = modifier)
        return
    }

    val stepIndex = CookNavigator.clamp(MiseState.cookStepIndex, recipe.steps.size)
    val step = recipe.steps[stepIndex]
    val progress = (stepIndex + 1).toFloat() / recipe.steps.size.toFloat()
    val focusTimer = MiseState.focusTimer
    val focusTone = MiseState.focusTone
    val now = MiseState.nowMillis
    val openTimer = {
        navigator.openWindowContainer(MiseWindows.TIMER, MiseWindows.TIMER_TAG)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .miseBackdrop()
            .padding(horizontal = 30.dp, vertical = 22.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Eyebrow("Cook mode")
                Text(
                    text = recipe.title,
                    color = MiseColors.cream,
                    fontSize = 27.sp,
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                )
            }

            if (focusTimer != null) {
                val color = toneColor(focusTone)
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(color.copy(alpha = 0.14f))
                        .border(1.dp, color.copy(alpha = 0.55f), CircleShape)
                        .spatialHoverEffect()
                        .clickable(onClick = openTimer)
                        .padding(horizontal = 14.dp, vertical = 9.dp),
                ) {
                    Text(
                        text = "⏱ ${focusTimer.timeLabel(now)}",
                        color = color,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                    )
                }
            } else {
                MiseButton(
                    label = "Timer totem",
                    onClick = openTimer,
                    primary = false,
                    compact = true,
                )
            }

            Spacer(Modifier.width(10.dp))
            MiseButton(
                label = "Close",
                onClick = { navigator.closeWindowContainer() },
                primary = false,
                compact = true,
            )
        }

        Spacer(Modifier.height(10.dp))
        MiseProgress(fraction = progress)
        Spacer(Modifier.height(14.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .miseCard()
                .padding(26.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(CircleShape)
                        .background(MiseColors.amber.copy(alpha = 0.18f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "${stepIndex + 1}",
                        color = MiseColors.amber,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Spacer(Modifier.width(14.dp))
                Column {
                    Eyebrow("Step ${stepIndex + 1} of ${recipe.steps.size}")
                    Text(
                        text = "${stepIndex + 1} — ${recipe.title}",
                        color = MiseColors.creamMuted,
                        fontSize = 14.sp,
                        maxLines = 1,
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            Text(
                text = step.instruction,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                color = MiseColors.cream,
                fontSize = 30.sp,
                lineHeight = 42.sp,
                fontWeight = FontWeight.Medium,
            )

            val timerSeconds = step.timerSeconds
            if (timerSeconds != null) {
                Spacer(Modifier.height(12.dp))
                StepTimerRow(
                    recipe = recipe,
                    stepIndex = stepIndex,
                    timerSeconds = timerSeconds,
                )
            }
        }

        Spacer(Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            MiseButton(
                label = "Back",
                onClick = { MiseState.previousStep() },
                enabled = stepIndex > 0,
                primary = false,
                compact = true,
            )
            Spacer(Modifier.weight(1f))
            Text(
                text = "Step ${stepIndex + 1} of ${recipe.steps.size}",
                color = MiseColors.creamMuted,
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
            )
            Spacer(Modifier.weight(1f))
            MiseButton(
                label = if (CookNavigator.isLast(stepIndex, recipe.steps.size)) {
                    "Finish cooking"
                } else {
                    "Next step"
                },
                onClick = { MiseState.advanceStep() },
            )
        }
    }
}

@Composable
private fun StepTimerRow(
    recipe: Recipe,
    stepIndex: Int,
    timerSeconds: Int,
) {
    val existing = MiseState.timerForStep(recipe.id, stepIndex)
    val now = MiseState.nowMillis
    val toneColor = when {
        existing == null -> MiseColors.amber
        existing.status == TimerStatus.FINISHED -> MiseColors.coral
        existing.status == TimerStatus.PAUSED -> MiseColors.sage
        existing.isUrgent(now) -> MiseColors.coral
        else -> MiseColors.amber
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        MiseButton(
            label = if (existing == null) {
                "Start ${TimeFormat.clock(timerSeconds)} timer"
            } else {
                "Restart timer"
            },
            onClick = { MiseState.startStepTimer(recipe, stepIndex) },
            primary = existing == null || existing.status == TimerStatus.FINISHED,
            compact = true,
        )

        if (existing != null) {
            Text(
                text = existing.timeLabel(now),
                color = toneColor,
                fontSize = 30.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
            )
            if (existing.status == TimerStatus.FINISHED) {
                Text(
                    text = "Done!",
                    color = MiseColors.coral,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                )
            } else {
                MiseButton(
                    label = if (existing.status == TimerStatus.RUNNING) "Pause" else "Resume",
                    onClick = { MiseState.toggleTimer(existing.id) },
                    primary = false,
                    compact = true,
                )
            }
        }

        Spacer(Modifier.weight(1f))

        if (existing != null) {
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(MiseColors.coral.copy(alpha = 0.12f))
                    .spatialHoverEffect()
                    .clickable { MiseState.removeTimer(existing.id) }
                    .padding(horizontal = 14.dp, vertical = 9.dp),
            ) {
                Text(
                    text = "Clear",
                    color = MiseColors.coral,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
private fun EmptyCook(
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .miseBackdrop()
            .padding(36.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(text = "🍳", fontSize = 58.sp)
        Spacer(Modifier.height(12.dp))
        Eyebrow("Cook mode")
        Spacer(Modifier.height(6.dp))
        Text(
            text = "Start a recipe from the library to open its step-by-step guide.",
            color = MiseColors.creamMuted,
            fontSize = 20.sp,
        )
        Spacer(Modifier.height(18.dp))
        MiseButton(
            label = "Close window",
            onClick = onClose,
            primary = false,
        )
    }
}

@Composable
private fun CookDone(
    recipe: Recipe,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .miseBackdrop()
            .padding(36.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .size(120.dp)
                .clip(CircleShape)
                .background(MiseColors.amber.copy(alpha = 0.18f)),
            contentAlignment = Alignment.Center,
        ) {
            Text(text = recipe.emoji, fontSize = 62.sp)
        }
        Spacer(Modifier.height(16.dp))
        Eyebrow("Dinner is served")
        Spacer(Modifier.height(4.dp))
        Text(
            text = recipe.title,
            color = MiseColors.cream,
            fontSize = 36.sp,
            fontFamily = FontFamily.Serif,
            fontWeight = FontWeight.Bold,
            lineHeight = 42.sp,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = "You cooked all ${recipe.steps.size} steps. The kitchen is yours again.",
            color = MiseColors.creamMuted,
            fontSize = 18.sp,
        )
        Spacer(Modifier.height(24.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            MiseButton(
                label = "Cook again",
                onClick = { MiseState.restartCooking() },
            )
            MiseButton(
                label = "Back to library",
                onClick = onClose,
                primary = false,
            )
        }
    }
}

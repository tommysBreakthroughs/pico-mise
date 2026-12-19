package com.dawnclerk.mise.content

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dawnclerk.mise.logic.CookTimer
import com.dawnclerk.mise.logic.RecipeScaler
import com.dawnclerk.mise.logic.TimerTone
import com.dawnclerk.mise.model.Recipe
import com.dawnclerk.mise.navigation.MiseWindows
import com.dawnclerk.mise.state.MiseState
import com.dawnclerk.mise.ui.Eyebrow
import com.dawnclerk.mise.ui.MiseButton
import com.dawnclerk.mise.ui.MiseColors
import com.dawnclerk.mise.ui.MiseTag
import com.dawnclerk.mise.ui.miseBackdrop
import com.dawnclerk.mise.ui.miseCard
import com.dawnclerk.mise.ui.toneColor
import com.pico.spatial.ui.design.Text
import com.pico.spatial.ui.foundation.hover.spatialHoverEffect
import com.pico.spatial.ui.platform.containers.LocalSpatialNavigator

@Composable
fun HomePage(modifier: Modifier = Modifier) {
    val navigator = LocalSpatialNavigator.current
    val recipe = MiseState.selectedRecipe
    val servings = MiseState.servingsFor(recipe)
    val openCook: () -> Unit = {
        MiseState.startCooking(recipe)
        navigator.openWindowContainer(MiseWindows.COOK, MiseWindows.COOK_TAG)
    }
    val openTimer: () -> Unit = {
        navigator.openWindowContainer(MiseWindows.TIMER, MiseWindows.TIMER_TAG)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .miseBackdrop()
            .padding(horizontal = 34.dp, vertical = 26.dp),
    ) {
        HomeHeader(
            activeTimer = MiseState.focusTimer,
            now = MiseState.nowMillis,
            tone = MiseState.focusTone,
            onOpenCook = openCook,
            onOpenTimer = openTimer,
        )

        if (MiseState.welcomeVisible) {
            Spacer(Modifier.height(10.dp))
            WelcomeStrip(onDismiss = { MiseState.dismissWelcome() })
        }

        Spacer(Modifier.height(16.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            horizontalArrangement = Arrangement.spacedBy(22.dp),
        ) {
            Column(
                modifier = Modifier
                    .weight(0.86f)
                    .fillMaxHeight(),
            ) {
                Eyebrow("The library")
                Spacer(Modifier.height(8.dp))
                RecipeLibrary(
                    selected = recipe,
                    onSelect = { MiseState.selectRecipe(it) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                )
            }

            RecipeDetail(
                recipe = recipe,
                servings = servings,
                onDecreaseServings = { MiseState.adjustServings(recipe, -1) },
                onIncreaseServings = { MiseState.adjustServings(recipe, 1) },
                onStartCooking = openCook,
                onOpenTimer = openTimer,
                modifier = Modifier
                    .weight(1.14f)
                    .fillMaxHeight(),
            )
        }
    }
}

@Composable
private fun HomeHeader(
    activeTimer: CookTimer?,
    now: Long,
    tone: TimerTone,
    onOpenCook: () -> Unit,
    onOpenTimer: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(11.dp)
                .clip(CircleShape)
                .background(MiseColors.amber),
        )
        Spacer(Modifier.width(12.dp))
        Column {
            Text(
                text = "MISE",
                color = MiseColors.cream,
                fontSize = 38.sp,
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp,
                lineHeight = 40.sp,
            )
            Eyebrow("Spatial cooking copilot")
        }

        Spacer(Modifier.weight(1f))

        if (activeTimer != null) {
            val color = toneColor(tone)
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(color.copy(alpha = 0.14f))
                    .border(1.dp, color.copy(alpha = 0.55f), CircleShape)
                    .spatialHoverEffect()
                    .clickable(onClick = onOpenTimer)
                    .padding(horizontal = 16.dp, vertical = 10.dp),
            ) {
                Text(
                    text = "⏱ ${activeTimer.timeLabel(now)}",
                    color = color,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                )
            }
            Spacer(Modifier.width(10.dp))
        } else {
            MiseButton(
                label = "Timer totem",
                onClick = onOpenTimer,
                primary = false,
                compact = true,
            )
            Spacer(Modifier.width(10.dp))
        }

        MiseButton(
            label = "Cook mode",
            onClick = onOpenCook,
            compact = true,
        )
    }
}

@Composable
private fun WelcomeStrip(onDismiss: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(MiseColors.amber.copy(alpha = 0.12f))
            .border(1.dp, MiseColors.amber.copy(alpha = 0.35f), RoundedCornerShape(18.dp))
            .padding(start = 18.dp, end = 10.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = "New here? Pick a recipe, open Cook mode, then keep the Timer totem in view. " +
                "Every window can live wherever you place it.",
            color = MiseColors.cream,
            fontSize = 15.sp,
            lineHeight = 20.sp,
            modifier = Modifier.weight(1f),
        )
        Spacer(Modifier.width(12.dp))
        MiseButton(
            label = "Got it",
            onClick = onDismiss,
            primary = false,
            compact = true,
        )
    }
}

@Composable
private fun RecipeLibrary(
    selected: Recipe,
    onSelect: (Recipe) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        com.dawnclerk.mise.model.RecipeCatalog.recipes.forEach { recipe ->
            RecipeRow(
                recipe = recipe,
                servings = MiseState.servingsFor(recipe),
                selected = recipe.id == selected.id,
                onClick = { onSelect(recipe) },
            )
        }
    }
}

@Composable
private fun RecipeRow(
    recipe: Recipe,
    servings: Int,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(20.dp)
    val background = if (selected) {
        MiseColors.amber.copy(alpha = 0.16f)
    } else {
        Color.White.copy(alpha = 0.045f)
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(background, shape)
            .border(
                width = 1.dp,
                color = if (selected) MiseColors.amber.copy(alpha = 0.6f) else MiseColors.line,
                shape = shape,
            )
            .spatialHoverEffect()
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(MiseColors.amber.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center,
        ) {
            Text(text = recipe.emoji, fontSize = 24.sp)
        }
        Spacer(Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = recipe.title,
                color = MiseColors.cream,
                fontSize = 17.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = "${recipe.minutes} min · ${recipe.difficulty.label} · Serves $servings",
                color = MiseColors.creamMuted,
                fontSize = 13.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        if (selected) {
            Box(
                modifier = Modifier
                    .size(9.dp)
                    .clip(CircleShape)
                    .background(MiseColors.amber),
            )
        }
    }
}

@Composable
private fun RecipeDetail(
    recipe: Recipe,
    servings: Int,
    onDecreaseServings: () -> Unit,
    onIncreaseServings: () -> Unit,
    onStartCooking: () -> Unit,
    onOpenTimer: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .miseCard()
            .padding(24.dp),
    ) {
        Row(verticalAlignment = Alignment.Top) {
            Box(
                modifier = Modifier
                    .size(84.dp)
                    .clip(CircleShape)
                    .background(MiseColors.amber.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center,
            ) {
                Text(text = recipe.emoji, fontSize = 42.sp)
            }
            Spacer(Modifier.width(18.dp))
            Column(modifier = Modifier.weight(1f)) {
                Eyebrow("Tonight's pick")
                Spacer(Modifier.height(2.dp))
                Text(
                    text = recipe.title,
                    color = MiseColors.cream,
                    fontSize = 30.sp,
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold,
                    lineHeight = 34.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(3.dp))
                Text(
                    text = recipe.subtitle,
                    color = MiseColors.creamMuted,
                    fontSize = 15.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                    MiseTag("${recipe.minutes} min")
                    MiseTag(recipe.difficulty.label)
                    recipe.tags.take(2).forEach { MiseTag(it) }
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Eyebrow("Ingredients")
            Spacer(Modifier.weight(1f))
            ServingsStepper(
                servings = servings,
                onDecrease = onDecreaseServings,
                onIncrease = onIncreaseServings,
            )
        }

        Spacer(Modifier.height(8.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            RecipeScaler.scale(recipe, servings).forEach { ingredient ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(MiseColors.amber.copy(alpha = 0.8f)),
                    )
                    Spacer(Modifier.width(11.dp))
                    Text(
                        text = ingredient.text,
                        color = MiseColors.cream.copy(alpha = 0.93f),
                        fontSize = 16.sp,
                        lineHeight = 22.sp,
                    )
                }
            }
        }

        Spacer(Modifier.height(10.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(Color.White.copy(alpha = 0.045f))
                .padding(horizontal = 14.dp, vertical = 12.dp),
        ) {
            Text(
                text = "Tip  ${recipe.tip}",
                color = MiseColors.creamMuted,
                fontSize = 14.sp,
                lineHeight = 20.sp,
            )
        }

        Spacer(Modifier.height(14.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            MiseButton(
                label = "Start cooking",
                onClick = onStartCooking,
                modifier = Modifier.weight(1f),
            )
            MiseButton(
                label = "Timer totem",
                onClick = onOpenTimer,
                primary = false,
            )
        }
    }
}

@Composable
private fun ServingsStepper(
    servings: Int,
    onDecrease: () -> Unit,
    onIncrease: () -> Unit,
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        MiseButton(
            label = "−",
            onClick = onDecrease,
            primary = false,
            compact = true,
            enabled = servings > 1,
        )
        Text(
            text = "Serves $servings",
            color = MiseColors.cream,
            fontSize = 15.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(horizontal = 12.dp),
        )
        MiseButton(
            label = "+",
            onClick = onIncrease,
            primary = false,
            compact = true,
            enabled = servings < 12,
        )
    }
}

package com.dawnclerk.mise.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dawnclerk.mise.logic.TimerTone
import com.pico.spatial.ui.design.Text
import com.pico.spatial.ui.foundation.hover.spatialHoverEffect

object MiseColors {
    val ink = Color(0xFF17120F)
    val inkSoft = Color(0xFF221A15)
    val card = Color(0xFF2C211A)
    val cardRaised = Color(0xFF382A21)
    val cream = Color(0xFFF8EEE0)
    val creamMuted = Color(0xFFB9A794)
    val creamFaint = Color(0xFF8D7C6C)
    val amber = Color(0xFFF1B249)
    val amberDeep = Color(0xFFD08A27)
    val sage = Color(0xFF9BB594)
    val coral = Color(0xFFE46B4F)
    val line = Color(0x33F8EEE0)
    val backdropStart = Color(0xF51A1411)
    val backdropEnd = Color(0xF52C1F17)
}

fun Modifier.miseBackdrop(): Modifier = background(
    Brush.linearGradient(
        colors = listOf(MiseColors.backdropStart, MiseColors.backdropEnd),
    ),
)

fun Modifier.miseCard(
    shape: Shape = RoundedCornerShape(28.dp),
    color: Color = MiseColors.card.copy(alpha = 0.88f),
): Modifier = this
    .clip(shape)
    .background(color, shape)
    .border(1.dp, MiseColors.line, shape)

@Composable
fun Eyebrow(text: String, color: Color = MiseColors.amber) {
    Text(
        text = text.uppercase(),
        color = color,
        fontSize = 13.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 2.5.sp,
        maxLines = 1,
    )
}

@Composable
fun MiseButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    primary: Boolean = true,
    enabled: Boolean = true,
    compact: Boolean = false,
) {
    val shape = RoundedCornerShape(if (compact) 12.dp else 16.dp)
    val background = when {
        !enabled -> Color.White.copy(alpha = 0.05f)
        primary -> MiseColors.amber
        else -> Color.White.copy(alpha = 0.08f)
    }
    val contentColor = when {
        !enabled -> MiseColors.creamMuted.copy(alpha = 0.45f)
        primary -> MiseColors.ink
        else -> MiseColors.cream
    }
    Box(
        modifier = modifier
            .clip(shape)
            .background(background, shape)
            .then(
                if (primary && enabled) {
                    Modifier.border(1.dp, MiseColors.amber.copy(alpha = 0.5f), shape)
                } else {
                    Modifier
                },
            )
            .spatialHoverEffect()
            .clickable(enabled = enabled, onClick = onClick)
            .padding(
                horizontal = if (compact) 14.dp else 22.dp,
                vertical = if (compact) 9.dp else 14.dp,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            color = contentColor,
            fontSize = if (compact) 15.sp else 18.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
        )
    }
}

@Composable
fun MiseTag(text: String) {
    Box(
        modifier = Modifier
            .clip(CircleShape)
            .background(Color.White.copy(alpha = 0.07f))
            .padding(horizontal = 10.dp, vertical = 5.dp),
    ) {
        Text(
            text = text,
            color = MiseColors.creamMuted,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
        )
    }
}

@Composable
fun MiseProgress(
    fraction: Float,
    modifier: Modifier = Modifier,
    color: Color = MiseColors.amber,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(8.dp)
            .clip(CircleShape)
            .background(Color.White.copy(alpha = 0.08f)),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(fraction.coerceIn(0f, 1f))
                .fillMaxHeight()
                .background(color),
        )
    }
}

fun toneColor(tone: TimerTone): Color = when (tone) {
    TimerTone.IDLE -> MiseColors.creamFaint
    TimerTone.RUNNING -> MiseColors.amber
    TimerTone.URGENT -> MiseColors.coral
    TimerTone.PAUSED -> MiseColors.sage
    TimerTone.FINISHED -> MiseColors.coral
}

package com.dawnclerk.mise.content

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dawnclerk.mise.logic.CookTimer
import com.dawnclerk.mise.logic.TimerStatus
import com.dawnclerk.mise.logic.TimerTone
import com.dawnclerk.mise.navigation.MiseWindows
import com.dawnclerk.mise.state.MiseState
import com.dawnclerk.mise.ui.Eyebrow
import com.dawnclerk.mise.ui.MiseButton
import com.dawnclerk.mise.ui.MiseColors
import com.dawnclerk.mise.ui.toneColor
import com.pico.spatial.core.ecs.ModelComponent
import com.pico.spatial.core.ecs.ModelEntity
import com.pico.spatial.core.ecs.TransformComponent
import com.pico.spatial.core.ecs.resource.BlendingMode
import com.pico.spatial.core.ecs.resource.MeshResource
import com.pico.spatial.core.ecs.resource.PhysicallyBasedMaterial
import com.pico.spatial.core.math.Color4
import com.pico.spatial.core.math.EulerAngles
import com.pico.spatial.core.math.Vector3
import com.pico.spatial.ui.design.Text
import com.pico.spatial.ui.foundation.content.SpatialView
import com.pico.spatial.ui.foundation.material.backgroundMaterial
import com.pico.spatial.ui.platform.containers.LocalSpatialNavigator
import kotlin.math.cos
import kotlin.math.sin

private data class TimerSkin(
    val core: Color4,
    val shell: Color4,
)

private fun skinFor(tone: TimerTone): TimerSkin = when (tone) {
    TimerTone.IDLE -> TimerSkin(
        core = Color4(0.55f, 0.46f, 0.36f, 1f),
        shell = Color4(0.55f, 0.46f, 0.36f, 0.16f),
    )
    TimerTone.RUNNING -> TimerSkin(
        core = Color4(0.95f, 0.69f, 0.27f, 1f),
        shell = Color4(0.95f, 0.69f, 0.27f, 0.22f),
    )
    TimerTone.URGENT -> TimerSkin(
        core = Color4(0.90f, 0.40f, 0.29f, 1f),
        shell = Color4(0.90f, 0.40f, 0.29f, 0.30f),
    )
    TimerTone.PAUSED -> TimerSkin(
        core = Color4(0.61f, 0.73f, 0.57f, 1f),
        shell = Color4(0.61f, 0.73f, 0.57f, 0.24f),
    )
    TimerTone.FINISHED -> TimerSkin(
        core = Color4(0.96f, 0.42f, 0.29f, 1f),
        shell = Color4(0.96f, 0.42f, 0.29f, 0.40f),
    )
}

/**
 * A volumetric, self-lit timepiece. The cube's colour, spin and orbiting
 * satellites follow the most urgent timer, so time has a physical presence
 * in the room instead of hiding in a tab.
 */
@Composable
fun TimerVolume(modifier: Modifier = Modifier) {
    val navigator = LocalSpatialNavigator.current
    val now = MiseState.nowMillis
    val focus = MiseState.focusTimer
    val tone = MiseState.focusTone
    val skin = skinFor(tone)
    val progress = focus?.progress(now) ?: 0f
    val timerAngle = when (focus?.status) {
        TimerStatus.RUNNING, TimerStatus.PAUSED -> progress * 360f
        TimerStatus.FINISHED -> 360f
        null -> 18f
    }
    val orbitAngle = when (focus?.status) {
        TimerStatus.RUNNING, TimerStatus.PAUSED, TimerStatus.FINISHED -> progress * 360f
        null -> 0f
    }
    val activeTimerCount = MiseState.timers.count {
        it.status == TimerStatus.RUNNING || it.status == TimerStatus.PAUSED
    }

    SpatialView(
        modifier = modifier.fillMaxSize(),
        initial = { content, attachments ->
            val coreMaterial = PhysicallyBasedMaterial.create(BlendingMode.OPAQUE).apply {
                setBaseColor(skin.core)
                setMetallic(0.35f)
                setRoughness(0.22f)
            }
            val core = ModelEntity(
                mesh = MeshResource.createBox(size = Vector3(0.26f), cornerRadius = 0.055f),
                material = coreMaterial,
            )
            core.components[TransformComponent::class.java]?.apply {
                setPosition(Vector3(-0.16f, 0f, 0f))
                setEulerAngles(EulerAngles(0f, timerAngle, 0f))
            }
            core.setName("mise-core")
            content.addEntity(core)

            val shellMaterial = PhysicallyBasedMaterial.create(BlendingMode.TRANSPARENT).apply {
                setBaseColor(skin.shell)
                setMetallic(0.10f)
                setRoughness(0.12f)
            }
            val shell = ModelEntity(
                mesh = MeshResource.createBox(size = Vector3(0.43f), cornerRadius = 0.10f),
                material = shellMaterial,
            )
            shell.components[TransformComponent::class.java]?.apply {
                setPosition(Vector3(-0.16f, 0f, 0f))
                setEulerAngles(EulerAngles(0f, -timerAngle * 0.55f, 0f))
            }
            shell.setName("mise-shell")
            content.addEntity(shell)

            for (index in 0 until 3) {
                val satellite = ModelEntity(
                    mesh = MeshResource.createBox(size = Vector3(0.075f), cornerRadius = 0.02f),
                    material = PhysicallyBasedMaterial.create(BlendingMode.OPAQUE).apply {
                        setBaseColor(skin.core)
                        setMetallic(0.45f)
                        setRoughness(0.2f)
                    },
                )
                satellite.setName("mise-sat-$index")
                content.addEntity(satellite)
            }

            attachments.entity(id = MiseWindows.TIMER_PANEL)?.apply {
                components[TransformComponent::class.java]?.apply {
                    setPosition(Vector3(0.25f, 0.00f, 0.08f))
                }
                content.addEntity(this)
            }
        },
        update = { content, _ ->
            val core = content.entities.find { it.getName() == "mise-core" }
            val shell = content.entities.find { it.getName() == "mise-shell" }

            core?.components?.get(TransformComponent::class.java)?.apply {
                setEulerAngles(EulerAngles(0f, timerAngle, 0f))
            }
            shell?.components?.get(TransformComponent::class.java)?.apply {
                setEulerAngles(EulerAngles(0f, -timerAngle * 0.55f, 0f))
            }

            val coreMaterial =
                core?.components?.get(ModelComponent::class.java)?.materials?.get(0) as? PhysicallyBasedMaterial
            coreMaterial?.setBaseColor(skin.core)
            val shellMaterial =
                shell?.components?.get(ModelComponent::class.java)?.materials?.get(0) as? PhysicallyBasedMaterial
            shellMaterial?.setBaseColor(skin.shell)

            for (index in 0 until 3) {
                val satellite = content.entities.find { it.getName() == "mise-sat-$index" } ?: continue
                val theta = Math.toRadians((orbitAngle + index * 120f).toDouble())
                satellite.components[TransformComponent::class.java]?.apply {
                    setPosition(
                        Vector3(
                            x = -0.16f + 0.24f * cos(theta).toFloat(),
                            y = 0.045f * sin(theta * 2.0).toFloat(),
                            z = 0.28f * sin(theta).toFloat(),
                        ),
                    )
                    setEulerAngles(EulerAngles(orbitAngle, orbitAngle * 0.6f, 0f))
                }
                val satelliteMaterial =
                    satellite.components[ModelComponent::class.java]?.materials?.get(0) as? PhysicallyBasedMaterial
                satelliteMaterial?.setBaseColor(skin.core)
            }
        },
        attachments = {
            AttachmentPanel(id = MiseWindows.TIMER_PANEL) {
                TimerPanel(
                    focus = focus,
                    tone = tone,
                    now = now,
                    activeTimerCount = activeTimerCount,
                    onQuick = { minutes -> MiseState.startQuickTimer(minutes) },
                    onClose = { navigator.closeWindowContainer() },
                )
            }
        },
    )
}

@Composable
private fun TimerPanel(
    focus: CookTimer?,
    tone: TimerTone,
    now: Long,
    activeTimerCount: Int,
    onQuick: (Int) -> Unit,
    onClose: () -> Unit,
) {
    val accent = toneColor(tone)
    Column(
        modifier = Modifier
            .size(width = 350.dp, height = 330.dp)
            .backgroundMaterial()
            .clip(RoundedCornerShape(28.dp))
            .background(MiseColors.card.copy(alpha = 0.93f), RoundedCornerShape(28.dp))
            .padding(24.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Eyebrow(if (activeTimerCount > 1) "Timer totem · $activeTimerCount active" else "Timer totem")
            Spacer(Modifier.weight(1f))
            MiseButton(
                label = "Close",
                onClick = onClose,
                primary = false,
                compact = true,
            )
        }

        Spacer(Modifier.height(6.dp))

        if (focus == null) {
            Text(
                text = "No timer running",
                color = MiseColors.creamMuted,
                fontSize = 24.sp,
                fontWeight = FontWeight.Medium,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Start a step timer or choose a quick timer below.",
                color = MiseColors.creamFaint,
                fontSize = 14.sp,
                lineHeight = 18.sp,
            )
        } else {
            Text(
                text = if (focus.recipeTitle.isBlank()) {
                    "Quick timer"
                } else {
                    "${focus.recipeTitle} · ${focus.label}"
                },
                color = MiseColors.creamMuted,
                fontSize = 14.sp,
                maxLines = 1,
            )
            Text(
                text = focus.timeLabel(now),
                color = accent,
                fontSize = 48.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
            )
            if (focus.status == TimerStatus.FINISHED) {
                Text(
                    text = "Time is up",
                    color = MiseColors.creamMuted,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                )
            }
        }

        Spacer(Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            MiseButton(
                label = "1 min",
                onClick = { onQuick(1) },
                primary = false,
                compact = true,
            )
            MiseButton(
                label = "5 min",
                onClick = { onQuick(5) },
                primary = false,
                compact = true,
            )
            MiseButton(
                label = "10 min",
                onClick = { onQuick(10) },
                primary = false,
                compact = true,
            )
        }

        Spacer(Modifier.height(8.dp))

        if (focus != null) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (focus.status != TimerStatus.FINISHED) {
                    MiseButton(
                        label = if (focus.status == TimerStatus.RUNNING) "Pause" else "Resume",
                        onClick = { MiseState.toggleTimer(focus.id) },
                        primary = false,
                        compact = true,
                    )
                }
                MiseButton(
                    label = "Restart",
                    onClick = { MiseState.restartTimer(focus.id) },
                    primary = false,
                    compact = true,
                )
                MiseButton(
                    label = "Clear",
                    onClick = { MiseState.removeTimer(focus.id) },
                    primary = false,
                    compact = true,
                )
            }
        }
    }
}

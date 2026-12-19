package com.dawnclerk.mise.logic

import java.util.Locale

enum class TimerStatus { RUNNING, PAUSED, FINISHED }

data class CookTimer(
    val id: String,
    val label: String,
    val recipeTitle: String,
    val totalSeconds: Int,
    val status: TimerStatus,
    val endsAtMillis: Long?,
    val remainingWhenPaused: Int,
) {
    init {
        require(totalSeconds > 0) { "A timer needs at least one second." }
    }

    fun remainingSeconds(nowMillis: Long): Int {
        return when (status) {
            TimerStatus.FINISHED -> 0
            TimerStatus.PAUSED -> remainingWhenPaused.coerceIn(0, totalSeconds)
            TimerStatus.RUNNING -> {
                val end = endsAtMillis ?: return 0
                val remaining = ((end - nowMillis + 999L) / 1000L)
                remaining.coerceIn(0L, totalSeconds.toLong()).toInt()
            }
        }
    }

    fun progress(nowMillis: Long): Float {
        val total = totalSeconds.coerceAtLeast(1).toFloat()
        return (1f - remainingSeconds(nowMillis) / total).coerceIn(0f, 1f)
    }

    fun isUrgent(nowMillis: Long): Boolean =
        status == TimerStatus.RUNNING && remainingSeconds(nowMillis) in 1..60

    fun timeLabel(nowMillis: Long): String = TimeFormat.clock(remainingSeconds(nowMillis))

    fun pause(nowMillis: Long): CookTimer {
        if (status != TimerStatus.RUNNING) return this
        val remaining = remainingSeconds(nowMillis)
        if (remaining <= 0) {
            return copy(status = TimerStatus.FINISHED, remainingWhenPaused = 0, endsAtMillis = null)
        }
        return copy(status = TimerStatus.PAUSED, remainingWhenPaused = remaining, endsAtMillis = null)
    }

    fun resume(nowMillis: Long): CookTimer {
        if (status != TimerStatus.PAUSED) return this
        val remaining = remainingWhenPaused
        if (remaining <= 0) {
            return copy(status = TimerStatus.FINISHED, remainingWhenPaused = 0, endsAtMillis = null)
        }
        return copy(
            status = TimerStatus.RUNNING,
            endsAtMillis = nowMillis + remaining * 1000L,
            remainingWhenPaused = remaining,
        )
    }

    fun restart(nowMillis: Long): CookTimer = copy(
        status = TimerStatus.RUNNING,
        endsAtMillis = nowMillis + totalSeconds * 1000L,
        remainingWhenPaused = totalSeconds,
    )

    fun markFinished(nowMillis: Long): CookTimer {
        if (status == TimerStatus.RUNNING && remainingSeconds(nowMillis) == 0) {
            return copy(status = TimerStatus.FINISHED, remainingWhenPaused = 0, endsAtMillis = null)
        }
        return this
    }

    companion object {
        fun start(
            id: String,
            label: String,
            recipeTitle: String,
            totalSeconds: Int,
            nowMillis: Long,
        ): CookTimer {
            val safeSeconds = totalSeconds.coerceAtLeast(1)
            return CookTimer(
                id = id,
                label = label,
                recipeTitle = recipeTitle,
                totalSeconds = safeSeconds,
                status = TimerStatus.RUNNING,
                endsAtMillis = nowMillis + safeSeconds * 1000L,
                remainingWhenPaused = safeSeconds,
            )
        }
    }
}

object TimeFormat {
    fun clock(seconds: Int): String {
        val safe = seconds.coerceAtLeast(0)
        val hours = safe / 3600
        val minutes = (safe % 3600) / 60
        val secs = safe % 60
        return if (hours > 0) {
            String.format(Locale.US, "%d:%02d:%02d", hours, minutes, secs)
        } else {
            String.format(Locale.US, "%d:%02d", minutes, secs)
        }
    }
}

enum class TimerTone { IDLE, RUNNING, URGENT, PAUSED, FINISHED }

/**
 * The timer window follows the most urgent running timer. If nothing is
 * running, a paused timer is shown, then the newest finished timer.
 */
object TimerFocus {
    fun focus(timers: List<CookTimer>, nowMillis: Long): CookTimer? {
        return timers
            .filter { it.status == TimerStatus.RUNNING }
            .minByOrNull { it.remainingSeconds(nowMillis) }
            ?: timers
                .filter { it.status == TimerStatus.PAUSED }
                .minByOrNull { it.remainingSeconds(nowMillis) }
            ?: timers.firstOrNull { it.status == TimerStatus.FINISHED }
    }

    fun tone(timer: CookTimer?, nowMillis: Long): TimerTone {
        if (timer == null) return TimerTone.IDLE
        return when {
            timer.status == TimerStatus.FINISHED -> TimerTone.FINISHED
            timer.status == TimerStatus.PAUSED -> TimerTone.PAUSED
            timer.remainingSeconds(nowMillis) <= 60 -> TimerTone.URGENT
            else -> TimerTone.RUNNING
        }
    }
}

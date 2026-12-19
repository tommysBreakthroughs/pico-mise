package com.dawnclerk.mise

import com.dawnclerk.mise.logic.CookTimer
import com.dawnclerk.mise.logic.TimeFormat
import com.dawnclerk.mise.logic.TimerFocus
import com.dawnclerk.mise.logic.TimerStatus
import com.dawnclerk.mise.logic.TimerTone
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CookTimerTest {

    private fun timer(seconds: Int, now: Long = 1_000L) = CookTimer.start(
        id = "step:test:0",
        label = "Step 1",
        recipeTitle = "Test Recipe",
        totalSeconds = seconds,
        nowMillis = now,
    )

    @Test
    fun runningTimerCountsDownFromItsStartTime() {
        val t = timer(300, now = 0L)
        assertEquals(300, t.remainingSeconds(0L))
        assertEquals(299, t.remainingSeconds(1_000L))
        assertEquals(150, t.remainingSeconds(150_000L))
        assertEquals(1, t.remainingSeconds(299_000L))
        assertEquals(0, t.remainingSeconds(300_000L))
        assertEquals(0, t.remainingSeconds(999_000L))
    }

    @Test
    fun pauseFreezesAndResumeContinuesWithoutLosingTime() {
        val running = timer(300, now = 0L)
        val paused = running.pause(10_000L)
        assertEquals(TimerStatus.PAUSED, paused.status)
        assertEquals(290, paused.remainingSeconds(10_000L))
        assertEquals(290, paused.remainingSeconds(90_000L))
        assertNull(paused.endsAtMillis)

        val resumed = paused.resume(90_000L)
        assertEquals(TimerStatus.RUNNING, resumed.status)
        assertEquals(290, resumed.remainingSeconds(90_000L))
        assertEquals(380_000L, resumed.endsAtMillis)
        assertEquals(0, resumed.remainingSeconds(380_000L))
    }

    @Test
    fun finishIsDetectedOnlyOnceTheClockReachesZero() {
        val running = timer(30, now = 0L)
        assertEquals(TimerStatus.RUNNING, running.markFinished(29_999L).status)
        val finished = running.markFinished(30_000L)
        assertEquals(TimerStatus.FINISHED, finished.status)
        assertEquals(0, finished.remainingSeconds(30_000L))
        assertNull(finished.endsAtMillis)
    }

    @Test
    fun restartingResetsTheFullDuration() {
        val finished = timer(30, now = 0L).markFinished(30_000L)
        val restarted = finished.restart(50_000L)
        assertEquals(TimerStatus.RUNNING, restarted.status)
        assertEquals(30, restarted.remainingSeconds(50_000L))
        assertEquals(80_000L, restarted.endsAtMillis)
    }

    @Test
    fun progressAndUrgencyTrackTheRemainingTime() {
        val t = timer(300, now = 0L)
        assertEquals(0f, t.progress(0L), 0.001f)
        assertEquals(0.5f, t.progress(150_000L), 0.001f)
        assertEquals(1f, t.progress(300_000L), 0.001f)
        assertTrue(t.isUrgent(240_000L))
        assertTrue(t.isUrgent(299_000L))
        assertEquals(false, t.isUrgent(239_000L))
        assertEquals(false, t.markFinished(300_000L).isUrgent(300_000L))
    }

    @Test
    fun clockFormattingSupportsMinutesAndHours() {
        assertEquals("0:00", TimeFormat.clock(0))
        assertEquals("0:30", TimeFormat.clock(30))
        assertEquals("1:05", TimeFormat.clock(65))
        assertEquals("10:00", TimeFormat.clock(600))
        assertEquals("1:01:01", TimeFormat.clock(3661))
        assertEquals("4:00:00", TimeFormat.clock(14_400))
        assertEquals("0:00", TimeFormat.clock(-5))
    }

    @Test
    fun focusPrefersTheMostUrgentRunningTimer() {
        val a = CookTimer.start("a", "A", "", 200, 0L)
        val b = CookTimer.start("b", "B", "", 100, 0L)
        val c = CookTimer.start("c", "C", "", 50, 0L).pause(0L)
        assertEquals("b", TimerFocus.focus(listOf(a, b, c), 0L)!!.id)
    }

    @Test
    fun focusFallsBackToPausedThenFinished() {
        val paused = CookTimer.start("p", "P", "", 100, 0L).pause(0L)
        val finished = CookTimer.start("f", "F", "", 30, 0L).markFinished(30_000L)
        assertEquals("p", TimerFocus.focus(listOf(finished, paused), 1_000L)!!.id)
        assertEquals("f", TimerFocus.focus(listOf(finished), 1_000L)!!.id)
        assertNull(TimerFocus.focus(emptyList(), 1_000L))
    }

    @Test
    fun tonesMapTheTimerStateForTheSpatialTotem() {
        val idleNow = 100_000L
        assertEquals(TimerTone.IDLE, TimerFocus.tone(null, idleNow))
        assertEquals(TimerTone.RUNNING, TimerFocus.tone(timer(300, 0L), 50_000L))
        assertEquals(TimerTone.URGENT, TimerFocus.tone(timer(300, 0L), 250_000L))
        assertEquals(TimerTone.PAUSED, TimerFocus.tone(timer(300, 0L).pause(10_000L), 20_000L))
        assertEquals(TimerTone.FINISHED, TimerFocus.tone(timer(30, 0L).markFinished(30_000L), 40_000L))
    }
}

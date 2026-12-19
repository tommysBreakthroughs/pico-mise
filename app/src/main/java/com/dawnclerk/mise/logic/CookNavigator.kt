package com.dawnclerk.mise.logic

/** Pure step navigation used by the Cook Mode screen. */
object CookNavigator {
    fun previous(current: Int): Int = (current - 1).coerceAtLeast(0)

    fun next(current: Int, stepCount: Int): Int {
        if (stepCount <= 0) return 0
        return (current + 1).coerceAtMost(stepCount - 1)
    }

    fun isLast(current: Int, stepCount: Int): Boolean =
        stepCount > 0 && current >= stepCount - 1

    fun clamp(current: Int, stepCount: Int): Int {
        if (stepCount <= 0) return 0
        return current.coerceIn(0, stepCount - 1)
    }
}

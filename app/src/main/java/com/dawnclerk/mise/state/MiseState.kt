package com.dawnclerk.mise.state

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.dawnclerk.mise.logic.CookNavigator
import com.dawnclerk.mise.logic.CookTimer
import com.dawnclerk.mise.logic.TimerFocus
import com.dawnclerk.mise.logic.TimerStatus
import com.dawnclerk.mise.logic.TimerTone
import com.dawnclerk.mise.model.Recipe
import com.dawnclerk.mise.model.RecipeCatalog
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/**
 * One source of truth shared by the library, cook mode and the volumetric
 * timer totem. Compose snapshot state keeps the three windows in sync.
 */
object MiseState {

    private const val STEP_TIMER_PREFIX = "step:"

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var tickerJob: Job? = null

    private var nowMillisState by mutableLongStateOf(System.currentTimeMillis())
    val nowMillis: Long get() = nowMillisState

    val timers = mutableStateListOf<CookTimer>()

    var selectedRecipeId by mutableStateOf(RecipeCatalog.recipes.first().id)
    private val servingsByRecipe = mutableStateMapOf<String, Int>()

    var cookRecipeId by mutableStateOf<String?>(null)
    var cookStepIndex by mutableIntStateOf(0)
    var cookFinished by mutableStateOf(false)

    var welcomeVisible by mutableStateOf(true)

    /** Set once by the Application so every finished timer can chime. */
    var onTimerFinished: (() -> Unit)? = null

    val selectedRecipe: Recipe
        get() = RecipeCatalog.get(selectedRecipeId) ?: RecipeCatalog.recipes.first()

    val cookRecipe: Recipe?
        get() = RecipeCatalog.get(cookRecipeId)

    fun selectRecipe(recipe: Recipe) {
        selectedRecipeId = recipe.id
    }

    fun servingsFor(recipe: Recipe): Int =
        servingsByRecipe[recipe.id] ?: recipe.baseServings

    fun adjustServings(recipe: Recipe, delta: Int) {
        val next = (servingsFor(recipe) + delta).coerceIn(1, 12)
        servingsByRecipe[recipe.id] = next
    }

    fun startCooking(recipe: Recipe) {
        // A recipe switch retires old step timers; quick timers keep running.
        timers.removeAll { it.id.startsWith(STEP_TIMER_PREFIX) }
        cookRecipeId = recipe.id
        cookStepIndex = 0
        cookFinished = false
        nowMillisState = System.currentTimeMillis()
    }

    fun advanceStep() {
        val recipe = cookRecipe ?: return
        if (CookNavigator.isLast(cookStepIndex, recipe.steps.size)) {
            cookFinished = true
        } else {
            cookStepIndex = CookNavigator.next(cookStepIndex, recipe.steps.size)
        }
    }

    fun previousStep() {
        cookFinished = false
        cookStepIndex = CookNavigator.previous(cookStepIndex)
    }

    fun finishCooking() {
        cookFinished = true
    }

    fun restartCooking() {
        cookStepIndex = 0
        cookFinished = false
    }

    fun dismissWelcome() {
        welcomeVisible = false
    }

    fun timersForRecipe(recipeId: String): List<CookTimer> =
        timers.filter { it.id.startsWith("$STEP_TIMER_PREFIX$recipeId:") }

    fun timerForStep(recipeId: String, stepIndex: Int): CookTimer? =
        timers.firstOrNull { it.id == "$STEP_TIMER_PREFIX$recipeId:$stepIndex" }

    fun startStepTimer(recipe: Recipe, stepIndex: Int) {
        val step = recipe.steps.getOrNull(stepIndex) ?: return
        val seconds = step.timerSeconds ?: return
        val id = "$STEP_TIMER_PREFIX${recipe.id}:$stepIndex"
        val now = System.currentTimeMillis()
        timers.removeAll { it.id == id }
        timers.add(
            index = 0,
            element = CookTimer.start(
                id = id,
                label = "Step ${stepIndex + 1}",
                recipeTitle = recipe.title,
                totalSeconds = seconds,
                nowMillis = now,
            ),
        )
        nowMillisState = now
    }

    fun startQuickTimer(minutes: Int) {
        if (minutes <= 0) return
        val id = "quick:$minutes"
        val now = System.currentTimeMillis()
        timers.removeAll { it.id == id }
        timers.add(
            index = 0,
            element = CookTimer.start(
                id = id,
                label = "Quick timer",
                recipeTitle = "",
                totalSeconds = minutes * 60,
                nowMillis = now,
            ),
        )
        nowMillisState = now
    }

    fun toggleTimer(id: String) {
        val index = timers.indexOfFirst { it.id == id }
        if (index < 0) return
        val now = System.currentTimeMillis()
        val timer = timers[index]
        timers[index] = when (timer.status) {
            TimerStatus.RUNNING -> timer.pause(now)
            TimerStatus.PAUSED -> timer.resume(now)
            TimerStatus.FINISHED -> timer
        }
        nowMillisState = now
    }

    fun restartTimer(id: String) {
        val index = timers.indexOfFirst { it.id == id }
        if (index < 0) return
        val now = System.currentTimeMillis()
        timers[index] = timers[index].restart(now)
        nowMillisState = now
    }

    fun removeTimer(id: String) {
        timers.removeAll { it.id == id }
    }

    val focusTimer: CookTimer?
        get() = TimerFocus.focus(timers, nowMillis)

    val focusTone: TimerTone
        get() = TimerFocus.tone(focusTimer, nowMillis)

    /** Starts the shared clock once. Safe to call from Application.onCreate. */
    fun ensureTicker() {
        if (tickerJob?.isActive == true) return
        tickerJob = scope.launch {
            while (isActive) {
                if (timers.any { it.status == TimerStatus.RUNNING }) {
                    val now = System.currentTimeMillis()
                    nowMillisState = now
                    for (index in timers.indices) {
                        val timer = timers[index]
                        if (timer.status == TimerStatus.RUNNING) {
                            val finished = timer.markFinished(now)
                            if (finished != timer) {
                                timers[index] = finished
                                onTimerFinished?.invoke()
                            }
                        }
                    }
                }
                delay(100L)
            }
        }
    }
}

package com.dawnclerk.mise.platform

import android.app.Application
import android.media.AudioManager
import android.media.ToneGenerator
import com.dawnclerk.mise.mainApp
import com.dawnclerk.mise.state.MiseState
import com.pico.spatial.ui.foundation.dsl.launch

class SpatialApplication : Application() {

    private var toneGenerator: ToneGenerator? = null

    override fun onCreate() {
        super.onCreate()
        // A short kitchen chime whenever a step or quick timer reaches zero.
        MiseState.onTimerFinished = {
            try {
                val tone = toneGenerator
                    ?: ToneGenerator(AudioManager.STREAM_ALARM, 80).also { toneGenerator = it }
                tone.startTone(ToneGenerator.TONE_PROP_BEEP2, 450)
            } catch (_: Throwable) {
                // A missing or busy audio route must never take the timer down.
            }
        }
        // The library, cook window and volumetric totem all share this clock.
        MiseState.ensureTicker()
        launch(::mainApp)
    }

    override fun onTerminate() {
        toneGenerator?.release()
        toneGenerator = null
        super.onTerminate()
    }
}

package org.itxsvv.kxradar

import io.hammerhead.karooext.models.RideState

internal interface RadarAlertEffects {
    fun wakeScreen()
    fun playThreatBeep(frequency: Int, duration: Int, count: Int)
    fun playAllClearBeep(frequency: Int, duration: Int)
    fun logThreatDetected()
}

internal data class RadarAlertState(
    val radarThreat: Boolean = false,
    val allClearStartedTime: Long = 0L,
)

internal class RadarAlertController(
    private val effects: RadarAlertEffects,
    private val clock: () -> Long = System::currentTimeMillis,
) {
    private var state = RadarAlertState()

    @Synchronized
    fun onRadarUpdate(
        threatLevel: Double,
        rideState: RideState,
        settings: RadarSettings,
    ) {
        if (!settings.enabled) {
            state = state.copy(
                allClearStartedTime = 0L,
                radarThreat = threatLevel != 0.0,
            )
            return
        }
        if (state.radarThreat && threatLevel == 0.0) {
            state = state.copy(allClearStartedTime = clock())
        }
        val shouldHandleAllClear = shouldTriggerAllClear()
        if (!state.radarThreat && threatLevel > 0) {
            handleThreatDetected(threatLevel, settings, rideState)
        }
        handleSoundAllClearIfNeeded(settings, rideState, shouldHandleAllClear)
        if (shouldHandleAllClear) {
            state = state.copy(allClearStartedTime = 0L)
        }
        state = state.copy(radarThreat = threatLevel != 0.0)
    }

    private fun handleThreatDetected(
        threatLevel: Double,
        settings: RadarSettings,
        rideState: RideState,
    ) {
        effects.logThreatDetected()
        state = state.copy(allClearStartedTime = 0L)
        if (settings.wakeUpScreen) {
            effects.wakeScreen()
        }
        val beepCount = if (settings.redThreadAlert && threatLevel > 1.0) 2 else 1
        if (isHandleThreatAllowed(settings, rideState)) {
            effects.playThreatBeep(
                settings.threatBeep.frequency,
                settings.threatBeep.duration,
                beepCount,
            )
        }
    }

    private fun handleSoundAllClearIfNeeded(
        settings: RadarSettings,
        rideState: RideState,
        shouldTriggerAllClear: Boolean,
    ) {
        if (!shouldTriggerAllClear) {
            return
        }
        if (isHandleThreatAllowed(settings, rideState)) {
            effects.playAllClearBeep(
                settings.passedBeep.frequency,
                settings.passedBeep.duration,
            )
        }
    }

    private fun shouldTriggerAllClear(): Boolean {
        return state.allClearStartedTime > 0 &&
            clock() - state.allClearStartedTime > KarooRadarExtension.ALL_CLEAR_DELAY_MS
    }

    private fun isHandleThreatAllowed(
        settings: RadarSettings,
        rideState: RideState,
    ): Boolean = ((settings.inRideOnly && rideState is RideState.Recording) || !settings.inRideOnly)
}

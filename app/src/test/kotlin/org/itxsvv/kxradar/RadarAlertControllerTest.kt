package org.itxsvv.kxradar

import io.hammerhead.karooext.models.RideState
import org.junit.Assert.assertEquals
import org.junit.Test

class RadarAlertControllerTest {
    private var now = 10_000L
    private val effects = FakeRadarAlertEffects()
    private val controller = RadarAlertController(effects, clock = { now })

    @Test
    fun `new red threat wakes screen and plays two beeps when enabled`() {
        controller.onRadarUpdate(
            threatLevel = 2.0,
            rideState = RideState.Idle,
            settings = RadarSettings(redThreadAlert = true),
        )
        assertEquals(1, effects.wakeCount)
        assertEquals(1, effects.threatLogCount)
        assertEquals(listOf(Triple(200, 100, 2)), effects.threatBeeps)
    }

    @Test
    fun `all clear sound waits longer than configured delay and plays once`() {
        controller.onRadarUpdate(1.0, RideState.Idle, RadarSettings())
        now += 1_000L
        controller.onRadarUpdate(0.0, RideState.Idle, RadarSettings())
        now += KarooRadarExtension.ALL_CLEAR_DELAY_MS
        controller.onRadarUpdate(0.0, RideState.Idle, RadarSettings())
        assertEquals(emptyList<Pair<Int, Int>>(), effects.allClearBeeps)
        now += 1L
        controller.onRadarUpdate(0.0, RideState.Idle, RadarSettings())
        controller.onRadarUpdate(0.0, RideState.Idle, RadarSettings())
        assertEquals(listOf(0 to 100), effects.allClearBeeps)
    }

    @Test
    fun `ride only suppresses sounds while paused but still wakes screen`() {
        val settings = RadarSettings(inRideOnly = true)
        controller.onRadarUpdate(1.0, RideState.Paused(auto = false), settings)
        now += 1_000L
        controller.onRadarUpdate(0.0, RideState.Paused(auto = false), settings)
        now += KarooRadarExtension.ALL_CLEAR_DELAY_MS + 1L
        controller.onRadarUpdate(0.0, RideState.Paused(auto = false), settings)
        assertEquals(1, effects.wakeCount)
        assertEquals(1, effects.threatLogCount)
        assertEquals(emptyList<Triple<Int, Int, Int>>(), effects.threatBeeps)
        assertEquals(emptyList<Pair<Int, Int>>(), effects.allClearBeeps)
    }

    @Test
    fun `disabled alerts do not produce effects`() {
        controller.onRadarUpdate(1.0, RideState.Idle, RadarSettings(enabled = false))
        assertEquals(0, effects.wakeCount)
        assertEquals(0, effects.threatLogCount)
        assertEquals(emptyList<Triple<Int, Int, Int>>(), effects.threatBeeps)
    }

    private class FakeRadarAlertEffects : RadarAlertEffects {
        var wakeCount = 0
        var threatLogCount = 0
        val threatBeeps = mutableListOf<Triple<Int, Int, Int>>()
        val allClearBeeps = mutableListOf<Pair<Int, Int>>()

        override fun wakeScreen() {
            wakeCount++
        }

        override fun playThreatBeep(frequency: Int, duration: Int, count: Int) {
            threatBeeps += Triple(frequency, duration, count)
        }

        override fun playAllClearBeep(frequency: Int, duration: Int) {
            allClearBeeps += frequency to duration
        }

        override fun logThreatDetected() {
            threatLogCount++
        }
    }
}

package com.ndadiscipline.tracker.domain.util

import android.os.SystemClock
import com.ndadiscipline.tracker.data.preferences.UserPreferencesRepository
import com.ndadiscipline.tracker.domain.model.ClockIntegrityStatus
import java.time.LocalDate
import kotlin.math.abs

/**
 * Prevents artificial streak manipulation through manual device date/time changes.
 *
 * Uses two independent checks stored in DataStore:
 * 1. Highest observed calendar day check: if LocalDate.now() moves backwards before
 *    a previously observed calendar date, clock rollback is detected.
 * 2. Monotonic uptime drift check: within the same device boot session (when
 *    elapsedRealtime() has advanced cleanly), compares wall-clock elapsed milliseconds
 *    against SystemClock.elapsedRealtime() delta. Large unexpected jumps (> 3 hours
 *    beyond timezone tolerance or backwards wall-clock movement) flag tampering.
 */
class ClockIntegrityGuard(
    private val preferencesRepository: UserPreferencesRepository
) {
    companion object {
        // Allows minor NTP drift and legitimate travel timezone adjustments up to 14 hours forward
        private const val MAX_ALLOWED_BACKWARD_DRIFT_MS = 15L * 60L * 1000L // 15 minutes
        private const val MAX_ALLOWED_FORWARD_JUMP_MS = 14L * 60L * 60L * 1000L // 14 hours
    }

    suspend fun verifyAndRecordClock(): ClockIntegrityStatus {
        val nowWall = System.currentTimeMillis()
        val nowElapsed = SystemClock.elapsedRealtime()
        val todayEpoch = LocalDate.now().toEpochDay()

        val anchor = preferencesRepository.getClockAnchorState()
        if (anchor == null) {
            preferencesRepository.saveClockAnchor(
                wallClockMillis = nowWall,
                elapsedRealtimeMillis = nowElapsed,
                epochDay = todayEpoch,
                initializeStartIfAbsent = true
            )
            return ClockIntegrityStatus(isTampered = false)
        }

        // Check 1: Calendar date rolled backwards behind previously verified day
        if (todayEpoch < anchor.highestObservedEpochDay) {
            return ClockIntegrityStatus(
                isTampered = true,
                message = "Device date was set backwards before a previously recorded day. Restore Automatic Date & Time to submit inspections."
            )
        }

        // Check 2: Same boot session monotonic uptime check
        val sameBootSession = nowElapsed >= anchor.lastElapsedRealtimeMillis
        if (sameBootSession) {
            val elapsedDelta = nowElapsed - anchor.lastElapsedRealtimeMillis
            val wallDelta = nowWall - anchor.lastWallClockMillis
            val drift = wallDelta - elapsedDelta

            if (drift < -MAX_ALLOWED_BACKWARD_DRIFT_MS) {
                return ClockIntegrityStatus(
                    isTampered = true,
                    message = "Device clock moved backwards manually. Restore Automatic Date & Time to preserve streak integrity."
                )
            }

            if (drift > MAX_ALLOWED_FORWARD_JUMP_MS && todayEpoch > anchor.highestObservedEpochDay) {
                return ClockIntegrityStatus(
                    isTampered = true,
                    message = "Device date jumped ahead abnormally (${abs(drift / 3_600_000L)}h drift). Automatic Date & Time is required to prevent artificial streaks."
                )
            }
        }

        // Clock verified: advance anchor safely
        preferencesRepository.saveClockAnchor(
            wallClockMillis = nowWall,
            elapsedRealtimeMillis = nowElapsed,
            epochDay = todayEpoch,
            initializeStartIfAbsent = false
        )
        return ClockIntegrityStatus(isTampered = false)
    }

    suspend fun resetAnchorToCurrentClock() {
        preferencesRepository.resetAllTrackingAnchors(
            wallClockMillis = System.currentTimeMillis(),
            elapsedRealtimeMillis = SystemClock.elapsedRealtime(),
            todayEpochDay = LocalDate.now().toEpochDay()
        )
    }
}

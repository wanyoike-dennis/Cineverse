package com.inventsolutions.cineverse.feature.player.presentation

import org.junit.Assert.assertEquals
import org.junit.Test

class PlaybackTimeFormatterTest {

    @Test
    fun formatsMinutesAndSeconds() {
        assertEquals("3:07", formatPlaybackTime(187_000L))
    }

    @Test
    fun formatsHoursWhenDurationExceedsOneHour() {
        assertEquals("1:02:03", formatPlaybackTime(3_723_000L))
    }

    @Test
    fun clampsNegativeTimeToZero() {
        assertEquals("0:00", formatPlaybackTime(-500L))
    }
}

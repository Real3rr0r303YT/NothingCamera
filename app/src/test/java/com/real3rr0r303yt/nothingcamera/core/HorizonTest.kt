/*
 * NothingCamera – private, offline camera for Android
 * Copyright (C) 2026 Real3rr0r303YT
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program. If not, see <https://www.gnu.org/licenses/>.
 */

package com.real3rr0r303yt.nothingcamera.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HorizonTest {

    private val g = 9.81f

    @Test fun uprightPortraitIsLevel() {
        val t = Horizon.tiltDegrees(0f, g)
        assertEquals(0f, t, 0.01f)
        assertTrue(Horizon.isLevel(t))
    }

    @Test fun landscapeBothWaysIsLevel() {
        assertEquals(0f, Horizon.tiltDegrees(g, 0f), 0.01f)
        assertEquals(0f, Horizon.tiltDegrees(-g, 0f), 0.01f)
        assertEquals(0f, Horizon.tiltDegrees(0f, -g), 0.01f)
    }

    @Test fun smallRollIsMeasured() {
        val rad = Math.toRadians(5.0)
        val t = Horizon.tiltDegrees((g * Math.sin(rad)).toFloat(), (g * Math.cos(rad)).toFloat())
        assertEquals(5f, t, 0.01f)
        assertFalse(Horizon.isLevel(t))
    }

    @Test fun tiltStaysWithin45Degrees() {
        for (deg in -180..180) {
            val rad = Math.toRadians(deg.toDouble())
            val t = Horizon.tiltDegrees((g * Math.sin(rad)).toFloat(), (g * Math.cos(rad)).toFloat())
            assertTrue("deg=$deg t=$t", t >= -45f && t <= 45f)
        }
    }

    @Test fun flatPhoneIsDetected() {
        assertTrue(Horizon.isFlat(0.2f, 0.3f, g))
        assertFalse(Horizon.isFlat(0f, g, 0.5f))
    }
}

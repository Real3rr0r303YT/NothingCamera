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

import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.sqrt

/** Pure math for the level indicator; fed with gravity in device coordinates (m/s²). */
object Horizon {

    /** Within this many degrees the phone counts as straight. */
    const val LEVEL_TOLERANCE_DEG = 1f

    /**
     * How far the phone is rolled away from the nearest straight position
     * (portrait or either landscape), in degrees, -45..45. Positive = turned counter-clockwise.
     */
    fun tiltDegrees(x: Float, y: Float): Float {
        val roll = Math.toDegrees(atan2(x.toDouble(), y.toDouble())).toFloat()
        val t = ((roll + 45f) % 90f + 90f) % 90f - 45f
        return if (t == -45f) 45f else t
    }

    fun isLevel(tiltDeg: Float): Boolean = abs(tiltDeg) < LEVEL_TOLERANCE_DEG

    /** Lying flat (shooting straight up or down): roll is meaningless, so the line is hidden. */
    fun isFlat(x: Float, y: Float, z: Float): Boolean = sqrt(x * x + y * y) < abs(z) * 0.5f
}

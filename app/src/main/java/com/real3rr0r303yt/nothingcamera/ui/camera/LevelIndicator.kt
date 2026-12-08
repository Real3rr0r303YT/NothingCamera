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

package com.real3rr0r303yt.nothingcamera.ui.camera

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.real3rr0r303yt.nothingcamera.core.Horizon
import com.real3rr0r303yt.nothingcamera.ui.theme.NothingRed
import com.real3rr0r303yt.nothingcamera.ui.theme.NothingWhite

/**
 * Horizon line in the middle of the viewfinder. It follows the real horizon and
 * turns solid white with a red centre dot when the phone is straight.
 * Uses the gravity sensor (accelerometer as fallback); nothing is recorded.
 */
@Composable
fun LevelIndicator(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    var tilt by remember { mutableStateOf<Float?>(null) }

    DisposableEffect(context) {
        val sm = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val sensor = sm.getDefaultSensor(Sensor.TYPE_GRAVITY) ?: sm.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        var smoothed: Float? = null
        val listener = object : SensorEventListener {
            override fun onSensorChanged(e: SensorEvent) {
                val (x, y, z) = Triple(e.values[0], e.values[1], e.values[2])
                if (Horizon.isFlat(x, y, z)) {
                    smoothed = null
                    tilt = null
                    return
                }
                val raw = Horizon.tiltDegrees(x, y)
                val prev = smoothed
                // Low-pass filter against hand shake; jump when crossing the ±45° wrap.
                val next = if (prev == null || kotlin.math.abs(raw - prev) > 30f) raw else prev + (raw - prev) * 0.2f
                smoothed = next
                tilt = next
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }
        if (sensor != null) sm.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_UI)
        onDispose { sm.unregisterListener(listener) }
    }

    val t = tilt ?: return
    val level = Horizon.isLevel(t)
    Canvas(modifier) {
        val c = center
        val half = 72.dp.toPx()
        val gap = 10.dp.toPx()
        val stroke = 1.5.dp.toPx()
        // Fixed reference ticks at the screen's horizontal axis.
        val ref = Color(0x66FFFFFF)
        drawLine(ref, Offset(c.x - half - 16.dp.toPx(), c.y), Offset(c.x - half - 4.dp.toPx(), c.y), stroke)
        drawLine(ref, Offset(c.x + half + 4.dp.toPx(), c.y), Offset(c.x + half + 16.dp.toPx(), c.y), stroke)
        rotate(degrees = if (level) 0f else t, pivot = c) {
            val line = if (level) NothingWhite else Color(0xAAFFFFFF)
            drawLine(line, Offset(c.x - half, c.y), Offset(c.x - gap, c.y), stroke)
            drawLine(line, Offset(c.x + gap, c.y), Offset(c.x + half, c.y), stroke)
        }
        if (level) drawCircle(NothingRed, radius = 3.dp.toPx(), center = c)
    }
}

package com.example.marblemaze

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.util.Log
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.LifecycleResumeEffect
import kotlin.math.abs

@Composable
fun GravitySensorInput(onTiltChange: (Tilt) -> Unit) {
    val context = LocalContext.current

    val sensorManager = remember(context) {
        context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    }

    val sensor = remember(sensorManager) {
        sensorManager.getDefaultSensor(Sensor.TYPE_GRAVITY)
            ?: sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
    }
    val latestCallback = rememberUpdatedState(onTiltChange)

    if (sensor != null) {
        LifecycleResumeEffect(sensorManager, sensor) {
            val listener = object : SensorEventListener {
                override fun onSensorChanged(event: SensorEvent) {
                    val x = event.values[0]
                    val y = event.values[1]

                    // Map phone coordinates to our portrait Canvas coordinates.
                    val tiltX = -x / SensorManager.GRAVITY_EARTH
                    val tiltY =  y / SensorManager.GRAVITY_EARTH

                    // Ignore tiny variations near level; cap extreme inputs.
                    fun deadZone(value: Float): Float =
                        if (abs(value) < 0.03f) 0f
                        else value.coerceIn(-1f, 1f)

                    latestCallback.value(
                        Tilt(
                            x = deadZone(tiltX),
                            y = deadZone(tiltY)
                        )
                    )
                }

                override fun onAccuracyChanged(
                    sensor: Sensor?,
                    accuracy: Int
                ) {
                    // We won't use accuracy callbacks today.
                }
            }

            sensorManager.registerListener(
                listener,
                sensor,
                SensorManager.SENSOR_DELAY_GAME
            )

            onPauseOrDispose {
                sensorManager.unregisterListener(listener)
            }
        }
    }
}
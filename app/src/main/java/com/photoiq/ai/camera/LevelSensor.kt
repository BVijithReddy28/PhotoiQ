package com.photoiq.ai.camera

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlin.math.atan2
import kotlin.math.roundToInt

/**
 * Emits real device roll tilt angle in degrees (-90..90) using Android SensorManager.
 * 0 deg indicates a level horizon.
 */
class LevelSensor(private val context: Context) {

    fun observeRollDegrees(): Flow<Float> = callbackFlow {
        val manager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        val sensor = manager?.getDefaultSensor(Sensor.TYPE_GRAVITY)
            ?: manager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

        if (manager == null || sensor == null) {
            trySend(0f)
            awaitClose {}
            return@callbackFlow
        }

        val listener = object : SensorEventListener {
            private var smoothed = 0f
            override fun onSensorChanged(event: SensorEvent) {
                val ax = event.values[0]
                val ay = event.values[1]
                val rawDeg = Math.toDegrees(atan2(ax.toDouble(), ay.toDouble())).toFloat()
                smoothed = smoothed * 0.8f + rawDeg * 0.2f
                trySend((smoothed * 10f).roundToInt() / 10f)
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }

        manager.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_UI)
        awaitClose {
            manager.unregisterListener(listener)
        }
    }
}

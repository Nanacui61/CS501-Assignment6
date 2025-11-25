package com.example.assignment6


import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun CompassLevelApp() {
    // mock data
//    val heading = 0f
//    val pitch = 0f
//    val roll = 0f
    var heading by remember { mutableStateOf(0f) }  // 度
    var pitch by remember { mutableStateOf(0f) }    // 度
    var roll by remember { mutableStateOf(0f) }     // 度

    val context = LocalContext.current
    val sensorManager: SensorManager = remember {
        context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    }


    val accelSensor = remember {
        sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
    }
    val magnetSensor = remember {
        sensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)
    }
    val gyroSensor = remember {
        sensorManager.getDefaultSensor(Sensor.TYPE_GYROSCOPE)
    }

    // 缓存加速度计和磁力计的数据，用来计算方向矩阵
    val accelValues = remember { FloatArray(3) }
    val magnetValues = remember { FloatArray(3) }
    var hasAccel by remember { mutableStateOf(false) }
    var hasMagnet by remember { mutableStateOf(false) }

    // Gyroscope 用来积分 tilt（数字水平仪）
    var lastGyroTimestamp by remember { mutableStateOf<Long?>(null) }
    DisposableEffect(sensorManager) {
        // Create a listener that reacts to sensor value changes
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent?) {
                event ?: return

                when (event.sensor.type) {
                    // --- Accelerometer updates (device acceleration in 3 axes)
                    Sensor.TYPE_ACCELEROMETER -> {
                        System.arraycopy(event.values, 0, accelValues, 0, 3)
                        hasAccel = true
                    }

                    // --- Magnetometer updates (magnetic field data)
                    Sensor.TYPE_MAGNETIC_FIELD -> {
                        System.arraycopy(event.values, 0, magnetValues, 0, 3)
                        hasMagnet = true
                    }

                    // --- Gyroscope updates (angular velocity, used for pitch/roll)
                    Sensor.TYPE_GYROSCOPE -> {
                        val now = event.timestamp
                        val last = lastGyroTimestamp
                        if (last != null) {
                            val dt = (now - last) * 1e-9f // convert ns → seconds
                            val wx = event.values[0] // rotation around x-axis (rad/s)
                            val wy = event.values[1] // rotation around y-axis (rad/s)

                            // Integrate angular velocity to get tilt angles (in degrees)
                            pitch += wx * dt * 180f / Math.PI.toFloat()
                            roll  += wy * dt * 180f / Math.PI.toFloat()
                        }
                        lastGyroTimestamp = now
                    }
                }

                // --- When both accelerometer and magnetometer data are ready,
                //     we can compute the compass heading (azimuth)
                if (hasAccel && hasMagnet) {
                    val R = FloatArray(9)
                    val I = FloatArray(9)
                    val success = SensorManager.getRotationMatrix(R, I, accelValues, magnetValues)
                    if (success) {
                        val orientation = FloatArray(3)
                        SensorManager.getOrientation(R, orientation)

                        val azimuthRad = orientation[0] // device rotation around Z axis
                        val azimuthDeg = Math.toDegrees(azimuthRad.toDouble()).toFloat()

                        // Normalize to 0–360° and update heading
                        heading = (azimuthDeg + 360f) % 360f
                    }
                }
            }

            // Not used, but must be implemented
            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
        }

        // --- Register listeners for all available sensors
        accelSensor?.let {
            sensorManager.registerListener(listener, it, SensorManager.SENSOR_DELAY_GAME)
        }
        magnetSensor?.let {
            sensorManager.registerListener(listener, it, SensorManager.SENSOR_DELAY_GAME)
        }
        gyroSensor?.let {
            sensorManager.registerListener(listener, it, SensorManager.SENSOR_DELAY_GAME)
        }

        // --- Unregister when this composable leaves the screen
        onDispose {
            sensorManager.unregisterListener(listener)
        }
    }


    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.SpaceEvenly,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Compass & Digital Level",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )


            Box(
                modifier = Modifier.size(220.dp),
                contentAlignment = Alignment.Center
            ) {
                CompassView(heading = heading)
            }


            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Pitch: ${pitch.toInt()}°")
                Text("Roll: ${roll.toInt()}°")
            }
        }
    }
}

@Composable
fun CompassView(heading: Float) {
    val circleColor = MaterialTheme.colorScheme.primary
    val needleColor = MaterialTheme.colorScheme.onPrimary
    Canvas(modifier = Modifier.fillMaxSize()) {
        val radius = size.minDimension / 2f * 0.8f
        val center = center

//        draw outside
        drawCircle(
            radius = radius,
            color = circleColor
        )

        // draw needle
        val needleLength = radius * 0.9f
        val angleRad = Math.toRadians(heading.toDouble()).toFloat()  // 后面会用 heading
        val endX = center.x + needleLength * kotlin.math.sin(angleRad)
        val endY = center.y - needleLength * kotlin.math.cos(angleRad)

        drawLine(
            color = needleColor,
            start = center,
            end = Offset(endX, endY),
            strokeWidth = 10f
        )
    }
}

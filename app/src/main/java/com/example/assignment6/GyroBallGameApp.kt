package com.example.assignment6
import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun GyroBallGameApp() {
    val context = LocalContext.current

    // Get SensorManager from the system
    val sensorManager: SensorManager = remember {
        context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    }

    // Get the gyroscope sensor (may be null on emulator / some devices)
    val gyroSensor: Sensor? = remember {
        sensorManager.getDefaultSensor(Sensor.TYPE_GYROSCOPE)
    }

    // Ball position (relative to the center of the canvas)
    var ballX by remember { mutableStateOf(0f) }
    var ballY by remember { mutableStateOf(0f) }

    // Ball velocity
    var velX by remember { mutableStateOf(0f) }
    var velY by remember { mutableStateOf(0f) }

    // Timestamp of the last gyroscope update
    var lastTimestamp by remember { mutableStateOf<Long?>(null) }

    // --- Register gyroscope listener safely ---
    DisposableEffect(sensorManager, gyroSensor) {
        // If there is no gyroscope, do nothing (no crash)
        if (gyroSensor == null) {
            onDispose { }
        } else {
            val listener = object : SensorEventListener {
                override fun onSensorChanged(event: SensorEvent?) {
                    event ?: return
                    if (event.sensor.type != Sensor.TYPE_GYROSCOPE) return

                    val now = event.timestamp
                    val last = lastTimestamp

                    if (last != null) {
                        // Time delta in seconds
                        val dt = (now - last) * 1e-9f

                        // Angular velocity around X and Y axes (rad/s)
                        val wx = event.values[0]   // tilt forward / backward
                        val wy = event.values[1]   // tilt left / right

                        // Simple game-style mapping:
                        // - tilt left/right  → move ball horizontally
                        // - tilt forward/back → move ball vertically
                        val accelFactor = 400f  // tuning factor to control speed

                        velX += (-wy) * accelFactor * dt
                        velY += (wx) * accelFactor * dt

                        // Apply friction so the ball slows down gradually
                        val friction = 0.92f
                        velX *= friction
                        velY *= friction

                        // Update position
                        ballX += velX * dt
                        ballY += velY * dt

                        // Keep the ball inside a box (simple walls at edges)
                        val maxOffset = 250f   // how far the ball can go from center
                        ballX = ballX.coerceIn(-maxOffset, maxOffset)
                        ballY = ballY.coerceIn(-maxOffset, maxOffset)
                    }

                    lastTimestamp = now
                }

                override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
                    // Not used in this simple game
                }
            }

            // Register listener only if sensor is available
            sensorManager.registerListener(
                listener,
                gyroSensor,
                SensorManager.SENSOR_DELAY_GAME
            )

            // Unregister when composable leaves the screen
            onDispose {
                sensorManager.unregisterListener(listener)
            }
        }
    }

    // ---------- UI ----------
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceEvenly,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Gyroscope Ball Game",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )

            Box(
                modifier = Modifier
                    .size(320.dp),
                contentAlignment = Alignment.Center
            ) {
                GameField(ballX = ballX, ballY = ballY)
            }

            if (gyroSensor == null) {
                Text(
                    text = "No gyroscope sensor on this device.",
                    fontSize = 14.sp
                )
            } else {
                Text(
                    text = "Tilt your phone to move the ball.",
                    fontSize = 14.sp
                )
            }
        }
    }
}

@Composable
fun GameField(ballX: Float, ballY: Float) {
    // Colors are taken here (Composable scope), not inside Canvas
    val fieldColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)
    val ballColor = MaterialTheme.colorScheme.primary
    val wallColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)

    Canvas(
        modifier = Modifier.fillMaxSize()
    ) {
        val w = size.width
        val h = size.height

        // Background rectangle (play area)
        drawRect(
            color = fieldColor,
            size = size
        )

        // Simple obstacles: horizontal and vertical walls
        drawRect(
            color = wallColor,
            topLeft = Offset(w * 0.1f, h * 0.45f),
            size = androidx.compose.ui.geometry.Size(w * 0.6f, 30f)
        )
        drawRect(
            color = wallColor,
            topLeft = Offset(w * 0.7f - 15f, h * 0.45f),
            size = androidx.compose.ui.geometry.Size(30f, h * 0.3f)
        )

        // Ball radius
        val radius = 30f

        // Convert logical position (centered at 0,0) → canvas coordinates
        val cx = w / 2f + ballX
        val cy = h / 2f + ballY

        // Draw the ball
        drawCircle(
            color = ballColor,
            radius = radius,
            center = Offset(cx, cy)
        )
    }
}

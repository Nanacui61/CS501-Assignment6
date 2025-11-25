package com.example.assignment6



import android.annotation.SuppressLint
import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight
import kotlin.math.pow


// Convert pressure (hPa) to altitude (m)
fun calculateAltitude(pressure: Float): Float {
    val p0 = 1013.25f
    val ratio = pressure / p0
    return (44330f * (1f - ratio.toDouble().pow(1.0 / 5.255))).toFloat()
}

@SuppressLint("ServiceCast")
@Composable
fun AltimeterApp() {
    val context = LocalContext.current
    val sensorManager = remember {
        context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    }

    var pressure by remember { mutableStateOf(1013.25f) }
    var altitude by remember { mutableStateOf(calculateAltitude(pressure)) }
    var useSimulation by remember { mutableStateOf(true) }
    val bgColor = when {
        altitude < 500f -> MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)
        altitude < 1500f -> MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)
        else -> MaterialTheme.colorScheme.primary.copy(alpha = 0.9f)
    }
    // Sensor registration
    DisposableEffect(sensorManager, useSimulation) {
        val pressureSensor = sensorManager.getDefaultSensor(Sensor.TYPE_PRESSURE)

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent?) {
                if (event?.sensor?.type == Sensor.TYPE_PRESSURE && !useSimulation) {
                    val p = event.values[0]
                    pressure = p
                    altitude = calculateAltitude(p)
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
        }

        if (pressureSensor != null) {
            sensorManager.registerListener(listener, pressureSensor, SensorManager.SENSOR_DELAY_NORMAL)
        }

        onDispose {

            sensorManager.unregisterListener(listener)
        }
    }


    Surface(
        modifier = Modifier.fillMaxSize(),
        color = bgColor
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "Altimeter App",
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(20.dp))

                Text(text = "current pressure：${"%.2f".format(pressure)} hPa", fontSize = 22.sp)
                Text(text = "current altitude：${"%.1f".format(altitude)} m", fontSize = 22.sp)

                Spacer(Modifier.height(24.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = "use simulated pressure ")
                    Spacer(Modifier.width(8.dp))
                    Switch(
                        checked = useSimulation,
                        onCheckedChange = { useSimulation = it }
                    )
                }
                if (useSimulation) {
                    Spacer(Modifier.height(16.dp))
                    Text("SLIDE TO ADJUST THE PRESSURE（800 ~ 1050 hPa）")
                    Slider(
                        value = pressure,
                        onValueChange = { newP ->
                            pressure = newP
                            altitude = calculateAltitude(newP)
                        },
                        valueRange = 800f..1050f,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
            }
        }
    }
}


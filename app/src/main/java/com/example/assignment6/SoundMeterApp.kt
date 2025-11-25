package com.example.assignment6



import android.Manifest
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import android.content.pm.PackageManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlin.math.log10
import kotlin.math.sqrt

@Composable
fun SoundMeterApp() {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    // sound level in decibels
    var decibel by remember { mutableStateOf(0f) }

    // whether the recording is running
    var isMeasuring by remember { mutableStateOf(false) }

    // for runtime permission
    LaunchedEffect(Unit) {
        val permission = Manifest.permission.RECORD_AUDIO
        if (ContextCompat.checkSelfPermission(context, permission)
            != PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(
                (context as android.app.Activity),
                arrayOf(permission),
                0
            )
        }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Text("Sound Meter App", fontSize = 24.sp, color = MaterialTheme.colorScheme.primary)

            Spacer(Modifier.height(24.dp))

            // display current decibel
            Text(text = "Current: ${decibel.toInt()} dB", fontSize = 20.sp)

            Spacer(Modifier.height(16.dp))

            // visual bar
            Box(
                modifier = Modifier
                    .height(40.dp)
                    .width(250.dp)
                    .background(
                        if (decibel > 70) Color.Red else if (decibel > 50) Color.Yellow else Color.Green
                    )
            )

            Spacer(Modifier.height(24.dp))

            // start/stop button
            Button(onClick = {
                if (!isMeasuring) {
                    isMeasuring = true
                    coroutineScope.launch(Dispatchers.IO) {
                        startSoundMeasurement { dB ->
                            decibel = dB
                        }
                    }
                } else {
                    isMeasuring = false
                }
            }) {
                Text(if (isMeasuring) "Stop" else "Start")
            }

            Spacer(Modifier.height(8.dp))

            if (decibel > 85) {
                Text(
                    "⚠️ Noise too high!",
                    color = Color.Red,
                    fontSize = 18.sp
                )
            }
        }
    }
}

/**
 * Continuously records small audio chunks and calculates their average decibel level.
 */
fun startSoundMeasurement(onUpdate: (Float) -> Unit) {
    val sampleRate = 8000
    val bufferSize = AudioRecord.getMinBufferSize(
        sampleRate,
        AudioFormat.CHANNEL_IN_MONO,
        AudioFormat.ENCODING_PCM_16BIT
    )

    val recorder = AudioRecord(
        MediaRecorder.AudioSource.MIC,
        sampleRate,
        AudioFormat.CHANNEL_IN_MONO,
        AudioFormat.ENCODING_PCM_16BIT,
        bufferSize
    )

    val buffer = ShortArray(bufferSize)
    recorder.startRecording()

    while (true) {
        val read = recorder.read(buffer, 0, buffer.size)
        if (read > 0) {
            // compute RMS amplitude
            var sum = 0.0
            for (i in 0 until read) {
                sum += buffer[i] * buffer[i]
            }
            val rms = sqrt(sum / read)
            val db = (20 * log10(rms / 32768)).toFloat() + 90f  // scaled value
            onUpdate(db.coerceAtLeast(0f))
        }
        Thread.sleep(200)
    }
}

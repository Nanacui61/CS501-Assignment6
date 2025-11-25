package com.example.assignment6



import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng


import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.Polyline
import com.google.maps.android.compose.Polygon
import com.google.maps.android.compose.rememberCameraPositionState





@Composable
fun TrailMapApp() {
    // --- Fake location: some park/trail area (you can choose any coordinates) ---
    val parkCenter = LatLng(37.4219999, -122.0840575) // Googleplex area, just as example

    // Example hiking trail: a few LatLng points forming a path
    val trailPoints = remember {
        listOf(
            LatLng(37.4225, -122.085),
            LatLng(37.4222, -122.084),
            LatLng(37.4220, -122.083),
            LatLng(37.4215, -122.0825),
            LatLng(37.4210, -122.082)
        )
    }

    // Example polygon for a "park" area
    val parkPolygonPoints = remember {
        listOf(
            LatLng(37.4225, -122.086),
            LatLng(37.4232, -122.0845),
            LatLng(37.4227, -122.083),
            LatLng(37.4218, -122.0828),
            LatLng(37.4210, -122.0840)
        )
    }

    // --- State for polyline + polygon customization ---
    var polylineColor by remember { mutableStateOf(Color(0xFF1E88E5)) } // blue
    var polygonColor by remember { mutableStateOf(Color(0xFF43A047)) }  // green
    var polylineWidth by remember { mutableStateOf(8f) }   // stroke width in px
    var polygonStrokeWidth by remember { mutableStateOf(4f) }

    // Info text when user taps on overlays
    var infoText by remember { mutableStateOf("Tap the trail or park area for info.") }

    // Camera position on the center of the park
    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(parkCenter, 16f)
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            Text(
                text = "Hiking Trail & Park Map",
                fontSize = 22.sp,
                modifier = Modifier
                    .padding(16.dp),
                color = MaterialTheme.colorScheme.primary
            )

            // ---- Map area ----
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                GoogleMap(
                    modifier = Modifier.fillMaxSize(),
                    cameraPositionState = cameraPositionState
                ) {
                    // Polyline representing hiking trail
                    Polyline(
                        points = trailPoints,
                        color = polylineColor,
                        width = polylineWidth,
                        clickable = true,
                        onClick = {
                            infoText = "Trail: simple hiking route with ${trailPoints.size} points."
                        }
                    )

                    // Polygon representing park area
                    Polygon(
                        points = parkPolygonPoints,
                        fillColor = polygonColor.copy(alpha = 0.4f),
                        strokeColor = polygonColor,
                        strokeWidth = polygonStrokeWidth,
                        clickable = true,
                        onClick = {
                            infoText = "Park area: green zone polygon."
                        }
                    )
                }
            }

            // ---- Controls for customization ----
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(text = "Customize polyline & polygon", fontSize = 16.sp)

                Spacer(Modifier.height(8.dp))

                // Polyline width slider
                Text("Trail line width: ${polylineWidth.toInt()} px")
                Slider(
                    value = polylineWidth,
                    onValueChange = { polylineWidth = it },
                    valueRange = 4f..20f,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )

                Spacer(Modifier.height(8.dp))

                // Polygon stroke width slider
                Text("Park stroke width: ${polygonStrokeWidth.toInt()} px")
                Slider(
                    value = polygonStrokeWidth,
                    onValueChange = { polygonStrokeWidth = it },
                    valueRange = 2f..16f,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )

                Spacer(Modifier.height(8.dp))

                // Simple color selection buttons
                Row(
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    // Trail color buttons
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Trail color")
                        Row {
                            ColorButton(Color(0xFF1E88E5)) { polylineColor = it } // blue
                            ColorButton(Color(0xFFE53935)) { polylineColor = it } // red
                            ColorButton(Color(0xFFFDD835)) { polylineColor = it } // yellow
                        }
                    }

                    // Park color buttons
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Park color")
                        Row {
                            ColorButton(Color(0xFF43A047)) { polygonColor = it } // green
                            ColorButton(Color(0xFF8E24AA)) { polygonColor = it } // purple
                            ColorButton(Color(0xFFFB8C00)) { polygonColor = it } // orange
                        }
                    }
                }

                Spacer(Modifier.height(8.dp))

                // Info text from click listeners
                Text(
                    text = infoText,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }
        }
    }
}

@Composable
fun Polygon(
    points: List<LatLng>,
    fillColor: Color,
    strokeColor: Color,
    strokeWidth: Float,
    clickable: Boolean,
    onClick: () -> Unit
) {
    TODO("Not yet implemented")
}

/**
 * Small circular color button used to change polyline/polygon color.
 */
@Composable
fun ColorButton(color: Color, onClick: (Color) -> Unit) {
    Button(
        onClick = { onClick(color) },
        colors = ButtonDefaults.buttonColors(containerColor = color),
        modifier = Modifier
            .size(32.dp)
            .padding(horizontal = 4.dp),
        contentPadding = PaddingValues(0.dp)
    ) { }
}

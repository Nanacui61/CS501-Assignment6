package com.example.assignment6



import android.Manifest
import android.annotation.SuppressLint
import android.content.pm.PackageManager
import android.location.Address
import android.location.Geocoder
import android.location.Location
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.Marker

import java.util.*
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.rememberCameraPositionState






@Composable
fun LocationApp() {
    val context = LocalContext.current
    val fusedLocationClient: FusedLocationProviderClient =
        remember { LocationServices.getFusedLocationProviderClient(context) }

    var userLocation by remember { mutableStateOf<LatLng?>(null) }
    var addressText by remember { mutableStateOf("") }
    var permissionGranted by remember { mutableStateOf(false) }
    val cameraPositionState = rememberCameraPositionState()

    // ---- Step 1: Request location permission ----
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { granted -> permissionGranted = granted }
    )

    LaunchedEffect(Unit) {
        if (ContextCompat.checkSelfPermission(
                context, Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            permissionGranted = true
        } else {
            launcher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
        }
    }

    // ---- Step 2: Get user current location ----
    LaunchedEffect(permissionGranted) {
        if (permissionGranted) {
            try {
                @SuppressLint("MissingPermission")
                val task = fusedLocationClient.lastLocation
                task.addOnSuccessListener { location: Location? ->
                    location?.let {
                        val latLng = LatLng(it.latitude, it.longitude)
                        userLocation = latLng
                        cameraPositionState.move(CameraUpdateFactory.newLatLngZoom(latLng, 15f))
                        addressText = getAddressFromLatLng(context, latLng)
                    }
                }
            } catch (_: SecurityException) { }
        }
    }

    // ---- Step 3: UI layout ----
    Surface(modifier = Modifier.fillMaxSize()) {
        Box(modifier = Modifier.fillMaxSize()) {
            // ---- Step 4: Show Google Map ----
            if (permissionGranted) {
                GoogleMap(
                    modifier = Modifier.fillMaxSize(),
                    cameraPositionState = cameraPositionState,
                    onMapClick = { latLng ->
                        // Add marker when user taps
                        userLocation = latLng
                        addressText = getAddressFromLatLng(context, latLng)
                    }
                ) {
                    userLocation?.let {
                        Marker(
                            state = MarkerState(position = it),
                            title = "Selected Location",
                            snippet = addressText
                        )
                    }
                }
            } else {
                Text("Location permission not granted", modifier = Modifier.align(Alignment.Center))
            }

            // ---- Step 5: Show address info ----
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(16.dp)
            ) {
                Text(
                    text = "Address:",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
                Text(
                    text = if (addressText.isNotEmpty()) addressText else "No location selected",
                    fontSize = 14.sp
                )
            }
        }
    }
}

@Composable
fun MarkerState(position: LatLng) {
    TODO("Not yet implemented")
}

/**
 * Convert latitude/longitude into a human-readable address string.
 */
fun getAddressFromLatLng(context: android.content.Context, latLng: LatLng): String {
    return try {
        val geocoder = Geocoder(context, Locale.getDefault())
        val addresses: List<Address> = geocoder.getFromLocation(latLng.latitude, latLng.longitude, 1)!!
        if (addresses.isNotEmpty()) {
            val address = addresses[0]
            address.getAddressLine(0) ?: ""
        } else ""
    } catch (e: Exception) {
        "Unknown location"
    }
}

package com.example.assignment6
import com.example.assignment6.AltimeterApp
import com.example.assignment6.CompassLevelApp
import com.example.assignment6.SoundMeterApp
import com.example.assignment6.GyroBallGameApp
import com.example.assignment6.LocationApp
import com.example.assignment6.TrailMapApp
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.assignment6.ui.theme.Assignment6Theme



class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
//            AltimeterApp()
//            CompassLevelApp()
//            SoundMeterApp()
//            GyroBallGameApp()
            LocationApp()
//            TrailMapApp()


        }
    }
}


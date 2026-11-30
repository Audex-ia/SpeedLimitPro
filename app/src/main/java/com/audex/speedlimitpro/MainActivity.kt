package com.audex.speedlimitpro

import android.Manifest
import android.content.pm.PackageManager
import android.location.Location
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority

class MainActivity : ComponentActivity() {
    private val requestPermission = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { refreshLocation() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { SpeedLimitScreen() }
    }

    @Composable
    private fun SpeedLimitScreen() {
        var speed by remember { mutableIntStateOf(0) }
        var status by remember { mutableStateOf("Esperando ubicación") }

        fun getLocation() {
            val granted = ContextCompat.checkSelfPermission(
                this, Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                status = "Permiso de ubicación necesario"
                return
            }
            LocationServices.getFusedLocationProviderClient(this)
                .getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null)
                .addOnSuccessListener { location: Location? ->
                    if (location != null) {
                        speed = (location.speed * 3.6f).toInt().coerceAtLeast(0)
                        status = "Velocidad GPS · límite no disponible"
                    } else status = "Buscando señal GPS…"
                }
                .addOnFailureListener { status = "No se pudo obtener GPS" }
        }

        LaunchedEffect(Unit) { getLocation() }

        MaterialTheme {
            Column(
                modifier = Modifier.fillMaxSize().background(Color(0xFF090D13)).padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text("SPEEDLIMIT PRO", color = Color(0xFFB8C7D9), fontSize = 14.sp, letterSpacing = 3.sp)
                Spacer(Modifier.height(36.dp))
                Text("VELOCIDAD GPS", color = Color(0xFF7F91A6), fontSize = 13.sp)
                Text("$speed", color = Color.White, fontSize = 92.sp)
                Text("km/h", color = Color(0xFF9BAABD), fontSize = 18.sp)
                Spacer(Modifier.height(28.dp))
                Surface(color = Color(0xFF172331), shape = RoundedCornerShape(18.dp)) {
                    Column(Modifier.padding(horizontal = 28.dp, vertical = 18.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("LÍMITE DE LA VÍA", color = Color(0xFF8EA2B8), fontSize = 12.sp)
                        Text("—", color = Color(0xFFFFB74D), fontSize = 48.sp)
                        Text("Sin datos contrastados", color = Color(0xFF8EA2B8), fontSize = 12.sp)
                    }
                }
                Spacer(Modifier.height(24.dp))
                Text(status, color = Color(0xFF91A0B2), fontSize = 13.sp)
                Spacer(Modifier.height(18.dp))
                Button(onClick = { getLocation() }) { Text("Actualizar GPS") }
            }
        }
    }

    private fun refreshLocation() { /* Location is refreshed when the screen recomposes or button is pressed. */ }
}

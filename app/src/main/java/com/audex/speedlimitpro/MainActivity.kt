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
    ) { permissions ->
        if (permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true) {
            refreshLocation()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { SpeedLimitScreen() }
    }

    @Composable
    private fun SpeedLimitScreen() {
        var speed by remember { mutableIntStateOf(0) }
        var status by remember { mutableStateOf("Pulsa actualizar para activar el GPS") }

        fun getLocation() {
            val fineGranted = ContextCompat.checkSelfPermission(
                this, Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
            val coarseGranted = ContextCompat.checkSelfPermission(
                this, Manifest.permission.ACCESS_COARSE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED

            if (!fineGranted && !coarseGranted) {
                status = "Necesitamos permiso de ubicación"
                requestPermission.launch(arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                ))
                return
            }

            status = "Buscando señal GPS…"
            LocationServices.getFusedLocationProviderClient(this)
                .getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null)
                .addOnSuccessListener { location: Location? ->
                    if (location != null) {
                        speed = (location.speed * 3.6f).toInt().coerceAtLeast(0)
                        status = "GPS activo · límite de vía aún no conectado"
                    } else {
                        status = "Sin posición GPS. Inténtalo en un lugar abierto."
                    }
                }
                .addOnFailureListener { status = "No se pudo obtener GPS" }
        }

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
                Button(onClick = { getLocation() }) { Text("Activar / actualizar GPS") }
            }
        }
    }

    private fun refreshLocation() {
        // The user can tap the GPS button to request a fresh position after granting permission.
    }
}

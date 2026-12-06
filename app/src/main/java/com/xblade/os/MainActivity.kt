
package com.xblade.os

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.View
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.google.android.gms.location.*
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val Black = Color(0xFF090909)
private val Panel = Color(0xFF171717)
private val Red = Color(0xFFE32636)
private val White = Color(0xFFF5F5F5)
private val Muted = Color(0xFF929292)

class MainActivity : ComponentActivity() {

    private var speed by mutableStateOf("--")
    private var gpsStatus by mutableStateOf("GPS INACTIVO")

    private lateinit var fused: FusedLocationProviderClient
    private lateinit var callback: LocationCallback

    private val permissionLauncher =
        registerForActivityResult(
            ActivityResultContracts.RequestMultiplePermissions()
        ) { permissions ->
            if (
                permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
            ) {
                startGps()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.decorView.systemUiVisibility =
            View.SYSTEM_UI_FLAG_FULLSCREEN or
            View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or
            View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY

        fused = LocationServices.getFusedLocationProviderClient(this)

        callback = object : LocationCallback() {
            override fun onLocationResult(result: LocationResult) {
                val location = result.lastLocation ?: return
                if (location.hasSpeed()) {
                    speed = (location.speed * 3.6f).toInt().toString()
                    gpsStatus = "GPS CONECTADO"
                }
            }
        }

        setContent {
            MaterialTheme(
                colorScheme = darkColorScheme(
                    primary = Red,
                    background = Black,
                    surface = Panel,
                    onBackground = White,
                    onSurface = White
                )
            ) {
                Dashboard(
                    speed = speed,
                    gpsStatus = gpsStatus,
                    onGps = { requestGps() },
                    onMaps = { openMaps() },
                    onWaze = { launchApp("com.waze") },
                    onSpotify = { launchApp("com.spotify.music") },
                    onYouTubeMusic = {
                        launchApp("com.google.android.apps.youtube.music")
                    },
                    onBluetooth = {
                        startActivity(Intent(Settings.ACTION_BLUETOOTH_SETTINGS))
                    }
                )
            }
        }
    }

    private fun requestGps() {
        val fine = ContextCompat.checkSelfPermission(
            this, Manifest.permission.ACCESS_FINE_LOCATION
        )
        val coarse = ContextCompat.checkSelfPermission(
            this, Manifest.permission.ACCESS_COARSE_LOCATION
        )

        if (
            fine == PackageManager.PERMISSION_GRANTED ||
            coarse == PackageManager.PERMISSION_GRANTED
        ) {
            startGps()
        } else {
            permissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    private fun startGps() {
        try {
            val request = LocationRequest.Builder(
                Priority.PRIORITY_HIGH_ACCURACY, 1000L
            ).setMinUpdateIntervalMillis(1000L).build()

            fused.requestLocationUpdates(
                request,
                callback,
                mainLooper
            )
            gpsStatus = "BUSCANDO GPS"
        } catch (_: SecurityException) {
            gpsStatus = "SIN PERMISO GPS"
        }
    }

    private fun openMaps() {
        val intent = Intent(
            Intent.ACTION_VIEW,
            Uri.parse("google.navigation:q=")
        )
        intent.setPackage("com.google.android.apps.maps")

        try {
            startActivity(intent)
        } catch (_: Exception) {
            startActivity(
                Intent(
                    Intent.ACTION_VIEW,
                    Uri.parse("https://www.google.com/maps")
                )
            )
        }
    }

    private fun launchApp(packageName: String) {
        val intent = packageManager.getLaunchIntentForPackage(packageName)

        if (intent != null) {
            startActivity(intent)
        } else {
            startActivity(
                Intent(
                    Intent.ACTION_VIEW,
                    Uri.parse(
                        "https://play.google.com/store/apps/details?id=$packageName"
                    )
                )
            )
        }
    }

    override fun onDestroy() {
        if (::fused.isInitialized && ::callback.isInitialized) {
            fused.removeLocationUpdates(callback)
        }
        super.onDestroy()
    }
}

@Composable
private fun Dashboard(
    speed: String,
    gpsStatus: String,
    onGps: () -> Unit,
    onMaps: () -> Unit,
    onWaze: () -> Unit,
    onSpotify: () -> Unit,
    onYouTubeMusic: () -> Unit,
    onBluetooth: () -> Unit
) {
    var time by remember { mutableStateOf("--:--") }

    LaunchedEffect(Unit) {
        while (true) {
            time = SimpleDateFormat(
                "HH:mm",
                Locale.getDefault()
            ).format(Date())
            delay(1000)
        }
    }

    Row(
        Modifier
            .fillMaxSize()
            .background(Black)
            .padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {

        // SIDEBAR
        Column(
            Modifier.width(75.dp).fillMaxHeight(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    "X",
                    color = Red,
                    fontSize = 36.sp,
                    fontWeight = FontWeight.Black
                )
                Text(
                    "BLADE",
                    color = White,
                    fontSize = 9.sp,
                    letterSpacing = 2.sp
                )

                Spacer(Modifier.height(28.dp))

                SideButton(Icons.Default.Dashboard, "HOME") {}
                SideButton(Icons.Default.Map, "MAP") { onMaps() }
                SideButton(Icons.Default.MusicNote, "MUSIC") { onSpotify() }
                SideButton(Icons.Default.Bluetooth, "BT") { onBluetooth() }
            }

            Text("1.0", color = Muted, fontSize = 10.sp)
        }

        // MAIN DASHBOARD
        Column(
            Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        "X BLADE OS",
                        color = White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 2.sp
                    )
                    Text(
                        "MOTORCYCLE DISPLAY",
                        color = Muted,
                        fontSize = 9.sp,
                        letterSpacing = 2.sp
                    )
                }

                Text(
                    time,
                    color = White,
                    fontSize = 20.sp
                )
            }

            // FUNCTIONAL SPLIT SCREEN
            Row(
                Modifier.weight(1f).fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                // SPEED PANEL
                PanelCard(Modifier.weight(0.9f)) {
                    Text(
                        "SPEED · GPS",
                        color = Muted,
                        fontSize = 10.sp,
                        letterSpacing = 1.5.sp
                    )

                    Spacer(Modifier.height(12.dp))

                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            speed,
                            color = White,
                            fontSize = 62.sp,
                            fontWeight = FontWeight.Light
                        )
                        Text(
                            "km/h",
                            color = Muted,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(
                                bottom = 12.dp,
                                start = 5.dp
                            )
                        )
                    }

                    Text(
                        gpsStatus,
                        color = Red,
                        fontSize = 10.sp
                    )

                    Spacer(Modifier.weight(1f))

                    Button(
                        onClick = onGps,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Red
                        )
                    ) {
                        Icon(Icons.Default.MyLocation, null)
                        Spacer(Modifier.width(6.dp))
                        Text("ACTIVAR GPS")
                    }
                }

                // NAVIGATION + MUSIC PANELS
                Column(
                    Modifier.weight(1.1f).fillMaxHeight(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {

                    PanelCard(Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.Navigation,
                                null,
                                tint = Red
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                "NAVEGACIÓN",
                                color = Muted,
                                fontSize = 10.sp,
                                letterSpacing = 1.sp
                            )
                        }

                        Spacer(Modifier.height(8.dp))

                        Text(
                            "¿A dónde vamos?",
                            color = White,
                            fontSize = 21.sp
                        )

                        Text(
                            "Elegí tu aplicación de navegación",
                            color = Muted,
                            fontSize = 10.sp
                        )

                        Spacer(Modifier.weight(1f))

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = onMaps,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Red
                                )
                            ) {
                                Text("MAPS")
                            }

                            OutlinedButton(onClick = onWaze) {
                                Text("WAZE", color = White)
                            }
                        }
                    }

                    PanelCard(Modifier.weight(0.8f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.MusicNote,
                                null,
                                tint = Red
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                "MULTIMEDIA",
                                color = Muted,
                                fontSize = 10.sp,
                                letterSpacing = 1.sp
                            )
                        }

                        Spacer(Modifier.height(12.dp))

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = onSpotify,
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("SPOTIFY", fontSize = 10.sp)
                            }

                            OutlinedButton(
                                onClick = onYouTubeMusic,
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("YOUTUBE MUSIC", fontSize = 9.sp)
                            }
                        }
                    }
                }
            }

            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    "HONDA X-BLADE",
                    color = Muted,
                    fontSize = 9.sp,
                    letterSpacing = 2.sp
                )
                Text(
                    "BLACK / RED",
                    color = Red,
                    fontSize = 9.sp,
                    letterSpacing = 2.sp
                )
            }
        }
    }
}

@Composable
private fun PanelCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier
            .background(Panel, RoundedCornerShape(12.dp))
            .padding(16.dp),
        content = content
    )
}

@Composable
private fun SideButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit
) {
    Column(
        Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(icon, null, tint = Red, modifier = Modifier.size(22.dp))
        Text(label, color = Muted, fontSize = 8.sp)
    }
}

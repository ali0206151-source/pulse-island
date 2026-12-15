package com.pulseisland

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences("pill", MODE_PRIVATE)
        setContent {
            var width by remember { mutableFloatStateOf(prefs.getFloat("width", 120f)) }
            var height by remember { mutableFloatStateOf(prefs.getFloat("height", 34f)) }
            var x by remember { mutableFloatStateOf(prefs.getFloat("x", 0f)) }
            var y by remember { mutableFloatStateOf(prefs.getFloat("y", 70f)) }
            MaterialTheme {
                Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(22.dp)) {
                    Text("PULSE Island", style = MaterialTheme.typography.headlineMedium)
                    Text("Minimal floating black pill", style = MaterialTheme.typography.bodyMedium)
                    Spacer(Modifier.height(24.dp))
                    SettingSlider("Width", width, 70f, 260f, " px") { width = it }
                    SettingSlider("Height", height, 18f, 70f, " px") { height = it }
                    SettingSlider("Horizontal position", x, -250f, 250f, " px") { x = it }
                    SettingSlider("Vertical position", y, 0f, 300f, " px") { y = it }
                    Spacer(Modifier.height(18.dp))
                    Button(onClick = {
                        prefs.edit().putFloat("width", width).putFloat("height", height)
                            .putFloat("x", x).putFloat("y", y).apply()
                        if (!Settings.canDrawOverlays(this@MainActivity)) {
                            val intent = Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                                Uri.parse("package:$packageName"))
                            startActivity(intent)
                        } else {
                            startService(Intent(this@MainActivity, PillOverlayService::class.java))
                        }
                    }, modifier = Modifier.fillMaxWidth()) { Text("Save settings & show pill") }
                    Spacer(Modifier.height(10.dp))
                    OutlinedButton(onClick = {
                        stopService(Intent(this@MainActivity, PillOverlayService::class.java))
                    }, modifier = Modifier.fillMaxWidth()) { Text("Hide pill") }
                    Spacer(Modifier.height(12.dp))
                    Text("If Android asks for display-over-other-apps permission, allow PULSE Island, then return and tap Save again.",
                        style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}

@Composable
private fun SettingSlider(
    title: String, value: Float, min: Float, max: Float, suffix: String,
    onValue: (Float) -> Unit
) {
    Column(Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
        Text("$title: ${value.toInt()}$suffix")
        Slider(value = value, onValueChange = onValue, valueRange = min..max)
    }
}

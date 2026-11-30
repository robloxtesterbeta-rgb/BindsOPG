package com.opg.binds

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MainScreen()
        }
    }
}

@Composable
fun MainScreen() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("opg_prefs", Context.MODE_PRIVATE) }

    var isOverlayActive by remember { mutableStateOf(OverlayService.isRunning) }
    var windowSizePx by remember { mutableFloatStateOf(prefs.getFloat("win_size", 260f)) }
    var clickDelayMs by remember { mutableFloatStateOf(prefs.getFloat("click_delay", 150f)) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF0D0D12), Color(0xFF1A1625))
                )
            )
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E2A)),
            elevation = CardDefaults.cardElevation(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "BIND'S OPG",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFFFF3B5C),
                    letterSpacing = 2.sp
                )
                Text(
                    text = "RP OVERLAY SYSTEM",
                    fontSize = 12.sp,
                    color = Color.Gray
                )

                Spacer(modifier = Modifier.height(32.dp))

                Button(
                    onClick = {
                        if (!Settings.canDrawOverlays(context)) {
                            val intent = Intent(
                                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                                Uri.parse("package:${context.packageName}")
                            )
                            context.startActivity(intent)
                        } else if (AutoClickService.instance == null) {
                            context.startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
                        } else {
                            val serviceIntent = Intent(context, OverlayService::class.java)
                            if (isOverlayActive) {
                                context.stopService(serviceIntent)
                                isOverlayActive = false
                            } else {
                                context.startService(serviceIntent)
                                isOverlayActive = true
                            }
                        }
                    },
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isOverlayActive) Color(0xFF2E2E3E) else Color(0xFFFF3B5C)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(60.dp)
                ) {
                    Text(
                        text = if (isOverlayActive) "ВЫКЛЮЧИТЬ" else "ВКЛЮЧИТЬ",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = "Размер - ${windowSizePx.toInt()} px",
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 16.sp
                )
                Slider(
                    value = windowSizePx,
                    onValueChange = {
                        windowSizePx = it
                        prefs.edit().putFloat("win_size", it).apply()
                    },
                    valueRange = 200f..400f,
                    colors = SliderDefaults.colors(
                        thumbColor = Color(0xFFFF3B5C),
                        activeTrackColor = Color(0xFFFF3B5C)
                    )
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Скорость тыканья: ${clickDelayMs.toInt()} мс",
                    color = Color.LightGray,
                    fontSize = 14.sp
                )
                Slider(
                    value = clickDelayMs,
                    onValueChange = {
                        clickDelayMs = it
                        prefs.edit().putFloat("click_delay", it).apply()
                    },
                    valueRange = 50f..1000f,
                    colors = SliderDefaults.colors(
                        thumbColor = Color(0xFF00E5FF),
                        activeTrackColor = Color(0xFF00E5FF)
                    )
                )
            }
        }
    }
}

package com.opg.binds

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.io.File
import java.io.FileOutputStream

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
    val prefs = remember { context.getSharedPreferences("gos_prefs", Context.MODE_PRIVATE) }

    var isOverlayActive by remember { mutableStateOf(OverlayService.isRunning) }
    var windowSizePx by remember { mutableFloatStateOf(prefs.getFloat("win_size", 290f)) }
    var btnSizeDp by remember { mutableFloatStateOf(prefs.getFloat("btn_size", 52f)) }
    var clickDelayMs by remember { mutableFloatStateOf(prefs.getFloat("click_delay", 60f)) }
    var btnShape by remember { mutableIntStateOf(prefs.getInt("btn_shape", 0)) }
    var btnTone by remember { mutableFloatStateOf(prefs.getFloat("btn_tone", 0.15f)) }
    var winTone by remember { mutableFloatStateOf(prefs.getFloat("win_tone", 0.08f)) }
    var hasCustomImage by remember { mutableStateOf(File(context.filesDir, "custom_btn.png").exists()) }

    val imagePicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) {
            try {
                val input = context.contentResolver.openInputStream(uri)
                val outFile = File(context.filesDir, "custom_btn.png")
                FileOutputStream(outFile).use { output ->
                    input?.copyTo(output)
                }
                input?.close()
                hasCustomImage = true
            } catch (_: Exception) {}
        }
    }

    val scrollState = rememberScrollState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF050505), Color(0xFF1A1A1A), Color(0xFF0A0A0A))
                )
            )
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF121212)),
            elevation = CardDefaults.cardElevation(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, Color(0xFF333333), RoundedCornerShape(28.dp))
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(scrollState),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "BIND'S ФСБ / ДПС",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                    letterSpacing = 2.sp
                )
                Text(
                    text = "КИНОЛОГ • УК РФ • КоАП • ANTI-KIDS",
                    fontSize = 11.sp,
                    color = Color(0xFF9E9E9E)
                )

                Spacer(modifier = Modifier.height(20.dp))

                Button(
                    onClick = {
                        if (!Settings.canDrawOverlays(context)) {
                            context.startActivity(
                                Intent(
                                    Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                                    Uri.parse("package:${context.packageName}")
                                )
                            )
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
                        containerColor = if (isOverlayActive) Color(0xFF2B2B2B) else Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                ) {
                    Text(
                        text = if (isOverlayActive) "ВЫКЛЮЧИТЬ" else "ВКЛЮЧИТЬ",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isOverlayActive) Color.White else Color.Black
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))
                                Text("Форма кнопки открытия:", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    listOf("Капсула", "Круг", "Квадрат").forEachIndexed { idx, title ->
                        val selected = btnShape == idx
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (selected) Color.White else Color(0xFF222222))
                                .clickable {
                                    btnShape = idx
                                    prefs.edit().putInt("btn_shape", idx).apply()
                                }
                                .padding(horizontal = 16.dp, vertical = 10.dp)
                        ) {
                            Text(
                                text = title,
                                color = if (selected) Color.Black else Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { imagePicker.launch("image/*") },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = if (hasCustomImage) "Сменить фото кнопки" else "Выбрать фото на кнопку",
                            color = Color.White,
                            fontSize = 12.sp
                        )
                    }
                    if (hasCustomImage) {
                        OutlinedButton(
                            onClick = {
                                File(context.filesDir, "custom_btn.png").delete()
                                hasCustomImage = false
                            },
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text("Сброс", color = Color(0xFFFF5252), fontSize = 12.sp)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text("Размер кнопки - ${btnSizeDp.toInt()} px", color = Color.White, fontSize = 14.sp)
                Slider(
                    value = btnSizeDp,
                    onValueChange = {
                        btnSizeDp = it
                        prefs.edit().putFloat("btn_size", it).apply()
                    },
                    valueRange = 36f..90f,
                    colors = SliderDefaults.colors(thumbColor = Color.White, activeTrackColor = Color.White)
                )

                Text("Размер окна - ${windowSizePx.toInt()} px", color = Color.White, fontSize = 14.sp)
                Slider(
                    value = windowSizePx,
                    onValueChange = {
                        windowSizePx = it
                        prefs.edit().putFloat("win_size", it).apply()
                    },
                    valueRange = 230f..420f,
                    colors = SliderDefaults.colors(thumbColor = Color.White, activeTrackColor = Color.White)
                )

                Text("Контраст кнопки (Чёрный / Белый): ${(btnTone * 100).toInt()}%", color = Color(0xFFCCCCCC), fontSize = 13.sp)
                Slider(
                    value = btnTone,
                    onValueChange = {
                        btnTone = it
                        prefs.edit().putFloat("btn_tone", it).apply()
                    },
                    valueRange = 0f..1f,
                    colors = SliderDefaults.colors(thumbColor = Color.LightGray, activeTrackColor = Color.Gray)
                )

                Text("Контраст окна (Чёрный / Белый): ${(winTone * 100).toInt()}%", color = Color(0xFFCCCCCC), fontSize = 13.sp)
                Slider(
                    value = winTone,
                    onValueChange = {
                        winTone = it
                        prefs.edit().putFloat("win_tone", it).apply()
                    },
                    valueRange = 0f..1f,
                    colors = SliderDefaults.colors(thumbColor = Color.LightGray, activeTrackColor = Color.Gray)
                )

                Text("Скорость тыканья (на ходу): ${clickDelayMs.toInt()} мс", color = Color(0xFFCCCCCC), fontSize = 13.sp)
                Slider(
                    value = clickDelayMs,
                    onValueChange = {
                        clickDelayMs = it
                        prefs.edit().putFloat("click_delay", it).apply()
                    },
                    valueRange = 30f..600f,
                    colors = SliderDefaults.colors(thumbColor = Color.White, activeTrackColor = Color.White)
                )
            }
        }
    }
}

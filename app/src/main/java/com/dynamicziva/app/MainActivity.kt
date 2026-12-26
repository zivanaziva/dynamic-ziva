package com.dynamicziva.app

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class PillTheme(val name: String, val background: Color, val accent: Color)

private val themes = listOf(
    PillTheme("Klasik", Color(0xFF111318), Color(0xFF58A6FF)),
    PillTheme("Neon Night", Color(0xFF17102D), Color(0xFFFF4FC3)),
    PillTheme("Crystal Glass", Color(0xFF303943), Color(0xFFB8E5FF)),
    PillTheme("Merah Sinyal", Color(0xFF641D24), Color(0xFFFFD34E)),
    PillTheme("Matcha", Color(0xFF344638), Color(0xFFC7E4A0)),
    PillTheme("Vision Core", Color(0xFF17191D), Color(0xFFFFB45C))
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            var selected by remember { mutableStateOf(themes.first()) }
            var pillWidth by remember { mutableFloatStateOf(112f) }
            var pillHeight by remember { mutableFloatStateOf(34f) }
            var reduceMotion by remember { mutableStateOf(false) }
            var hideWhenNoNotification by remember { mutableStateOf(true) }
            MaterialTheme(colorScheme = lightColorScheme(
                primary = Color(0xFF89502F),
                background = Color(0xFFFAF1EC),
                surface = Color(0xFFFFFCFA)
            )) {
                Surface(modifier = Modifier.fillMaxSize(), color = Color(0xFFFAF1EC)) {
                    Column(Modifier.fillMaxSize().padding(20.dp)) {
                        Text("DYNAMIC ZIVA", fontSize = 25.sp, color = Color(0xFF28211D))
                        Text("Dynamic Island & Theme Studio", color = Color(0xFF8B6956))
                        Spacer(Modifier.height(22.dp))
                        Card(shape = RoundedCornerShape(24.dp)) {
                            Column(Modifier.fillMaxWidth().padding(18.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("PRATINJAU DYNAMIC PILL", style = MaterialTheme.typography.labelMedium)
                                Spacer(Modifier.height(18.dp))
                                Box(
                                    Modifier.width(pillWidth.dp).height(pillHeight.dp)
                                        .background(selected.background, RoundedCornerShape(50))
                                        .clickable { },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Box(Modifier.size(9.dp).background(selected.accent, RoundedCornerShape(50)))
                                }
                                Spacer(Modifier.height(12.dp))
                                Text(selected.name, color = Color.DarkGray)
                            }
                        }
                        Spacer(Modifier.height(18.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Palette, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Koleksi tema", style = MaterialTheme.typography.titleMedium)
                        }
                        Spacer(Modifier.height(8.dp))
                        LazyVerticalGrid(columns = GridCells.Fixed(3), modifier = Modifier.height(150.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(themes) { theme ->
                                Card(
                                    modifier = Modifier.fillMaxWidth().clickable { selected = theme },
                                    colors = CardDefaults.cardColors(containerColor = theme.background),
                                    shape = RoundedCornerShape(16.dp)
                                ) {
                                    Column(Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                        Box(Modifier.width(48.dp).height(15.dp).background(Color.Black, RoundedCornerShape(50)), contentAlignment = Alignment.Center) {
                                            Box(Modifier.size(5.dp).background(theme.accent, RoundedCornerShape(50)))
                                        }
                                        Spacer(Modifier.height(7.dp))
                                        Text(theme.name, color = Color.White, fontSize = 10.sp)
                                    }
                                }
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Tune, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Ukuran dan gerakan", style = MaterialTheme.typography.titleMedium)
                        }
                        Text("Lebar pil: ${pillWidth.toInt()} dp")
                        Slider(value = pillWidth, onValueChange = { pillWidth = it }, valueRange = 75f..180f)
                        Text("Tinggi pil: ${pillHeight.toInt()} dp")
                        Slider(value = pillHeight, onValueChange = { pillHeight = it }, valueRange = 24f..60f)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Sembunyikan pil jika tidak ada notifikasi", modifier = Modifier.weight(1f))
                            Switch(checked = hideWhenNoNotification, onCheckedChange = { hideWhenNoNotification = it })
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Kurangi animasi", modifier = Modifier.weight(1f))
                            Switch(checked = reduceMotion, onCheckedChange = { reduceMotion = it })
                        }
                        Spacer(Modifier.weight(1f))
                        Button(
                            onClick = {
                                if (!Settings.canDrawOverlays(this@MainActivity)) {
                                    val intent = Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName"))
                                    startActivity(intent)
                                } else {
                                    startService(Intent(this@MainActivity, PillOverlayService::class.java).apply {
                                        putExtra("theme", selected.name)
                                        putExtra("width", pillWidth)
                                        putExtra("height", pillHeight)
                                        putExtra("hideWhenNoNotification", hideWhenNoNotification)
                                    })
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.Visibility, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Aktifkan Dynamic Pill")
                        }
                        Text("Tahap awal: tema, preview, ukuran, dan overlay dasar. Fitur notifikasi/media dikembangkan berikutnya.", fontSize = 11.sp, color = Color.Gray)
                    }
                }
            }
        }
    }
}

package com.ghogha.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ghogha.app.data.toFa
import com.ghogha.app.ui.theme.*
import com.ghogha.app.viewmodel.GhoghaViewModel

@Composable
fun NotificationSettingsScreen(
    vm: GhoghaViewModel,
    onRequestPermission: () -> Unit
) {
    val state by vm.state.collectAsState()
    var prefs by remember(state.notificationPrefs) { mutableStateOf(state.notificationPrefs) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("🔔 تنظیمات نوتیفیکیشن سختگیرانه", color = TextPrimary, fontWeight = FontWeight.Black, fontSize = 17.sp)
        Text("نوتیفیکیشن‌ها حتی وقتی برنامه بسته است توسط سیستم اندروید (WorkManager) ارسال می‌شوند.", color = TextMuted, fontSize = 12.sp)

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(CardBg)
                .border(1.dp, CardBorder, RoundedCornerShape(18.dp))
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Text("فعال‌سازی نوتیفیکیشن پس‌زمینه", color = TextPrimary, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                Switch(checked = prefs.enabled, onCheckedChange = { prefs = prefs.copy(enabled = it) })
            }

            Text("شروع بازه نوتیف (بیداری): ساعت ${prefs.wakeHour.toFa()}:۰۰", color = NeonCyan, fontSize = 13.sp)
            Slider(
                value = prefs.wakeHour.toFloat(),
                onValueChange = { prefs = prefs.copy(wakeHour = it.toInt()) },
                valueRange = 5f..12f,
                steps = 6
            )

            Text("پایان بازه نوتیف (خواب): ساعت ${prefs.sleepHour.toFa()}:۰۰", color = NeonAmber, fontSize = 13.sp)
            Slider(
                value = prefs.sleepHour.toFloat(),
                onValueChange = { prefs = prefs.copy(sleepHour = it.toInt()) },
                valueRange = 19f..23f,
                steps = 3
            )

            Text("بازه تکرار نوتیفیکیشن‌ها:", color = TextPrimary, fontSize = 13.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(1, 2, 3, 4).forEach { h ->
                    FilterChip(
                        selected = prefs.intervalHours == h,
                        onClick = { prefs = prefs.copy(intervalHours = h) },
                        label = { Text("هر ${h.toFa()} ساعت") }
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Text("تیکه انداختن وقتی مطالعه امروز صفره", color = TextPrimary, fontSize = 13.sp, modifier = Modifier.weight(1f))
                Switch(checked = prefs.tauntOnZeroStudy, onCheckedChange = { prefs = prefs.copy(tauntOnZeroStudy = it) })
            }

            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Text("نوتیف فوری هنگام خروج از تایمر", color = TextPrimary, fontSize = 13.sp, modifier = Modifier.weight(1f))
                Switch(checked = prefs.tauntOnLeaveApp, onCheckedChange = { prefs = prefs.copy(tauntOnLeaveApp = it) })
            }
        }

        Button(
            onClick = {
                onRequestPermission()
                vm.updateNotificationPrefs(prefs)
            },
            modifier = Modifier.fillMaxWidth().height(50.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = NeonEmerald)
        ) {
            Text("ذخیره و برنامه‌ریزی نوتیفیکیشن‌ها ✅", color = Color(0xFF020617), fontWeight = FontWeight.Black)
        }

        OutlinedButton(
            onClick = {
                onRequestPermission()
                vm.sendTestNotificationNow()
            },
            modifier = Modifier.fillMaxWidth().height(48.dp),
            shape = RoundedCornerShape(16.dp)
        ) {
            Text("تست نوتیفیکیشن تیکه‌دار همین الان 🔔", color = NeonAmber, fontWeight = FontWeight.Bold)
        }
    }
}

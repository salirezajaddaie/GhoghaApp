package com.ghogha.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ghogha.app.data.NotificationPrefs
import com.ghogha.app.data.StrictnessLevel
import com.ghogha.app.data.toFa
import com.ghogha.app.ui.theme.*

@Composable
fun OnboardingScreen(
    onRequestNotificationPermission: () -> Unit,
    onComplete: (String, StrictnessLevel, Int, NotificationPrefs) -> Unit
) {
    var userName by remember { mutableStateOf("") }
    var strictness by remember { mutableStateOf(StrictnessLevel.BOOTCAMP) }
    var wakeHour by remember { mutableIntStateOf(8) }
    var sleepHour by remember { mutableIntStateOf(23) }
    var intervalHours by remember { mutableIntStateOf(2) }
    var dailyGoalMins by remember { mutableIntStateOf(240) }
    var tauntZero by remember { mutableStateOf(true) }
    var tauntLeave by remember { mutableStateOf(true) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Spacer(Modifier.height(8.dp))
        Text(
            "⚡ خوش اومدی به پروژه غوغا",
            color = TextPrimary,
            fontSize = 24.sp,
            fontWeight = FontWeight.Black
        )
        Text(
            "قبل از شروع، به فرمانده بگو چجوری، کی‌ها و با چه لحنی مچ تنبلیت رو بگیره!",
            color = TextMuted,
            fontSize = 13.sp
        )

        // Name
        OutlinedTextField(
            value = userName,
            onValueChange = { userName = it },
            label = { Text("اسمت چیه؟ (برای صدا زدنت تو نوتیف‌ها)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp)
        )

        // Strictness selector
        Text("۱. لحن فرمانده و نوتیفیکیشن‌ها چجوری باشه؟", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
        StrictnessLevel.entries.forEach { level ->
            val selected = strictness == level
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(if (selected) NeonRose.copy(alpha = 0.16f) else CardBg)
                    .border(1.dp, if (selected) NeonRose else CardBorder, RoundedCornerShape(16.dp))
                    .clickable { strictness = level }
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RadioButton(selected = selected, onClick = { strictness = level })
                Spacer(Modifier.width(8.dp))
                Column {
                    Text(level.titleFa, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text(level.subtitleFa, color = TextMuted, fontSize = 12.sp)
                }
            }
        }

        // Notification schedule
        Text("۲. چه ساعت‌هایی بیداری و هر چند ساعت نوتیف بدم؟", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(CardBg)
                .border(1.dp, CardBorder, RoundedCornerShape(18.dp))
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("شروع روز (بیداری): ساعت ${wakeHour.toFa()}:۰۰", color = NeonCyan, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            Slider(
                value = wakeHour.toFloat(),
                onValueChange = { wakeHour = it.toInt() },
                valueRange = 5f..12f,
                steps = 6
            )

            Text("پایان روز (خواب): ساعت ${sleepHour.toFa()}:۰۰", color = NeonAmber, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            Slider(
                value = sleepHour.toFloat(),
                onValueChange = { sleepHour = it.toInt() },
                valueRange = 19f..23f,
                steps = 3
            )

            Text("فاصله مچ‌گیری (هر چند ساعت نوتیف بفرستم؟):", color = TextPrimary, fontSize = 13.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(1, 2, 3, 4).forEach { h ->
                    FilterChip(
                        selected = intervalHours == h,
                        onClick = { intervalHours = h },
                        label = { Text("هر ${h.toFa()} ساعت") }
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Text("تیکه انداختن وقتی مطالعه امروز صفره", color = TextPrimary, fontSize = 13.sp, modifier = Modifier.weight(1f))
                Switch(checked = tauntZero, onCheckedChange = { tauntZero = it })
            }
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Text("نوتیف فوری وقتی وسط تایمر از برنامه می‌ری بیرون", color = TextPrimary, fontSize = 13.sp, modifier = Modifier.weight(1f))
                Switch(checked = tauntLeave, onCheckedChange = { tauntLeave = it })
            }
        }

        // Daily goal
        Text("۳. هدف مطالعه روزانه‌ات چقدره؟ (${(dailyGoalMins / 60).toFa()} ساعت)", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
        Slider(
            value = dailyGoalMins.toFloat(),
            onValueChange = { dailyGoalMins = (it.toInt() / 30) * 30 },
            valueRange = 60f..600f
        )

        Button(
            onClick = {
                onRequestNotificationPermission()
                onComplete(
                    userName,
                    strictness,
                    dailyGoalMins,
                    NotificationPrefs(
                        enabled = true,
                        wakeHour = wakeHour,
                        sleepHour = sleepHour,
                        intervalHours = intervalHours,
                        tauntOnZeroStudy = tauntZero,
                        tauntOnLeaveApp = tauntLeave
                    )
                )
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            shape = RoundedCornerShape(18.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
            contentPadding = PaddingValues()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Brush.horizontalGradient(listOf(NeonRose, NeonAmber))),
                contentAlignment = Alignment.Center
            ) {
                Text("تایید، فعال‌سازی نوتیف و ورود به اتاق فرمان ⚡", color = Color(0xFF090E1A), fontWeight = FontWeight.Black, fontSize = 14.sp)
            }
        }
        Spacer(Modifier.height(16.dp))
    }
}

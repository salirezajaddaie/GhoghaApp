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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ghogha.app.data.PrayerCity
import com.ghogha.app.data.PrayerTimesCalculator
import com.ghogha.app.data.SpiritualRepository
import com.ghogha.app.ui.theme.*
import com.ghogha.app.viewmodel.GhoghaViewModel

@Composable
fun PrayerSpiritualScreen(vm: GhoghaViewModel, onRequestPermission: () -> Unit, onBack: () -> Unit) {
    val state by vm.state.collectAsState()
    var settings by remember(state.prayerSettings) { mutableStateOf(state.prayerSettings) }
    val times = remember(settings.city) { PrayerTimesCalculator.calculate(settings.city) }
    var quoteIdx by remember { mutableIntStateOf(0) }
    val currentQuote = SpiritualRepository.itemForIndex(quoteIdx)

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("🕌 اوقات شرعی و آرامش معنوی", color = TextPrimary, fontWeight = FontWeight.Black, fontSize = 16.sp)
            TextButton(onClick = onBack) { Text("بازگشت", color = CalmTeal) }
        }

        GlassCard(cornerRadius = 24.dp, accentBorder = CalmSage.copy(alpha = 0.5f), padding = 16.dp) {
            Text("انتخاب افق شهر (محاسبه دقیق ژئوفیزیک تهران):", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            Spacer(Modifier.height(10.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PrayerCity.entries.forEach { city ->
                    val sel = settings.city == city
                    Box(
                        modifier = Modifier.weight(1f).clip(RoundedCornerShape(14.dp)).background(if (sel) CalmSage.copy(alpha = 0.22f) else CalmBg).border(1.dp, if (sel) CalmSage else CardBorder, RoundedCornerShape(14.dp)).clickable { settings = settings.copy(city = city) }.padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) { Text(city.titleFa, color = if (sel) CalmSage else TextMuted, fontWeight = FontWeight.Black, fontSize = 13.sp) }
                }
            }
            Spacer(Modifier.height(14.dp))
            PrayerRow("🌅 اذان صبح", times.format(times.fajr), settings.notifyFajr) { settings = settings.copy(notifyFajr = it) }
            PrayerRow("☀️ طلوع آفتاب", times.format(times.sunrise), null) {}
            PrayerRow("🌤️ اذان ظهر", times.format(times.dhuhr), settings.notifyDhuhr) { settings = settings.copy(notifyDhuhr = it) }
            PrayerRow("🌇 غروب آفتاب", times.format(times.sunset), null) {}
            PrayerRow("🌙 اذان مغرب", times.format(times.maghrib), settings.notifyMaghrib) { settings = settings.copy(notifyMaghrib = it) }
            Spacer(Modifier.height(10.dp))
            Button(
                onClick = { onRequestPermission(); vm.updatePrayerSettings(settings) },
                modifier = Modifier.fillMaxWidth().height(48.dp), shape = RoundedCornerShape(14.dp), colors = ButtonDefaults.buttonColors(containerColor = CalmSage)
            ) { Text("ذخیره و فعال‌سازی نوتیف نماز 🕌", color = Color(0xFF071310), fontWeight = FontWeight.Black) }
        }

        GlassCard(cornerRadius = 24.dp, accentBorder = CalmSand.copy(alpha = 0.5f), padding = 18.dp) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("✨ ${currentQuote.category}", color = CalmSand, fontWeight = FontWeight.Black, fontSize = 14.sp)
                TextButton(onClick = { quoteIdx++ }) { Text("بعدی ↻", color = CalmTeal, fontWeight = FontWeight.Bold) }
            }
            Spacer(Modifier.height(8.dp))
            Text(currentQuote.arabic, color = TextPrimary, fontSize = 17.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, lineHeight = 28.sp, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(10.dp))
            Text(currentQuote.persian, color = CalmSage, fontSize = 13.sp, textAlign = TextAlign.Center, lineHeight = 21.sp, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(8.dp))
            Text(currentQuote.source, color = TextMuted, fontSize = 11.sp, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
        }
        Spacer(Modifier.height(10.dp))
    }
}

@Composable
private fun PrayerRow(label: String, timeStr: String, checked: Boolean?, onToggle: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp).clip(RoundedCornerShape(14.dp)).background(CalmBg.copy(alpha = 0.7f)).padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(timeStr, color = CalmTeal, fontSize = 15.sp, fontWeight = FontWeight.Black)
            if (checked != null) Switch(checked = checked, onCheckedChange = onToggle)
        }
    }
}

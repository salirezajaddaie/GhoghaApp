package com.ghogha.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ghogha.app.data.AppLanguage
import com.ghogha.app.data.AppThemePreset
import com.ghogha.app.data.fmtNum
import com.ghogha.app.data.toFa
import com.ghogha.app.ui.theme.*
import com.ghogha.app.viewmodel.GhoghaViewModel

@Composable
fun NotificationSettingsScreen(
    vm: GhoghaViewModel,
    onRequestPermission: () -> Unit,
    onBack: () -> Unit
) {
    val state by vm.state.collectAsState()
    val isFa = state.language == AppLanguage.FA
    var prefs by remember(state.notificationPrefs) { mutableStateOf(state.notificationPrefs) }
    var newSubName by remember { mutableStateOf("") }
    var newSubCoeff by remember { mutableIntStateOf(2) }
    var apiKeyInput by remember(state.geminiApiKey) { mutableStateOf(state.geminiApiKey) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
            Text(if (isFa) "⚙️ تنظیمات، ظاهر، زبان و دروس" else "⚙️ Settings, Themes & Subjects", color = TextPrimary, fontWeight = FontWeight.Black, fontSize = 16.sp)
            TextButton(onClick = onBack) { Text(if (isFa) "بازگشت" else "Back", color = CalmTeal) }
        }

        // 0. Real AI Coach (Gemini API Key)
        GlassCard(cornerRadius = 22.dp, accentBorder = CalmSage, padding = 14.dp) {
            Text(if (isFa) "🤖 هوش مصنوعی واقعی فرمانده (Gemini API)" else "🤖 Real AI Coach (Gemini API)", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Text(if (isFa) "کلید رایگان Google AI Studio را وارد کن تا چت کاملاً هوشمند و غیرتکراری شود:" else "Paste your free Gemini API key for real AI coaching:", color = TextMuted, fontSize = 11.sp)
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = apiKeyInput,
                onValueChange = { apiKeyInput = it },
                placeholder = { Text("AIzaSy...", fontSize = 12.sp) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            )
            Spacer(Modifier.height(6.dp))
            Button(
                onClick = { vm.setGeminiApiKey(apiKeyInput) },
                modifier = Modifier.fillMaxWidth().height(44.dp),
                shape = RoundedCornerShape(12.dp)
            ) { Text(if (isFa) "ذخیره کلید هوش مصنوعی 🤖" else "Save AI Key 🤖", fontWeight = FontWeight.Black) }
        }

        // 1. Language Switcher (FA / EN)
        GlassCard(cornerRadius = 22.dp, padding = 14.dp) {
            Text(if (isFa) "🌐 زبان برنامه (Language)" else "🌐 App Language", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Spacer(Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AppLanguage.entries.forEach { lang ->
                    val sel = state.language == lang
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (sel) CalmSage.copy(alpha = 0.22f) else CalmBg)
                            .border(1.dp, if (sel) CalmSage else CardBorder, RoundedCornerShape(14.dp))
                            .clickable { vm.setLanguage(lang) }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(lang.label, color = if (sel) CalmSage else TextMuted, fontWeight = FontWeight.Black, fontSize = 13.sp)
                    }
                }
            }
        }

        // 2. 8 Background Themes Selector
        GlassCard(cornerRadius = 22.dp, padding = 14.dp) {
            Text(if (isFa) "🎨 انتخاب قالب و پس‌زمینه (۸ حالت)" else "🎨 Background & Color Theme (8 Presets)", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Spacer(Modifier.height(10.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                AppThemePreset.entries.forEach { preset ->
                    val sel = state.themePreset == preset
                    val previewPal = paletteFor(preset)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (sel) CalmSage.copy(alpha = 0.16f) else CalmBg.copy(alpha = 0.6f))
                            .border(1.dp, if (sel) CalmSage else CardBorder, RoundedCornerShape(14.dp))
                            .clickable { vm.setThemePreset(preset) }
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Box(modifier = Modifier.size(22.dp).clip(CircleShape).background(previewPal.bgTop).border(2.dp, previewPal.primary, CircleShape))
                            Text(if (isFa) preset.titleFa else preset.titleEn, color = TextPrimary, fontSize = 12.sp, fontWeight = if (sel) FontWeight.Black else FontWeight.Medium)
                        }
                        if (sel) Text("✓", color = CalmSage, fontWeight = FontWeight.Black)
                    }
                }
            }
        }

        // 3. Subjects & Konkur Coefficients Manager
        GlassCard(cornerRadius = 22.dp, padding = 14.dp) {
            Text(if (isFa) "📚 مدیریت دروس و ضریب کنکور" else "📚 Subjects & Exam Coefficients", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = newSubName,
                onValueChange = { newSubName = it },
                placeholder = { Text(if (isFa) "نام درس جدید (مثلاً: الکترونیک قدرت)" else "New subject name...", fontSize = 12.sp) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            )
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(if (isFa) "ضریب:" else "Coeff:", color = TextMuted, fontSize = 12.sp)
                listOf(1, 2, 3, 4).forEach { c ->
                    FilterChip(
                        selected = newSubCoeff == c,
                        onClick = { newSubCoeff = c },
                        label = { Text(c.fmtNum(state.language), fontSize = 11.sp) }
                    )
                }
                Spacer(Modifier.weight(1f))
                Button(
                    onClick = {
                        if (newSubName.isNotBlank()) {
                            val cols = listOf(0xFF537A5A, 0xFF2B8A78, 0xFFC86D51, 0xFF4F6636, 0xFF6B8E78)
                            vm.addSubjectWithCoeff(newSubName, newSubCoeff, cols.random())
                            newSubName = ""
                        }
                    },
                    shape = RoundedCornerShape(12.dp)
                ) { Text(if (isFa) "افزودن" else "Add", fontSize = 12.sp) }
            }
            Spacer(Modifier.height(10.dp))
            state.subjects.forEach { sub ->
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp).clip(RoundedCornerShape(12.dp)).background(CalmBg.copy(alpha = 0.6f)).padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(Color(sub.colorHex)))
                    Spacer(Modifier.width(8.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(sub.name, color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        Text(
                            if (isFa) "ضریب کنکور: ${sub.coefficient.toFa()} • ${sub.minutes.toFa()} دقیقه" else "Coeff: ${sub.coefficient} • ${sub.minutes} min",
                            color = TextMuted,
                            fontSize = 11.sp
                        )
                    }
                    IconButton(onClick = { vm.deleteSubject(sub.id) }) {
                        Icon(Icons.Default.Delete, contentDescription = null, tint = CalmCoral)
                    }
                }
            }
        }

        // 4. Notification Preferences
        GlassCard(cornerRadius = 22.dp, padding = 14.dp) {
            Text(if (isFa) "🔔 تنظیمات نوتیفیکیشن سختگیرانه" else "🔔 Strict Notifications", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Text(if (isFa) "فعال‌سازی نوتیفیکیشن پس‌زمینه" else "Background Reminders", color = TextPrimary, fontSize = 13.sp, modifier = Modifier.weight(1f))
                Switch(checked = prefs.enabled, onCheckedChange = { prefs = prefs.copy(enabled = it) })
            }
            Text(if (isFa) "بیداری: ${prefs.wakeHour.toFa()}:۰۰ | خواب: ${prefs.sleepHour.toFa()}:۰۰" else "Active: ${prefs.wakeHour}:00 - ${prefs.sleepHour}:00", color = CalmTeal, fontSize = 12.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Slider(value = prefs.wakeHour.toFloat(), onValueChange = { prefs = prefs.copy(wakeHour = it.toInt()) }, valueRange = 5f..12f, modifier = Modifier.weight(1f))
                Slider(value = prefs.sleepHour.toFloat(), onValueChange = { prefs = prefs.copy(sleepHour = it.toInt()) }, valueRange = 19f..23f, modifier = Modifier.weight(1f))
            }
            Button(
                onClick = { onRequestPermission(); vm.updateNotificationPrefs(prefs) },
                modifier = Modifier.fillMaxWidth().height(46.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = CalmSage)
            ) { Text(if (isFa) "ذخیره تنظیمات نوتیفیکیشن ✅" else "Save Notifications ✅", color = LocalGhoghaColors.current.onPrimary, fontWeight = FontWeight.Black) }
            Spacer(Modifier.height(6.dp))
            OutlinedButton(
                onClick = { onRequestPermission(); vm.sendTestNotificationNow() },
                modifier = Modifier.fillMaxWidth().height(44.dp),
                shape = RoundedCornerShape(14.dp)
            ) { Text(if (isFa) "تست نوتیفیکیشن همین الان 🔔" else "Test Notification Now 🔔", color = CalmSand, fontWeight = FontWeight.Bold) }
        }
        Spacer(Modifier.height(10.dp))
    }
}

package com.ghogha.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ghogha.app.data.toFa
import com.ghogha.app.data.toFaDigits
import com.ghogha.app.ui.theme.*
import com.ghogha.app.viewmodel.GhoghaViewModel

@Composable
fun KonkurWorkScreen(vm: GhoghaViewModel) {
    var subTab by remember { mutableIntStateOf(0) }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(CardBg).border(1.dp, CardBorder, RoundedCornerShape(18.dp)).padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf("🎓 پیش‌بینی رتبه و روزشمار", "💼 کار و یادآور شخصی").forEachIndexed { idx, label ->
                val sel = subTab == idx
                Box(
                    modifier = Modifier.weight(1f).clip(RoundedCornerShape(14.dp)).background(if (sel) CalmSage.copy(alpha = 0.22f) else Color.Transparent).clickable { subTab = idx }.padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(label, color = if (sel) CalmSage else TextMuted, fontSize = 12.sp, fontWeight = FontWeight.Black)
                }
            }
        }
        if (subTab == 0) RankPredictorSection(vm) else WorkAndRemindersSection(vm)
        Spacer(Modifier.height(10.dp))
    }
}

@Composable
private fun RankPredictorSection(vm: GhoghaViewModel) {
    val state by vm.state.collectAsState()
    var profile by remember(state.konkurProfile) { mutableStateOf(state.konkurProfile) }
    val pred = vm.getRankPrediction()

    GlassCard(cornerRadius = 26.dp, accentBorder = CalmSand.copy(alpha = 0.55f), padding = 16.dp) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column {
                Text("⏳ روزشمار کنکور ارشد", color = CalmSand, fontWeight = FontWeight.Black, fontSize = 14.sp)
                Text("تاریخ هدف: ${profile.examDateIso.toFaDigits()}", color = TextMuted, fontSize = 11.sp)
            }
            Box(modifier = Modifier.clip(RoundedCornerShape(16.dp)).background(CalmSand.copy(alpha = 0.18f)).padding(horizontal = 14.dp, vertical = 8.dp)) {
                Text("${pred.daysRemaining.toInt().toFa()} روز مانده", color = CalmSand, fontWeight = FontWeight.Black, fontSize = 16.sp)
            }
        }
    }

    GlassCard(cornerRadius = 26.dp, accentBorder = CalmSage.copy(alpha = 0.6f), padding = 16.dp) {
        Text("🎯 تخمین هوشمند رتبه روز کنکور", color = TextPrimary, fontWeight = FontWeight.Black, fontSize = 15.sp)
        Text("محاسبه‌شده با منحنی رشد لجستیک، ضرایب ارشد، تاثیر ۲۰٪ معدل و نمره انضباط", color = TextMuted, fontSize = 11.sp)
        Spacer(Modifier.height(12.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            RankBox("رتبه فعلی", pred.currentEstimatedRank.toFa(), "تراز ${pred.currentTaraz.toFa()}", CalmTeal, Modifier.weight(1f))
            RankBox("رتبه محتمل کنکور", pred.projectedLikelyRank.toFa(), "تراز ${pred.projectedTaraz.toFa()}", CalmSage, Modifier.weight(1f))
        }
        Spacer(Modifier.height(8.dp))
        Text("بازه پیش‌بینی: از رتبه ${pred.projectedBestRank.toFa()} (خوش‌بینانه) تا ${pred.projectedSafeRank.toFa()} (محتاطانه)", color = CalmSand, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        Text(pred.admissionAdvice, color = TextPrimary, fontSize = 12.sp, lineHeight = 19.sp, modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(CalmBg.copy(alpha = 0.7f)).padding(10.dp))
    }

    GlassCard(cornerRadius = 24.dp, padding = 16.dp) {
        Text("⚙️ درصدهای فعلی و هدف روزانه‌ات را تنظیم کن", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
        Spacer(Modifier.height(10.dp))
        PctSlider("زبان تخصصی (ضریب ۲)", profile.langPct, CalmTeal) { profile = profile.copy(langPct = it) }
        PctSlider("ریاضیات مهندسی (ضریب ۲)", profile.mathPct, CalmTeal) { profile = profile.copy(mathPct = it) }
        PctSlider("درس تخصصی ۱ (ضریب ۴)", profile.spec1Pct, CalmSage) { profile = profile.copy(spec1Pct = it) }
        PctSlider("درس تخصصی ۲ (ضریب ۴)", profile.spec2Pct, CalmSage) { profile = profile.copy(spec2Pct = it) }
        Text("معدل موثر (تاثیر ۲۰٪): ${String.format("%.1f", profile.gpa).toFaDigits()}", color = CalmSand, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        Slider(value = profile.gpa.toFloat(), onValueChange = { profile = profile.copy(gpa = (it * 2).toInt() / 2.0) }, valueRange = 12f..20f)
        Text("میانگین مطالعه برنامه‌ریزی‌شده: ${String.format("%.1f", profile.plannedDailyHours).toFaDigits()} ساعت در روز", color = CalmLavender, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        Slider(value = profile.plannedDailyHours.toFloat(), onValueChange = { profile = profile.copy(plannedDailyHours = (it * 2).toInt() / 2.0) }, valueRange = 1f..10f)
        Spacer(Modifier.height(8.dp))
        Button(
            onClick = { vm.updateKonkurProfile(profile) },
            modifier = Modifier.fillMaxWidth().height(48.dp), shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent), contentPadding = PaddingValues()
        ) {
            Box(modifier = Modifier.fillMaxSize().background(Brush.horizontalGradient(listOf(CalmSage, CalmTeal))), contentAlignment = Alignment.Center) {
                Text("محاسبه و ذخیره پیش‌بینی رتبه 📊", color = Color(0xFF071310), fontWeight = FontWeight.Black)
            }
        }
    }
}

@Composable
private fun PctSlider(label: String, value: Int, color: Color, onChange: (Int) -> Unit) {
    Text("$label: ${value.toFa()}٪", color = color, fontSize = 12.sp, fontWeight = FontWeight.Bold)
    Slider(value = value.toFloat(), onValueChange = { onChange(it.toInt()) }, valueRange = 0f..100f)
}

@Composable
private fun RankBox(title: String, rankStr: String, sub: String, color: Color, modifier: Modifier) {
    Column(
        modifier = modifier.clip(RoundedCornerShape(16.dp)).background(CalmBg.copy(alpha = 0.75f)).border(1.dp, color.copy(alpha = 0.45f), RoundedCornerShape(16.dp)).padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(title, color = TextMuted, fontSize = 11.sp)
        Text(rankStr, color = color, fontWeight = FontWeight.Black, fontSize = 24.sp)
        Text(sub, color = TextMuted, fontSize = 10.sp)
    }
}

@Composable
private fun WorkAndRemindersSection(vm: GhoghaViewModel) {
    val state by vm.state.collectAsState()
    var work by remember(state.workSchedule) { mutableStateOf(state.workSchedule) }
    var remTitle by remember { mutableStateOf("") }
    var remHour by remember { mutableIntStateOf(18) }
    var remMin by remember { mutableIntStateOf(30) }

    GlassCard(cornerRadius = 24.dp, accentBorder = CalmTeal.copy(alpha = 0.45f), padding = 16.dp) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.weight(1f)) {
                Text("💼 برنامه کاری روزانه", color = TextPrimary, fontWeight = FontWeight.Black, fontSize = 15.sp)
                Text("برنامه می‌دونه کی سر کاری تا مزاحمت نشه", color = TextMuted, fontSize = 11.sp)
            }
            Switch(checked = work.enabled, onCheckedChange = { work = work.copy(enabled = it) })
        }
        if (work.enabled) {
            Spacer(Modifier.height(10.dp))
            Text("شروع کار: ساعت ${work.startHour.toFa()}:۰۰", color = CalmTeal, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Slider(value = work.startHour.toFloat(), onValueChange = { work = work.copy(startHour = it.toInt()) }, valueRange = 6f..14f, steps = 7)
            Text("پایان کار: ساعت ${work.endHour.toFa()}:۰۰", color = CalmSand, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Slider(value = work.endHour.toFloat(), onValueChange = { work = work.copy(endHour = it.toInt()) }, valueRange = 12f..22f, steps = 9)
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Text("توقف نوتیف تیکه‌دار تنبلی در ساعت کاری", color = TextPrimary, fontSize = 12.sp, modifier = Modifier.weight(1f))
                Switch(checked = work.muteTauntsDuringWork, onCheckedChange = { work = work.copy(muteTauntsDuringWork = it) })
            }
        }
        Spacer(Modifier.height(8.dp))
        Button(onClick = { vm.updateWorkSchedule(work) }, modifier = Modifier.fillMaxWidth().height(46.dp), shape = RoundedCornerShape(14.dp), colors = ButtonDefaults.buttonColors(containerColor = CalmTeal)) {
            Text("ذخیره برنامه کاری 💼", color = Color(0xFF071310), fontWeight = FontWeight.Black)
        }
    }

    GlassCard(cornerRadius = 24.dp, accentBorder = CalmSage.copy(alpha = 0.45f), padding = 16.dp) {
        Text("📌 کارهای روزمره با یادآور ساعتی", color = TextPrimary, fontWeight = FontWeight.Black, fontSize = 15.sp)
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(value = remTitle, onValueChange = { remTitle = it }, placeholder = { Text("مثلاً: خرید جزوه، تماس با استاد...", fontSize = 12.sp) }, singleLine = true, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp))
        Spacer(Modifier.height(8.dp))
        val timeStr = "${remHour.toString().padStart(2, '0')}:${remMin.toString().padStart(2, '0')}".toFaDigits()
        Text("ساعت یادآوری: $timeStr", color = CalmSand, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Slider(value = remHour.toFloat(), onValueChange = { remHour = it.toInt() }, valueRange = 0f..23f, modifier = Modifier.weight(1f))
            Slider(value = remMin.toFloat(), onValueChange = { remMin = it.toInt() }, valueRange = 0f..59f, modifier = Modifier.weight(1f))
        }
        Button(
            onClick = { if (remTitle.isNotBlank()) { vm.addPersonalReminder(remTitle, remHour, remMin); remTitle = "" } },
            modifier = Modifier.fillMaxWidth().height(46.dp), shape = RoundedCornerShape(14.dp), colors = ButtonDefaults.buttonColors(containerColor = CalmSage)
        ) { Text("ثبت کار و فعال‌سازی یادآور 🔔", color = Color(0xFF071310), fontWeight = FontWeight.Black) }
        Spacer(Modifier.height(12.dp))
        state.personalReminders.forEach { r ->
            val rt = "${r.hour.toString().padStart(2, '0')}:${r.minute.toString().padStart(2, '0')}".toFaDigits()
            Row(modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp).clip(RoundedCornerShape(14.dp)).background(CalmBg.copy(alpha = 0.7f)).padding(horizontal = 10.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = r.done, onCheckedChange = { vm.togglePersonalReminder(r.id) })
                Column(modifier = Modifier.weight(1f)) {
                    Text(r.title, color = if (r.done) TextMuted else TextPrimary, textDecoration = if (r.done) TextDecoration.LineThrough else TextDecoration.None, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    Text("⏰ یادآوری ساعت $rt", color = CalmSand, fontSize = 11.sp)
                }
                IconButton(onClick = { vm.deletePersonalReminder(r.id) }) { Icon(Icons.Default.Delete, contentDescription = "حذف", tint = CalmCoral) }
            }
        }
    }
}

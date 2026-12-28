package com.ghogha.app.ui.screens

import androidx.compose.foundation.Canvas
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ghogha.app.data.*
import com.ghogha.app.ui.theme.*
import com.ghogha.app.viewmodel.GhoghaViewModel

private const val ABORT_PHRASE = "من همین الان تسلیم تنبلی شدم"

@Composable
fun FocusScreen(vm: GhoghaViewModel) {
    val state by vm.state.collectAsState()
    val mode by vm.timerMode.collectAsState()
    val remaining by vm.remainingSeconds.collectAsState()
    val isRunning by vm.isRunning.collectAsState()
    val microGoal by vm.microGoal.collectAsState()
    val showAbort by vm.showAbortDialog.collectAsState()
    val showIgnitionDone by vm.showIgnitionDoneDialog.collectAsState()

    val todayLog = vm.todayLog()
    val cycleDay = vm.currentCycleDay()
    val activeSubject = state.subjects.firstOrNull { it.id == state.activeSubjectId } ?: state.subjects.first()

    val totalSecs = mode.minutes * 60
    val progress = if (totalSecs > 0) remaining.toFloat() / totalSecs.toFloat() else 0f
    val mins = remaining / 60
    val secs = remaining % 60
    val timeText = "${mins.toString().padStart(2, '0')}:${secs.toString().padStart(2, '0')}".toFaDigits()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header stats strip
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            StatBadge("رتبه", rankForXp(state.xp), "${state.xp.toFa()} XP", NeonEmerald, Modifier.weight(1f))
            StatBadge("انضباط", "${state.disciplineScore.toFa()}٪", "روز ${cycleDay.toFa()} از ۳۰", NeonCyan, Modifier.weight(1f))
            StatBadge("تخلف امروز", todayLog.violations.toFa(), "${todayLog.minutes.toFa()} د مطالعه", NeonRose, Modifier.weight(1f))
        }

        // Golden 2-minute anti-procrastination button
        Button(
            onClick = { vm.startTwoMinuteIgnition() },
            modifier = Modifier.fillMaxWidth().height(50.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
            contentPadding = PaddingValues()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Brush.horizontalGradient(listOf(NeonAmber, Color(0xFFEA580C)))),
                contentAlignment = Alignment.Center
            ) {
                Text("تنبلم! فقط ۲ دقیقه شروع کن ⚡", color = Color(0xFF090E1A), fontWeight = FontWeight.Black, fontSize = 14.sp)
            }
        }

        // Anti-cheat radar toggle
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(CardBg)
                .border(1.dp, if (state.focusGuardEnabled) NeonRose.copy(alpha = 0.4f) else CardBorder, RoundedCornerShape(16.dp))
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("رادار ضد خروج از برنامه", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Text("خروج وسط تایمر = نوتیف تیکه‌دار + جریمه XP", color = TextMuted, fontSize = 11.sp)
            }
            Switch(checked = state.focusGuardEnabled, onCheckedChange = { vm.toggleFocusGuard(it) })
        }

        // Timer modes
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            TimerMode.entries.forEach { m ->
                val sel = m == mode
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (sel) NeonCyan.copy(alpha = 0.2f) else CardBg)
                        .border(1.dp, if (sel) NeonCyan else CardBorder, RoundedCornerShape(12.dp))
                        .clickable { vm.selectTimerMode(m) }
                        .padding(vertical = 10.dp, horizontal = 4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        m.labelFa,
                        color = if (sel) NeonCyan else TextMuted,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                }
            }
        }

        // Circular Timer Card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(CardBg)
                .border(1.dp, CardBorder, RoundedCornerShape(24.dp))
                .padding(vertical = 22.dp),
            contentAlignment = Alignment.Center
        ) {
            val ringColor = when (mode) {
                TimerMode.IGNITION -> NeonAmber
                TimerMode.POMODORO -> NeonEmerald
                TimerMode.KONKUR -> NeonCyan
                TimerMode.BREAK -> NeonViolet
            }
            Box(modifier = Modifier.size(210.dp), contentAlignment = Alignment.Center) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawArc(
                        color = Color(0xFF1E293B),
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        style = Stroke(width = 22f, cap = StrokeCap.Round)
                    )
                    drawArc(
                        color = ringColor,
                        startAngle = -90f,
                        sweepAngle = 360f * progress,
                        useCenter = false,
                        style = Stroke(width = 22f, cap = StrokeCap.Round)
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        if (isRunning) "🔒 قفل تمرکز فعال" else "آماده شروع",
                        color = if (isRunning) NeonRose else TextMuted,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(timeText, color = TextPrimary, fontSize = 44.sp, fontWeight = FontWeight.Black)
                    Text(activeSubject.name, color = NeonCyan, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        // Active subject selector chips
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            state.subjects.take(4).forEach { sub ->
                val sel = sub.id == state.activeSubjectId
                FilterChip(
                    selected = sel,
                    onClick = { vm.setActiveSubject(sub.id) },
                    label = { Text(sub.name, fontSize = 11.sp, maxLines = 1) }
                )
            }
        }

        // Micro-commitment input
        OutlinedTextField(
            value = microGoal,
            onValueChange = { vm.setMicroGoal(it) },
            label = { Text("تعهد این جلسه (مثلاً: حل ۱۰ تست فصل ۱)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp)
        )

        // Start / Abort button
        Button(
            onClick = { vm.onStartOrAbortClick() },
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = if (isRunning && !mode.isBreak) NeonRose else NeonEmerald
            )
        ) {
            Text(
                text = when {
                    isRunning && mode.isBreak -> "پایان استراحت ⏹"
                    isRunning -> "توقف / انصراف (دارای جریمه سنگین) ⛔"
                    else -> "قفل کردن تعهد و شروع تمرکز ▶"
                },
                color = if (isRunning && !mode.isBreak) Color.White else Color(0xFF020617),
                fontWeight = FontWeight.Black,
                fontSize = 14.sp
            )
        }

        // Daily goal progress bar
        val pct = ((todayLog.minutes * 100f) / state.dailyGoalMinutes.coerceAtLeast(1)).coerceIn(0f, 100f)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(CardBg)
                .border(1.dp, CardBorder, RoundedCornerShape(18.dp))
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("هدف مطالعه امروز", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Text(
                    "${todayLog.minutes.toFa()} / ${state.dailyGoalMinutes.toFa()} دقیقه (${pct.toInt().toFa()}٪)",
                    color = NeonEmerald,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
            }
            LinearProgressIndicator(
                progress = { pct / 100f },
                modifier = Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(99.dp)),
                color = if (pct >= 100f) NeonEmerald else NeonCyan,
                trackColor = Color(0xFF1E293B)
            )
        }
    }

    // Strict Anti-Quit Dialog
    if (showAbort) {
        var typed by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { vm.dismissAbortDialog() },
            containerColor = CardBg,
            title = { Text("⛔ واقعاً می‌خوای جا بزنی؟", color = NeonRose, fontWeight = FontWeight.Black) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("تایمر هنوز روشنه! اگه الان لغو کنی جریمه XP و افت انضباط می‌خوری.", color = TextMuted, fontSize = 12.sp)
                    Text("برای انصراف، دقیقاً این جمله رو بنویس:", color = TextPrimary, fontSize = 12.sp)
                    Text(ABORT_PHRASE, color = NeonAmber, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    OutlinedTextField(
                        value = typed,
                        onValueChange = { typed = it },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = { vm.confirmStrictAbort() },
                    enabled = typed.trim() == ABORT_PHRASE,
                    colors = ButtonDefaults.buttonColors(containerColor = NeonRose)
                ) { Text("تایید انصراف") }
            },
            dismissButton = {
                Button(
                    onClick = { vm.dismissAbortDialog() },
                    colors = ButtonDefaults.buttonColors(containerColor = NeonEmerald)
                ) { Text("برمی‌گردم به درس 💪", color = Color(0xFF020617)) }
            }
        )
    }

    // 2-Minute Ignition Done Dialog
    if (showIgnitionDone) {
        AlertDialog(
            onDismissRequest = { vm.dismissIgnitionDialog() },
            containerColor = CardBg,
            title = { Text("🔥 موتور روشن شد!", color = NeonAmber, fontWeight = FontWeight.Black) },
            text = { Text("۲ دقیقه اول رو رد کردی! الان که مغزت گرم شده، کدوم جلسه رو می‌زنی؟", color = TextPrimary) },
            confirmButton = {
                Button(onClick = { vm.continueFromIgnition(TimerMode.POMODORO) }) {
                    Text("۲۵ دقیقه (پومودورو) 🚀")
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { vm.continueFromIgnition(TimerMode.KONKUR) }) {
                    Text("۵۰ دقیقه (کنکوری) ⚡")
                }
            }
        )
    }
}

@Composable
private fun StatBadge(title: String, value: String, sub: String, accent: Color, modifier: Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(CardBg)
            .border(1.dp, accent.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
            .padding(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(title, color = TextMuted, fontSize = 10.sp)
        Text(value, color = accent, fontWeight = FontWeight.Black, fontSize = 13.sp, maxLines = 1)
        Text(sub, color = TextMuted, fontSize = 10.sp, maxLines = 1)
    }
}

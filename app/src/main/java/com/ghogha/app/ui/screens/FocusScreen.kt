package com.ghogha.app.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
    val todaySessions = vm.sessionsForDay(cycleDay)
    val activeSubject = state.subjects.firstOrNull { it.id == state.activeSubjectId } ?: state.subjects.first()

    val totalSecs = mode.minutes * 60
    val progress = if (totalSecs > 0) remaining.toFloat() / totalSecs.toFloat() else 0f
    val mins = remaining / 60
    val secs = remaining % 60
    val timeText = "${mins.toString().padStart(2, '0')}:${secs.toString().padStart(2, '0')}".toFaDigits()

    val infiniteTransition = rememberInfiniteTransition(label = "breath")
    val haloAlpha by infiniteTransition.animateFloat(
        initialValue = 0.10f,
        targetValue = if (isRunning) 0.28f else 0.14f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "halo"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            GlassStatPill("رتبه", rankForXp(state.xp), "${state.xp.toFa()} XP", CalmSage, Modifier.weight(1f))
            GlassStatPill("انضباط", "${state.disciplineScore.toFa()}٪", "روز ${cycleDay.toFa()} از ۳۰", CalmTeal, Modifier.weight(1f))
            GlassStatPill("امروز", "${todayLog.minutes.toFa()} د", "${todayLog.violations.toFa()} تخلف", CalmSand, Modifier.weight(1f))
        }

        GlassCard(
            cornerRadius = 30.dp,
            accentBorder = if (isRunning) CalmSage else CardBorder,
            padding = 18.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(CalmBg.copy(alpha = 0.7f))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                TimerMode.entries.forEach { m ->
                    val sel = m == mode
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (sel) CalmSage.copy(alpha = 0.22f) else Color.Transparent)
                            .clickable { vm.selectTimerMode(m) }
                            .padding(vertical = 9.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            m.labelFa,
                            color = if (sel) CalmSage else TextMuted,
                            fontSize = 11.sp,
                            fontWeight = if (sel) FontWeight.Black else FontWeight.Medium,
                            maxLines = 1
                        )
                    }
                }
            }

            Spacer(Modifier.height(18.dp))

            val ringColors = when (mode) {
                TimerMode.IGNITION -> listOf(CalmSand, Color(0xFFE0A96D))
                TimerMode.POMODORO -> listOf(CalmSage, CalmTeal)
                TimerMode.KONKUR -> listOf(CalmTeal, CalmLavender)
                TimerMode.BREAK -> listOf(CalmLavender, CalmSage)
            }

            Box(
                modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(modifier = Modifier.size(226.dp), contentAlignment = Alignment.Center) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(ringColors.first().copy(alpha = haloAlpha), Color.Transparent)
                            ),
                            radius = size.minDimension * 0.56f
                        )
                        val cx = size.width / 2f
                        val cy = size.height / 2f
                        val outerR = size.minDimension * 0.43f
                        for (tick in 0 until 60) {
                            val angleRad = Math.toRadians(tick * 6.0 - 90.0)
                            val isMajor = tick % 5 == 0
                            val innerR = outerR - if (isMajor) 14f else 7f
                            drawLine(
                                color = if (isMajor) ringColors.first().copy(alpha = 0.55f) else Color(0x446B776C),
                                start = androidx.compose.ui.geometry.Offset(
                                    cx + (innerR * kotlin.math.cos(angleRad)).toFloat(),
                                    cy + (innerR * kotlin.math.sin(angleRad)).toFloat()
                                ),
                                end = androidx.compose.ui.geometry.Offset(
                                    cx + (outerR * kotlin.math.cos(angleRad)).toFloat(),
                                    cy + (outerR * kotlin.math.sin(angleRad)).toFloat()
                                ),
                                strokeWidth = if (isMajor) 3f else 1.5f
                            )
                        }
                        drawArc(
                            color = Color(0x336B776C),
                            startAngle = 0f,
                            sweepAngle = 360f,
                            useCenter = false,
                            style = Stroke(width = 20f, cap = StrokeCap.Round)
                        )
                        drawArc(
                            brush = Brush.sweepGradient(ringColors + ringColors.first()),
                            startAngle = -90f,
                            sweepAngle = 360f * progress,
                            useCenter = false,
                            style = Stroke(width = 22f, cap = StrokeCap.Round)
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(99.dp))
                                .background(if (isRunning) CalmSage.copy(alpha = 0.16f) else CalmBg)
                                .padding(horizontal = 10.dp, vertical = 3.dp)
                        ) {
                            Text(
                                if (isRunning) "🔒 تمرکز عمیق" else "آماده شروع",
                                color = if (isRunning) CalmSage else TextMuted,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(timeText, color = TextPrimary, fontSize = 48.sp, fontWeight = FontWeight.Black, letterSpacing = 2.sp)
                        Text(activeSubject.name, color = CalmTeal, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                state.subjects.forEach { sub ->
                    val sel = sub.id == state.activeSubjectId
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(99.dp))
                            .background(if (sel) Color(sub.colorHex).copy(alpha = 0.22f) else CalmBg.copy(alpha = 0.6f))
                            .border(1.dp, if (sel) Color(sub.colorHex) else CardBorder, RoundedCornerShape(99.dp))
                            .clickable { vm.setActiveSubject(sub.id) }
                            .padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(Color(sub.colorHex)))
                        Text(sub.name, color = if (sel) TextPrimary else TextMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            OutlinedTextField(
                value = microGoal,
                onValueChange = { vm.setMicroGoal(it) },
                placeholder = { Text("تعهد این جلسه (مثلاً: حل ۱۰ تست فصل ۱)", fontSize = 12.sp, color = TextMuted) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp)
            )

            Spacer(Modifier.height(12.dp))

            Button(
                onClick = { vm.onStartOrAbortClick() },
                modifier = Modifier.fillMaxWidth().height(54.dp),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                contentPadding = PaddingValues()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            if (isRunning && !mode.isBreak)
                                Brush.horizontalGradient(listOf(CalmCoral, Color(0xFFD96B6B)))
                            else
                                Brush.horizontalGradient(listOf(CalmSage, CalmTeal))
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = when {
                            isRunning && mode.isBreak -> "پایان استراحت ⏹"
                            isRunning -> "توقف / انصراف (دارای جریمه) ⛔"
                            else -> "قفل کردن تعهد و شروع تمرکز ▶"
                        },
                        color = Color(0xFF071310),
                        fontWeight = FontWeight.Black,
                        fontSize = 14.sp
                    )
                }
            }

            Spacer(Modifier.height(6.dp))

            TextButton(onClick = { vm.startTwoMinuteIgnition() }, modifier = Modifier.fillMaxWidth()) {
                Text("⚡ حسش نیست؟ فقط ۲ دقیقه استارت بزن!", color = CalmSand, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }
        }

        GlassCard(cornerRadius = 22.dp, padding = 14.dp) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("🛡️ رادار ضد خروج از برنامه", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Text("خروج وسط تایمر = نوتیف تیکه‌دار + جریمه XP", color = TextMuted, fontSize = 11.sp)
                }
                Switch(checked = state.focusGuardEnabled, onCheckedChange = { vm.toggleFocusGuard(it) })
            }

            Spacer(Modifier.height(12.dp))
            HorizontalDivider(color = CardBorder.copy(alpha = 0.6f))
            Spacer(Modifier.height(12.dp))

            val pct = ((todayLog.minutes * 100f) / state.dailyGoalMinutes.coerceAtLeast(1)).coerceIn(0f, 100f)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("🎯 هدف مطالعه امروز", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Text("${todayLog.minutes.toFa()} / ${state.dailyGoalMinutes.toFa()} د (${pct.toInt().toFa()}٪)", color = CalmSage, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }
            Spacer(Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { pct / 100f },
                modifier = Modifier.fillMaxWidth().height(9.dp).clip(RoundedCornerShape(99.dp)),
                color = CalmSage,
                trackColor = Color(0xFF1F323A)
            )
        }

        GlassCard(cornerRadius = 22.dp, padding = 14.dp) {
            Text("🕒 ریزساعت مطالعه امروز", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            Spacer(Modifier.height(8.dp))
            if (todaySessions.isEmpty()) {
                Text("هنوز جلسه‌ای امروز ثبت نشده. اولین جلسه رو با آرامش شروع کن 🌿", color = TextMuted, fontSize = 12.sp)
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    todaySessions.forEach { sess ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(CalmBg.copy(alpha = 0.7f))
                                .border(1.dp, CardBorder.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(sess.subjectName, color = CalmTeal, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                if (sess.microGoal.isNotBlank()) {
                                    Text(sess.microGoal, color = TextMuted, fontSize = 11.sp, maxLines = 1)
                                }
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text("${sess.startTime.toFaDigits()} تا ${sess.endTime.toFaDigits()}", color = CalmSage, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                Text("${sess.durationMinutes.toFa()} دقیقه", color = TextMuted, fontSize = 10.sp)
                            }
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(8.dp))
    }

    if (showAbort) {
        var typed by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { vm.dismissAbortDialog() },
            containerColor = CardBgSolid,
            title = { Text("⛔ واقعاً می‌خوای جا بزنی؟", color = CalmCoral, fontWeight = FontWeight.Black) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("برای انصراف، دقیقاً این جمله رو بنویس:", color = TextPrimary, fontSize = 12.sp)
                    Text(ABORT_PHRASE, color = CalmSand, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    OutlinedTextField(value = typed, onValueChange = { typed = it }, singleLine = true, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(
                    onClick = { vm.confirmStrictAbort() },
                    enabled = typed.trim() == ABORT_PHRASE,
                    colors = ButtonDefaults.buttonColors(containerColor = CalmCoral)
                ) { Text("تایید انصراف", color = Color(0xFF071310)) }
            },
            dismissButton = {
                Button(
                    onClick = { vm.dismissAbortDialog() },
                    colors = ButtonDefaults.buttonColors(containerColor = CalmSage)
                ) { Text("برمی‌گردم به درس 🌿", color = Color(0xFF071310)) }
            }
        )
    }

    if (showIgnitionDone) {
        AlertDialog(
            onDismissRequest = { vm.dismissIgnitionDialog() },
            containerColor = CardBgSolid,
            title = { Text("🌿 موتور روشن شد!", color = CalmSand, fontWeight = FontWeight.Black) },
            text = { Text("۲ دقیقه اول رو رد کردی! الان کدوم جلسه رو می‌زنی؟", color = TextPrimary) },
            confirmButton = {
                Button(onClick = { vm.continueFromIgnition(TimerMode.POMODORO) }) { Text("۲۵ دقیقه 🚀") }
            },
            dismissButton = {
                OutlinedButton(onClick = { vm.continueFromIgnition(TimerMode.KONKUR) }) { Text("۵۰ دقیقه ⚡") }
            }
        )
    }
}

@Composable
private fun GlassStatPill(title: String, value: String, sub: String, accent: Color, modifier: Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(CardBg)
            .border(1.dp, accent.copy(alpha = 0.28f), RoundedCornerShape(18.dp))
            .padding(vertical = 10.dp, horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(title, color = TextMuted, fontSize = 10.sp)
        Text(value, color = accent, fontWeight = FontWeight.Black, fontSize = 13.sp, maxLines = 1)
        Text(sub, color = TextMuted, fontSize = 10.sp, maxLines = 1)
    }
}

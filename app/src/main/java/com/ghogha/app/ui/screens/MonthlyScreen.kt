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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ghogha.app.data.DayLog
import com.ghogha.app.data.SarcasmEngine
import com.ghogha.app.data.toFa
import com.ghogha.app.ui.theme.*
import com.ghogha.app.viewmodel.GhoghaViewModel

@Composable
fun MonthlyScreen(vm: GhoghaViewModel) {
    val state by vm.state.collectAsState()
    val currentDay = vm.currentCycleDay()
    var dayA by remember { mutableIntStateOf((currentDay - 1).coerceAtLeast(1)) }
    var dayB by remember { mutableIntStateOf(currentDay) }
    var pickingForA by remember { mutableStateOf(true) }

    val logA = state.monthLogs[dayA] ?: DayLog(dayA, "")
    val logB = state.monthLogs[dayB] ?: DayLog(dayB, "")
    val totalMonthMins = state.monthLogs.values.sumOf { it.minutes }
    val activeDays = state.monthLogs.values.count { it.minutes > 0 }
    val totalViol = state.monthLogs.values.sumOf { it.violations }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Cycle Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(CardBg)
                .border(1.dp, NeonCyan.copy(alpha = 0.35f), RoundedCornerShape(18.dp))
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("دوره ۳۰ روزه (ماه ${state.cycleNumber.toFa()})", color = TextPrimary, fontWeight = FontWeight.Black, fontSize = 15.sp)
                Text("روز ${currentDay.toFa()} از ۳۰ • پس از ۳۰ روز خودکار ریست می‌شود", color = TextMuted, fontSize = 11.sp)
            }
            OutlinedButton(
                onClick = { vm.archiveAndStartNewMonth() },
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text("شروع ماه جدید 🔄", fontSize = 11.sp)
            }
        }

        // Monthly Summary Cards
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MiniStat("کل ماه", "${(totalMonthMins / 60).toFa()} ساعت", NeonEmerald, Modifier.weight(1f))
            MiniStat("روزهای فعال", "${activeDays.toFa()} روز", NeonCyan, Modifier.weight(1f))
            MiniStat("تخلفات ماه", totalViol.toFa(), NeonRose, Modifier.weight(1f))
        }

        // 30-Day Heatmap Grid (5 rows x 6 cols)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(CardBg)
                .border(1.dp, CardBorder, RoundedCornerShape(20.dp))
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("نقشه حرارتی ۳۰ روز ماه (برای مقایسه روی ۲ روز بزن)", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            Text(
                if (pickingForA) "در حال انتخاب روز اول مقایسه (روز ${dayA.toFa()})" else "در حال انتخاب روز دوم مقایسه (روز ${dayB.toFa()})",
                color = NeonAmber,
                fontSize = 11.sp
            )

            for (row in 0 until 5) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    for (col in 1..6) {
                        val dayIdx = row * 6 + col
                        val log = state.monthLogs[dayIdx]
                        val mins = log?.minutes ?: 0
                        val pct = mins.toFloat() / state.dailyGoalMinutes.coerceAtLeast(1)
                        val bg = when {
                            dayIdx > currentDay -> Color(0xFF0F172A)
                            mins == 0 -> NeonRose.copy(alpha = 0.16f)
                            pct >= 1f -> NeonEmerald.copy(alpha = 0.75f)
                            pct >= 0.5f -> NeonCyan.copy(alpha = 0.55f)
                            else -> NeonAmber.copy(alpha = 0.45f)
                        }
                        val isSelected = dayIdx == dayA || dayIdx == dayB
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(bg)
                                .border(
                                    width = if (isSelected) 2.dp else 1.dp,
                                    color = when {
                                        dayIdx == dayA -> NeonCyan
                                        dayIdx == dayB -> NeonAmber
                                        dayIdx == currentDay -> Color.White
                                        else -> Color.Transparent
                                    },
                                    shape = RoundedCornerShape(10.dp)
                                )
                                .clickable {
                                    if (pickingForA) {
                                        dayA = dayIdx
                                        pickingForA = false
                                    } else {
                                        dayB = dayIdx
                                        pickingForA = true
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(dayIdx.toFa(), color = TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                if (mins > 0) {
                                    Text("${mins.toFa()}د", color = Color.White, fontSize = 9.sp)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Day-to-Day Comparison Card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(CardBg)
                .border(1.dp, NeonAmber.copy(alpha = 0.4f), RoundedCornerShape(20.dp))
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("⚖️ مقایسه روز ${dayA.toFa()} با روز ${dayB.toFa()}", color = NeonAmber, fontWeight = FontWeight.Black, fontSize = 14.sp)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                CompareDayBox("روز ${dayA.toFa()}", logA, NeonCyan, Modifier.weight(1f))
                CompareDayBox("روز ${dayB.toFa()}", logB, NeonAmber, Modifier.weight(1f))
            }
            val verdict = SarcasmEngine.compareDaysVerdict(logA, logB)
            Text(
                "حکم فرمانده: $verdict",
                color = TextPrimary,
                fontSize = 12.sp,
                lineHeight = 19.sp,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(NeonRose.copy(alpha = 0.14f))
                    .padding(10.dp)
            )
        }

        // Archived Months
        if (state.archivedMonths.isNotEmpty()) {
            Text("🗂️ آرشیو ماه‌های گذشته", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            state.archivedMonths.forEach { arch ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(CardBg)
                        .border(1.dp, CardBorder, RoundedCornerShape(14.dp))
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("ماه ${arch.cycleNumber.toFa()}", color = NeonCyan, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text("${arch.startDate} تا ${arch.endDate}", color = TextMuted, fontSize = 11.sp)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("${(arch.totalMinutes / 60).toFa()} ساعت مطالعه", color = NeonEmerald, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        Text("${arch.activeDays.toFa()} روز فعال • ${arch.totalViolations.toFa()} تخلف", color = TextMuted, fontSize = 11.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun MiniStat(label: String, value: String, color: Color, modifier: Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(CardBg)
            .border(1.dp, color.copy(alpha = 0.3f), RoundedCornerShape(14.dp))
            .padding(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(label, color = TextMuted, fontSize = 11.sp)
        Text(value, color = color, fontWeight = FontWeight.Black, fontSize = 14.sp)
    }
}

@Composable
private fun CompareDayBox(title: String, log: DayLog, color: Color, modifier: Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(ObsidianBg)
            .border(1.dp, color.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(title, color = color, fontWeight = FontWeight.Black, fontSize = 13.sp)
        Text("مطالعه: ${log.minutes.toFa()} دقیقه", color = TextPrimary, fontSize = 12.sp)
        Text("جلسات: ${log.sessions.toFa()}", color = TextMuted, fontSize = 11.sp)
        Text("تخلفات: ${log.violations.toFa()}", color = NeonRose, fontSize = 11.sp)
    }
}

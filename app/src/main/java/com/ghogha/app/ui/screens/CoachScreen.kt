package com.ghogha.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ghogha.app.data.StrictnessLevel
import com.ghogha.app.ui.theme.*
import com.ghogha.app.viewmodel.GhoghaViewModel

@Composable
fun CoachScreen(vm: GhoghaViewModel, onJumpToFocus: () -> Unit) {
    val state by vm.state.collectAsState()
    var input by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            StrictnessLevel.entries.forEach { level ->
                FilterChip(
                    selected = state.strictness == level,
                    onClick = { vm.setStrictness(level) },
                    label = { Text(level.titleFa, fontSize = 11.sp) },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(state.chatHistory, key = { it.id }) { msg ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = if (msg.isCoach) Arrangement.Start else Arrangement.End
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth(0.88f)
                            .clip(RoundedCornerShape(18.dp))
                            .background(if (msg.isCoach) CardBg else CalmSage.copy(alpha = 0.16f))
                            .border(
                                1.dp,
                                if (msg.isCoach) CardBorder else CalmSage.copy(alpha = 0.4f),
                                RoundedCornerShape(18.dp)
                            )
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (msg.isCoach) {
                            Text("🫡 فرمانده غوغا:", color = CalmSand, fontSize = 11.sp, fontWeight = FontWeight.Black)
                        }
                        Text(msg.text, color = TextPrimary, fontSize = 13.sp, lineHeight = 20.sp)
                        if (msg.showIgnitionAction) {
                            Button(
                                onClick = {
                                    vm.startTwoMinuteIgnition()
                                    onJumpToFocus()
                                },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = CalmSage)
                            ) {
                                Text("شروع ۲ دقیقه‌ای همین الان ⚡", color = Color(0xFF0A1412), fontWeight = FontWeight.Black, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf("حوصله ندارم", "خسته‌ام", "از فردا جدی می‌خونم", "تمرکز ندارم", "تحلیل بی‌رحمانه عملکرد").forEach { excuse ->
                AssistChip(onClick = { vm.sendChatMessage(excuse) }, label = { Text(excuse, fontSize = 11.sp) })
            }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = input,
                onValueChange = { input = it },
                placeholder = { Text("بهانه‌ات رو بنویس...", fontSize = 12.sp) },
                singleLine = true,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(16.dp)
            )
            Button(
                onClick = {
                    if (input.isNotBlank()) {
                        vm.sendChatMessage(input)
                        input = ""
                    }
                },
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = CalmSage)
            ) {
                Text("ارسال", color = Color(0xFF0A1412), fontWeight = FontWeight.Black)
            }
        }
    }
}

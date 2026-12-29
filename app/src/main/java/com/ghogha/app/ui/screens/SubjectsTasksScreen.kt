package com.ghogha.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ghogha.app.data.toFa
import com.ghogha.app.ui.theme.*
import com.ghogha.app.viewmodel.GhoghaViewModel

@Composable
fun SubjectsTasksScreen(vm: GhoghaViewModel) {
    val state by vm.state.collectAsState()
    var newSubject by remember { mutableStateOf("") }
    var newTask by remember { mutableStateOf("") }
    val selectedSubId = state.activeSubjectId

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("✅ ریزتسک‌های روزانه (+۲۵ XP)", color = TextPrimary, fontWeight = FontWeight.Black, fontSize = 16.sp)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = newTask,
                onValueChange = { newTask = it },
                placeholder = { Text("مثلاً: حل ۱۵ تست فصل ۱...", fontSize = 12.sp) },
                singleLine = true,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(14.dp)
            )
            Button(
                onClick = {
                    if (newTask.isNotBlank()) {
                        vm.addTask(newTask, selectedSubId)
                        newTask = ""
                    }
                },
                shape = RoundedCornerShape(14.dp)
            ) { Text("افزودن") }
        }

        state.tasks.forEach { task ->
            val sub = state.subjects.firstOrNull { it.id == task.subjectId }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(CardBg)
                    .border(1.dp, CardBorder, RoundedCornerShape(14.dp))
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(checked = task.done, onCheckedChange = { vm.toggleTask(task.id) })
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        task.title,
                        color = if (task.done) TextMuted else TextPrimary,
                        textDecoration = if (task.done) TextDecoration.LineThrough else TextDecoration.None,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(sub?.name ?: "عمومی", color = TextMuted, fontSize = 11.sp)
                }
                IconButton(onClick = { vm.deleteTask(task.id) }) {
                    Icon(Icons.Default.Delete, contentDescription = "حذف", tint = CalmCoral)
                }
            }
        }

        HorizontalDivider(color = CardBorder)

        Text("📚 دروس کنکور ارشد", color = TextPrimary, fontWeight = FontWeight.Black, fontSize = 16.sp)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = newSubject,
                onValueChange = { newSubject = it },
                placeholder = { Text("نام درس جدید...", fontSize = 12.sp) },
                singleLine = true,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(14.dp)
            )
            Button(
                onClick = {
                    if (newSubject.isNotBlank()) {
                        val colors = listOf(0xFF5FA8D3, 0xFF52B788, 0xFFF3C677, 0xFFB39DDB, 0xFF81A1C1)
                        vm.addSubject(newSubject, colors.random())
                        newSubject = ""
                    }
                },
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = CalmTeal)
            ) { Text("+", color = Color(0xFF0A1412), fontWeight = FontWeight.Black) }
        }

        state.subjects.forEach { sub ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(CardBg)
                    .border(1.dp, CardBorder, RoundedCornerShape(14.dp))
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(modifier = Modifier.size(14.dp).clip(CircleShape).background(Color(sub.colorHex)))
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(sub.name, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Text("${sub.minutes.toFa()} دقیقه مطالعه ثبت‌شده", color = TextMuted, fontSize = 11.sp)
                }
                IconButton(onClick = { vm.deleteSubject(sub.id) }) {
                    Icon(Icons.Default.Delete, contentDescription = "حذف درس", tint = TextMuted)
                }
            }
        }
    }
}

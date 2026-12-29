package com.ghogha.app.ui.screens

import android.app.Activity
import android.content.Intent
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ghogha.app.alarm.AlarmRingingActivity
import com.ghogha.app.data.toFa
import com.ghogha.app.data.toFaDigits
import com.ghogha.app.ui.theme.*
import com.ghogha.app.viewmodel.GhoghaViewModel

@Composable
fun AlarmScreen(vm: GhoghaViewModel) {
    val state by vm.state.collectAsState()
    val context = LocalContext.current

    var hour by remember { mutableIntStateOf(7) }
    var minute by remember { mutableIntStateOf(0) }
    var label by remember { mutableStateOf("بیدارباش مطالعه") }
    var ringtoneUri by remember { mutableStateOf("") }
    var ringtoneName by remember { mutableStateOf("صدای زنگ پیش‌فرض گوشی") }

    val ringtonePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val uri: Uri? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                result.data?.getParcelableExtra(RingtoneManager.EXTRA_RINGTONE_PICKED_URI, Uri::class.java)
            } else {
                @Suppress("DEPRECATION")
                result.data?.getParcelableExtra(RingtoneManager.EXTRA_RINGTONE_PICKED_URI)
            }
            if (uri != null) {
                ringtoneUri = uri.toString()
                val title = RingtoneManager.getRingtone(context, uri)?.getTitle(context)
                ringtoneName = title ?: "صدای انتخاب‌شده"
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        GlassCard(cornerRadius = 28.dp, accentBorder = CalmSage.copy(alpha = 0.5f), padding = 18.dp) {
            Text("⏰ آلارم هوشمند ضدخواب", color = TextPrimary, fontWeight = FontWeight.Black, fontSize = 16.sp)
            Spacer(Modifier.height(4.dp))
            Text(
                "با ۴ پیام چت خاموش می‌شه؛ موقع چت صدا قطعه و اگه ۴۵ ثانیه جواب ندی دوباره زنگ می‌زنه!",
                color = TextMuted,
                fontSize = 11.sp,
                lineHeight = 18.sp
            )

            Spacer(Modifier.height(14.dp))

            val timePreview = "${hour.toString().padStart(2, '0')}:${minute.toString().padStart(2, '0')}".toFaDigits()
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(CalmBg.copy(alpha = 0.75f))
                    .border(1.dp, CalmSage.copy(alpha = 0.3f), RoundedCornerShape(22.dp))
                    .padding(vertical = 18.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(timePreview, color = CalmSage, fontWeight = FontWeight.Black, fontSize = 48.sp, letterSpacing = 4.sp)
            }

            Spacer(Modifier.height(12.dp))

            Text("ساعت: ${hour.toFa()}", color = CalmTeal, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Slider(value = hour.toFloat(), onValueChange = { hour = it.toInt() }, valueRange = 0f..23f)

            Text("دقیقه: ${minute.toFa()}", color = CalmSand, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Slider(value = minute.toFloat(), onValueChange = { minute = it.toInt() }, valueRange = 0f..59f)

            OutlinedTextField(
                value = label,
                onValueChange = { label = it },
                label = { Text("عنوان آلارم") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp)
            )

            Spacer(Modifier.height(10.dp))

            OutlinedButton(
                onClick = {
                    val intent = Intent(RingtoneManager.ACTION_RINGTONE_PICKER).apply {
                        putExtra(RingtoneManager.EXTRA_RINGTONE_TYPE, RingtoneManager.TYPE_ALARM)
                        putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_DEFAULT, true)
                        putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_SILENT, false)
                        putExtra(RingtoneManager.EXTRA_RINGTONE_TITLE, "انتخاب صدای زنگ آلارم")
                        if (ringtoneUri.isNotBlank()) {
                            putExtra(RingtoneManager.EXTRA_RINGTONE_EXISTING_URI, Uri.parse(ringtoneUri))
                        }
                    }
                    ringtonePickerLauncher.launch(intent)
                },
                modifier = Modifier.fillMaxWidth().height(46.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Default.MusicNote, contentDescription = null, tint = CalmSand)
                Spacer(Modifier.width(8.dp))
                Text("صدای زنگ: $ringtoneName", color = TextPrimary, fontSize = 12.sp, maxLines = 1)
            }

            Spacer(Modifier.height(12.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                Button(
                    onClick = { vm.addAlarm(hour, minute, label, ringtoneUri, ringtoneName) },
                    modifier = Modifier.weight(1f).height(50.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                    contentPadding = PaddingValues()
                ) {
                    Box(
                        modifier = Modifier.fillMaxSize().background(Brush.horizontalGradient(listOf(CalmSage, CalmTeal))),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("ثبت آلارم ⏰", color = Color(0xFF071310), fontWeight = FontWeight.Black)
                    }
                }
                OutlinedButton(
                    onClick = {
                        val testIntent = Intent(context, AlarmRingingActivity::class.java).apply {
                            putExtra("alarm_id", 999)
                            putExtra("alarm_label", "تست آلارم ($label)")
                            putExtra("ringtone_uri", ringtoneUri)
                            putExtra("start_service", true)
                        }
                        context.startActivity(testIntent)
                    },
                    modifier = Modifier.height(50.dp),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text("تست الان 🔔", color = CalmSand, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        Text("آلارم‌های تنظیم‌شده", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
        if (state.alarms.isEmpty()) {
            GlassCard(cornerRadius = 20.dp, padding = 14.dp) {
                Text("هنوز آلارمی ثبت نکردی.", color = TextMuted, fontSize = 12.sp)
            }
        } else {
            state.alarms.forEach { alarm ->
                val tStr = "${alarm.hour.toString().padStart(2, '0')}:${alarm.minute.toString().padStart(2, '0')}".toFaDigits()
                GlassCard(
                    cornerRadius = 22.dp,
                    accentBorder = if (alarm.enabled) CalmSage else CardBorder,
                    padding = 14.dp
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(tStr, color = TextPrimary, fontWeight = FontWeight.Black, fontSize = 26.sp)
                            Text(alarm.label, color = CalmTeal, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            Text("🎵 ${alarm.ringtoneName}", color = TextMuted, fontSize = 11.sp, maxLines = 1)
                        }
                        Switch(checked = alarm.enabled, onCheckedChange = { vm.toggleAlarm(alarm.id, it) })
                        IconButton(onClick = { vm.deleteAlarm(alarm.id) }) {
                            Icon(Icons.Default.Delete, contentDescription = "حذف", tint = CalmCoral)
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(8.dp))
    }
}

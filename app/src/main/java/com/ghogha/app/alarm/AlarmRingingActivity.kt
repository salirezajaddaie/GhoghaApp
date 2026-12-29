package com.ghogha.app.alarm

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.ghogha.app.data.SarcasmEngine
import com.ghogha.app.data.StorageManager
import com.ghogha.app.data.toFa
import com.ghogha.app.ui.theme.*
import kotlinx.coroutines.delay

class AlarmRingingActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
        }
        @Suppress("DEPRECATION")
        window.addFlags(
            WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON or
                WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON or
                WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED
        )

        val alarmId = intent.getIntExtra("alarm_id", 100)
        val label = intent.getStringExtra("alarm_label") ?: "بیدارباش مطالعه"
        val ringtoneUri = intent.getStringExtra("ringtone_uri") ?: ""
        val state = StorageManager(this).loadState()

        if (intent.getBooleanExtra("start_service", false)) {
            val svc = Intent(this, AlarmForegroundService::class.java).apply {
                action = AlarmForegroundService.ACTION_START
                putExtra("alarm_id", alarmId)
                putExtra("alarm_label", label)
                putExtra("ringtone_uri", ringtoneUri)
            }
            ContextCompat.startForegroundService(this, svc)
        }

        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                GhoghaTheme(preset = state.themePreset) {
                    AlarmChatScreen(
                        label = label,
                        userName = state.userName,
                        onPauseSound = { sendServiceAction(AlarmForegroundService.ACTION_PAUSE) },
                        onResumeSound = { sendServiceAction(AlarmForegroundService.ACTION_RESUME) },
                        onAlarmDismissed = {
                            sendServiceAction(AlarmForegroundService.ACTION_STOP)
                            finish()
                        }
                    )
                }
            }
        }
    }

    private fun sendServiceAction(action: String) {
        val intent = Intent(this, AlarmForegroundService::class.java).apply { this.action = action }
        startService(intent)
    }
}

private data class WakeMsg(val isCoach: Boolean, val text: String)

@Composable
private fun AlarmChatScreen(
    label: String,
    userName: String,
    onPauseSound: () -> Unit,
    onResumeSound: () -> Unit,
    onAlarmDismissed: () -> Unit
) {
    BackHandler(enabled = true) {}

    val questions = remember { SarcasmEngine.alarmWakeupQuestions(userName) }
    var isRinging by remember { mutableStateOf(true) }
    var userMsgCount by remember { mutableIntStateOf(0) }
    var inactivitySeconds by remember { mutableIntStateOf(45) }
    var inputText by remember { mutableStateOf("") }
    var messages by remember { mutableStateOf(listOf(WakeMsg(true, questions[0]))) }

    LaunchedEffect(isRinging, userMsgCount) {
        if (!isRinging && userMsgCount < 4) {
            inactivitySeconds = 45
            while (inactivitySeconds > 0 && !isRinging && userMsgCount < 4) {
                delay(1000)
                inactivitySeconds--
            }
            if (inactivitySeconds == 0 && !isRinging && userMsgCount < 4) {
                isRinging = true
                onResumeSound()
                messages = messages + WakeMsg(
                    true,
                    "🚨 الو؟ دوباره خوابت برد؟! چون ۴۵ ثانیه جواب ندادی آلارم رو دوباره روشن کردم! پاشو!"
                )
            }
        }
    }

    AuroraBackground {
        Column(
            modifier = Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            GlassCard(
                cornerRadius = 22.dp,
                accentBorder = if (isRinging) CalmCoral else CalmSage,
                padding = 16.dp
            ) {
                Text(
                    if (isRinging) "⏰ آلارم در حال زنگ زدن!" else "💬 چت بیدارباش (صدا موقتاً قطع است)",
                    color = if (isRinging) CalmCoral else CalmSage,
                    fontWeight = FontWeight.Black,
                    fontSize = 16.sp
                )
                Spacer(Modifier.height(4.dp))
                Text(label, color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(6.dp))
                Text(
                    if (isRinging) "برای قطع موقت صدا و شروع چت ۴ پیامی، دکمه زیر را بزن"
                    else "پیام ${userMsgCount.toFa()} از ۴ • اگر تا ${inactivitySeconds.toFa()} ثانیه جواب ندی دوباره زنگ می‌زنه!",
                    color = TextMuted,
                    fontSize = 12.sp
                )
            }

            if (isRinging) {
                Spacer(Modifier.weight(1f))
                Button(
                    onClick = {
                        isRinging = false
                        inactivitySeconds = 45
                        onPauseSound()
                    },
                    modifier = Modifier.fillMaxWidth().height(60.dp),
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = CalmSage)
                ) {
                    Text(
                        "بیدار شدم! قطع موقت صدا و شروع چت ☀️",
                        color = LocalGhoghaColors.current.onPrimary,
                        fontWeight = FontWeight.Black,
                        fontSize = 15.sp
                    )
                }
                Spacer(Modifier.weight(1f))
            } else {
                LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(messages) { msg ->
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = if (msg.isCoach) Arrangement.Start else Arrangement.End) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(0.86f)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(if (msg.isCoach) CardBg else CalmSage.copy(alpha = 0.22f))
                                    .border(1.dp, if (msg.isCoach) CardBorder else CalmSage.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                                    .padding(12.dp)
                            ) { Text(msg.text, color = TextPrimary, fontSize = 13.sp, lineHeight = 20.sp) }
                        }
                    }
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = inputText,
                        onValueChange = { inputText = it; inactivitySeconds = 45 },
                        placeholder = { Text("پاسخت رو بنویس...", fontSize = 12.sp) },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(16.dp)
                    )
                    Button(
                        onClick = {
                            val clean = inputText.trim()
                            if (clean.length < 2) return@Button
                            inputText = ""
                            inactivitySeconds = 45
                            val nextCount = userMsgCount + 1
                            messages = messages + WakeMsg(false, clean)
                            userMsgCount = nextCount
                            if (nextCount >= 4) onAlarmDismissed()
                            else messages = messages + WakeMsg(true, questions[nextCount])
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = CalmSage)
                    ) { Text("ارسال", color = LocalGhoghaColors.current.onPrimary, fontWeight = FontWeight.Black) }
                }
            }
        }
    }
}

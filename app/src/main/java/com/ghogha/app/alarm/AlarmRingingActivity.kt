package com.ghogha.app.alarm

import android.app.NotificationManager
import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.net.Uri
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ghogha.app.data.SarcasmEngine
import com.ghogha.app.data.StorageManager
import com.ghogha.app.data.toFa
import com.ghogha.app.ui.theme.*
import kotlinx.coroutines.delay

class AlarmRingingActivity : ComponentActivity() {
    private var mediaPlayer: MediaPlayer? = null
    private var ringtoneUriStr: String = ""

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
        ringtoneUriStr = intent.getStringExtra("ringtone_uri") ?: ""

        val userName = StorageManager(this).loadState().userName
        startAlarmSound()

        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                GhoghaTheme {
                    AlarmChatScreen(
                        label = label,
                        userName = userName,
                        onPauseSound = { pauseAlarmSound() },
                        onResumeSound = { resumeAlarmSound() },
                        onAlarmDismissed = {
                            stopAndReleaseSound()
                            val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                            nm.cancel(9000 + alarmId)
                            finish()
                        }
                    )
                }
            }
        }
    }

    private fun startAlarmSound() {
        try {
            stopAndReleaseSound()
            val uri = if (ringtoneUriStr.isNotBlank()) {
                Uri.parse(ringtoneUriStr)
            } else {
                RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
                    ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)
            }
            mediaPlayer = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ALARM)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                setDataSource(this@AlarmRingingActivity, uri)
                isLooping = true
                prepare()
                start()
            }
        } catch (_: Exception) {
            // Fallback to default alarm if custom URI failed
            try {
                val fallback = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
                mediaPlayer = MediaPlayer().apply {
                    setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_ALARM)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build()
                    )
                    setDataSource(this@AlarmRingingActivity, fallback)
                    isLooping = true
                    prepare()
                    start()
                }
            } catch (_: Exception) {
            }
        }
    }

    private fun pauseAlarmSound() {
        try {
            if (mediaPlayer?.isPlaying == true) {
                mediaPlayer?.pause()
            }
        } catch (_: Exception) {
        }
    }

    private fun resumeAlarmSound() {
        try {
            if (mediaPlayer == null) {
                startAlarmSound()
            } else if (mediaPlayer?.isPlaying == false) {
                mediaPlayer?.start()
            }
        } catch (_: Exception) {
        }
    }

    private fun stopAndReleaseSound() {
        try {
            mediaPlayer?.stop()
            mediaPlayer?.release()
        } catch (_: Exception) {
        }
        mediaPlayer = null
    }

    override fun onDestroy() {
        super.onDestroy()
        stopAndReleaseSound()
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
    // Disable back button until 4 messages are completed
    BackHandler(enabled = true) {}

    val questions = remember { SarcasmEngine.alarmWakeupQuestions(userName) }
    var isRinging by remember { mutableStateOf(true) }
    var userMsgCount by remember { mutableIntStateOf(0) }
    var inactivitySeconds by remember { mutableIntStateOf(45) }
    var inputText by remember { mutableStateOf("") }
    var messages by remember {
        mutableStateOf(listOf(WakeMsg(true, questions[0])))
    }

    // Monitor inactivity while chatting: if user falls back asleep (45s), ring again!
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
                    "🚨 الو؟ دوباره خوابت برد؟! چون ۴۵ ثانیه جواب ندادی آلارم رو دوباره روشن کردم! پاشو ادامه چت رو بده!"
                )
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CalmBg)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Header
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(if (isRinging) CalmCoral.copy(alpha = 0.2f) else CardBg)
                .border(
                    1.dp,
                    if (isRinging) CalmCoral else CalmSage.copy(alpha = 0.5f),
                    RoundedCornerShape(20.dp)
                )
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                if (isRinging) "⏰ آلارم در حال زنگ زدن!" else "💬 حالت چت بیدارباش (صدا قطع است)",
                color = if (isRinging) CalmCoral else CalmSage,
                fontWeight = FontWeight.Black,
                fontSize = 16.sp
            )
            Spacer(Modifier.height(4.dp))
            Text(label, color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(6.dp))
            Text(
                if (isRinging) {
                    "برای قطع موقت صدا و شروع چت ۴ پیامی، دکمه زیر را بزن"
                } else {
                    "پیام ${userMsgCount.toFa()} از ۴ تکمیل شده • اگر تا ${inactivitySeconds.toFa()} ثانیه جواب ندی دوباره زنگ می‌زنه!"
                },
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
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(containerColor = CalmSage)
            ) {
                Text(
                    "بیدار شدم! قطع موقت صدا و شروع چت ☀️",
                    color = Color(0xFF0A1412),
                    fontWeight = FontWeight.Black,
                    fontSize = 15.sp
                )
            }
            Spacer(Modifier.weight(1f))
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(messages) { msg ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = if (msg.isCoach) Arrangement.Start else Arrangement.End
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.86f)
                                .clip(RoundedCornerShape(16.dp))
                                .background(if (msg.isCoach) CardBg else CalmSage.copy(alpha = 0.22f))
                                .border(
                                    1.dp,
                                    if (msg.isCoach) CardBorder else CalmSage.copy(alpha = 0.5f),
                                    RoundedCornerShape(16.dp)
                                )
                                .padding(12.dp)
                        ) {
                            Text(msg.text, color = TextPrimary, fontSize = 13.sp, lineHeight = 20.sp)
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = inputText,
                    onValueChange = {
                        inputText = it
                        inactivitySeconds = 45 // Reset timer while actively typing
                    },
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
                        if (nextCount >= 4) {
                            onAlarmDismissed()
                        } else {
                            messages = messages + WakeMsg(true, questions[nextCount])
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
}

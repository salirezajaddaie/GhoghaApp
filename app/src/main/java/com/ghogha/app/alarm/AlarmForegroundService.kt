package com.ghogha.app.alarm

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import android.os.IBinder
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.core.app.NotificationCompat
import com.ghogha.app.R

class AlarmForegroundService : Service() {

    companion object {
        const val ACTION_START = "com.ghogha.app.alarm.START"
        const val ACTION_PAUSE = "com.ghogha.app.alarm.PAUSE"
        const val ACTION_RESUME = "com.ghogha.app.alarm.RESUME"
        const val ACTION_STOP = "com.ghogha.app.alarm.STOP"
        private const val CHANNEL_ID = "ghogha_alarm_fg_channel"
        private const val NOTIF_ID = 9501
    }

    private var mediaPlayer: MediaPlayer? = null
    private var vibrator: Vibrator? = null
    private var currentRingtoneUri: String = ""

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_PAUSE -> {
                pauseSoundAndVibration()
                return START_STICKY
            }
            ACTION_RESUME -> {
                resumeSoundAndVibration()
                return START_STICKY
            }
            ACTION_STOP -> {
                stopSoundAndVibration()
                stopForeground(STOP_FOREGROUND_REMOVE)
                stopSelf()
                return START_NOT_STICKY
            }
            else -> {
                val alarmId = intent?.getIntExtra("alarm_id", 100) ?: 100
                val label = intent?.getStringExtra("alarm_label") ?: "بیدارباش مطالعه"
                currentRingtoneUri = intent?.getStringExtra("ringtone_uri") ?: ""

                createChannel()
                val activityIntent = Intent(this, AlarmRingingActivity::class.java).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                    putExtra("alarm_id", alarmId)
                    putExtra("alarm_label", label)
                    putExtra("ringtone_uri", currentRingtoneUri)
                }
                val fullScreenPi = PendingIntent.getActivity(
                    this, alarmId, activityIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )

                val notif = NotificationCompat.Builder(this, CHANNEL_ID)
                    .setSmallIcon(R.drawable.ic_launcher_foreground)
                    .setContentTitle("⏰ $label")
                    .setContentText("بیدار شو! برای خاموش کردن آلارم روی این پیام بزن و ۴ پیام چت کن")
                    .setPriority(NotificationCompat.PRIORITY_MAX)
                    .setCategory(NotificationCompat.CATEGORY_ALARM)
                    .setOngoing(true)
                    .setFullScreenIntent(fullScreenPi, true)
                    .setContentIntent(fullScreenPi)
                    .build()

                startForeground(NOTIF_ID, notif)
                startSoundAndVibration()

                try {
                    startActivity(activityIntent)
                } catch (_: Exception) {
                }
                return START_STICKY
            }
        }
    }

    private fun createChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val ch = NotificationChannel(
                CHANNEL_ID,
                "آلارم بیدارباش غوغا",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "پخش صدای آلارم بیدارباش"
                setSound(null, null)
            }
            val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            nm.createNotificationChannel(ch)
        }
    }

    private fun ensureAlarmVolumeAudible() {
        try {
            val am = getSystemService(Context.AUDIO_SERVICE) as AudioManager
            val maxVol = am.getStreamMaxVolume(AudioManager.STREAM_ALARM)
            val curVol = am.getStreamVolume(AudioManager.STREAM_ALARM)
            if (curVol < maxVol / 2) {
                am.setStreamVolume(AudioManager.STREAM_ALARM, (maxVol * 0.8f).toInt().coerceAtLeast(1), 0)
            }
        } catch (_: Exception) {
        }
    }

    private fun startSoundAndVibration() {
        stopSoundAndVibration()
        ensureAlarmVolumeAudible()

        val uri = if (currentRingtoneUri.isNotBlank()) {
            Uri.parse(currentRingtoneUri)
        } else {
            RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
                ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)
                ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
        }

        try {
            mediaPlayer = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ALARM)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                setDataSource(this@AlarmForegroundService, uri)
                isLooping = true
                prepare()
                start()
            }
        } catch (_: Exception) {
            try {
                val fallback = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
                mediaPlayer = MediaPlayer().apply {
                    setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_ALARM)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build()
                    )
                    setDataSource(this@AlarmForegroundService, fallback)
                    isLooping = true
                    prepare()
                    start()
                }
            } catch (_: Exception) {
            }
        }

        startVibration()
    }

    private fun startVibration() {
        try {
            vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vm = getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
                vm.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
            }
            val pattern = longArrayOf(0, 600, 400)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator?.vibrate(VibrationEffect.createWaveform(pattern, 0))
            } else {
                @Suppress("DEPRECATION")
                vibrator?.vibrate(pattern, 0)
            }
        } catch (_: Exception) {
        }
    }

    private fun pauseSoundAndVibration() {
        try {
            if (mediaPlayer?.isPlaying == true) mediaPlayer?.pause()
            vibrator?.cancel()
        } catch (_: Exception) {
        }
    }

    private fun resumeSoundAndVibration() {
        try {
            ensureAlarmVolumeAudible()
            if (mediaPlayer == null) startSoundAndVibration()
            else {
                if (mediaPlayer?.isPlaying == false) mediaPlayer?.start()
                startVibration()
            }
        } catch (_: Exception) {
        }
    }

    private fun stopSoundAndVibration() {
        try {
            mediaPlayer?.stop()
            mediaPlayer?.release()
        } catch (_: Exception) {
        }
        mediaPlayer = null
        try {
            vibrator?.cancel()
        } catch (_: Exception) {
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        stopSoundAndVibration()
    }
}

package com.ghogha.app.data

import java.time.LocalDate
import java.time.format.DateTimeFormatter

enum class StrictnessLevel(
    val key: String,
    val titleFa: String,
    val subtitleFa: String,
    val penaltyMultiplier: Double
) {
    SARCASTIC("sarcastic", "تیکه‌دار و کنایه‌زن", "با طعنه و تیکه مچ تنبلی رو می‌گیره", 1.0),
    BOOTCAMP("bootcamp", "پادگانی", "دستوری، خشک و بدون پذیرش بهانه", 1.5),
    RUTHLESS("ruthless", "بی‌رحم 🔥", "جریمه ۲ برابری و تیکه‌های سنگین", 2.0);

    companion object {
        fun fromKey(k: String): StrictnessLevel =
            entries.firstOrNull { it.key == k } ?: BOOTCAMP
    }
}

enum class TimerMode(
    val key: String,
    val labelFa: String,
    val minutes: Int,
    val isBreak: Boolean
) {
    IGNITION("ignition", "۲ دقیقه", 2, false),
    POMODORO("pomodoro", "۲۵ دقیقه", 25, false),
    KONKUR("konkur", "۵۰ دقیقه", 50, false),
    BREAK("break", "استراحت", 5, true)
}

data class SubjectItem(
    val id: String,
    val name: String,
    val colorHex: Long,
    val minutes: Int = 0
)

data class TaskItem(
    val id: String,
    val title: String,
    val subjectId: String,
    val done: Boolean = false
)

data class StudySessionLog(
    val id: String,
    val dayIndex: Int,
    val dateIso: String,
    val subjectId: String,
    val subjectName: String,
    val startTime: String, // HH:mm
    val endTime: String,   // HH:mm
    val durationMinutes: Int,
    val microGoal: String = ""
)

data class AlarmItem(
    val id: Int,
    val hour: Int,
    val minute: Int,
    val label: String = "بیدارباش مطالعه",
    val enabled: Boolean = true,
    val ringtoneUri: String = "",
    val ringtoneName: String = "صدای زنگ پیش‌فرض گوشی"
)

data class DayLog(
    val dayIndex: Int,
    val dateIso: String,
    val minutes: Int = 0,
    val sessions: Int = 0,
    val violations: Int = 0
)

data class ArchivedMonth(
    val cycleNumber: Int,
    val startDate: String,
    val endDate: String,
    val totalMinutes: Int,
    val activeDays: Int,
    val totalViolations: Int,
    val bestDayMinutes: Int
)

data class ChatMessage(
    val id: String,
    val isCoach: Boolean,
    val text: String,
    val showIgnitionAction: Boolean = false
)

data class NotificationPrefs(
    val enabled: Boolean = true,
    val wakeHour: Int = 8,
    val sleepHour: Int = 23,
    val intervalHours: Int = 2,
    val fixedHours: List<Int> = listOf(9, 13, 18, 21),
    val tauntOnZeroStudy: Boolean = true,
    val tauntOnLeaveApp: Boolean = true
)

data class AppState(
    val onboardingCompleted: Boolean = false,
    val userName: String = "سرباز",
    val xp: Int = 0,
    val disciplineScore: Int = 70,
    val strictness: StrictnessLevel = StrictnessLevel.BOOTCAMP,
    val focusGuardEnabled: Boolean = true,
    val dailyGoalMinutes: Int = 240,
    val cycleNumber: Int = 1,
    val cycleStartDate: String = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE),
    val activeSubjectId: String = "sub-1",
    val subjects: List<SubjectItem> = defaultSubjects(),
    val tasks: List<TaskItem> = defaultTasks(),
    val monthLogs: Map<Int, DayLog> = emptyMap(),
    val sessionLogs: List<StudySessionLog> = emptyList(),
    val alarms: List<AlarmItem> = emptyList(),
    val archivedMonths: List<ArchivedMonth> = emptyList(),
    val chatHistory: List<ChatMessage> = defaultChat(),
    val notificationPrefs: NotificationPrefs = NotificationPrefs()
)

fun defaultSubjects(): List<SubjectItem> = listOf(
    SubjectItem("sub-1", "ریاضی و مبانی", 0xFF5FA8D3, 0),
    SubjectItem("sub-2", "زبان تخصصی", 0xFF81A1C1, 0),
    SubjectItem("sub-3", "درس تخصصی ۱", 0xFF52B788, 0),
    SubjectItem("sub-4", "درس تخصصی ۲", 0xFFF3C677, 0),
    SubjectItem("sub-5", "مرور و تست‌زنی", 0xFFB39DDB, 0)
)

fun defaultTasks(): List<TaskItem> = listOf(
    TaskItem("t-1", "حل ۱۰ تست زمان‌دار از فصل اول", "sub-1", false),
    TaskItem("t-2", "مرور ۲۰ لغت پرتکرار زبان تخصصی", "sub-2", false),
    TaskItem("t-3", "خلاصه‌نویسی یک مبحث از درس تخصصی ۱", "sub-3", false)
)

fun defaultChat(): List<ChatMessage> = listOf(
    ChatMessage(
        id = "init-1",
        isCoach = true,
        text = "سلام! من «فرمانده غوغا» هستم. قراره ۳۰ روز زیر ذره‌بین من باشی، ساعت دقیق مطالعه‌ات ثبت بشه و حتی با آلارم ۴ پیامی بیدارت کنم! یا بهانه بیار تا خردش کنم، یا همین الان ۲ دقیقه شروع کن.",
        showIgnitionAction = true
    )
)

fun Int.toFa(): String {
    val fa = charArrayOf('۰', '۱', '۲', '۳', '۴', '۵', '۶', '۷', '۸', '۹')
    return this.toString().map { c -> if (c in '0'..'9') fa[c - '0'] else c }.joinToString("")
}

fun String.toFaDigits(): String {
    val fa = charArrayOf('۰', '۱', '۲', '۳', '۴', '۵', '۶', '۷', '۸', '۹')
    return this.map { c -> if (c in '0'..'9') fa[c - '0'] else c }.joinToString("")
}

fun rankForXp(xp: Int): String = when {
    xp >= 2500 -> "فرمانده غوغا"
    xp >= 1200 -> "توفان ارشد"
    xp >= 500 -> "جنگجوی منظم"
    xp >= 150 -> "تازه‌کار بیدار"
    else -> "سرباز تنبل"
}

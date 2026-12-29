package com.ghogha.app.data

import java.time.LocalDate
import java.time.format.DateTimeFormatter

enum class AppLanguage(val key: String, val label: String) {
    FA("fa", "فارسی"),
    EN("en", "English");

    companion object {
        fun fromKey(k: String): AppLanguage = entries.firstOrNull { it.key == k } ?: FA
    }
}

enum class AppThemePreset(
    val key: String,
    val titleFa: String,
    val titleEn: String,
    val isDark: Boolean
) {
    MATCHA_OATMEAL("matcha_oatmeal", "۱. سبز ماچا و بژ گرم (پیش‌فرض)", "1. Matcha & Warm Oatmeal", false),
    SAGE_CREAM("sage_cream", "۲. سبز مریم‌گلی و کرم روشن", "2. Soft Sage & Cream", false),
    CELADON_SKY("celadon_sky", "۳. سبز یشمی و آبی آسمانی", "3. Celadon Jade & Sky", false),
    OLIVE_LINEN("olive_linen", "۴. سبز زیتونی و کتان طلایی", "4. Olive & Warm Linen", false),
    MINT_EUCALYPTUS("mint_eucalyptus", "۵. سبز نعنایی و سفید روشن", "5. Fresh Mint & White", false),
    SUNSET_SAND("sunset_sand", "۶. شنی گرم و هلویی آرام", "6. Warm Sand & Peach", false),
    FOREST_EMERALD("forest_emerald", "۷. سبز جنگلی زمردی (شب)", "7. Deep Forest Emerald", true),
    AURORA_MIDNIGHT("aurora_midnight", "۸. شفق شبانه آرام (شب)", "8. Aurora Midnight", true);

    companion object {
        fun fromKey(k: String): AppThemePreset = entries.firstOrNull { it.key == k } ?: MATCHA_OATMEAL
    }
}

enum class StrictnessLevel(
    val key: String,
    val titleFa: String,
    val titleEn: String,
    val subtitleFa: String,
    val penaltyMultiplier: Double
) {
    SARCASTIC("sarcastic", "تیکه‌دار و کنایه‌زن", "Sarcastic", "با طعنه و تیکه مچ تنبلی رو می‌گیره", 1.0),
    BOOTCAMP("bootcamp", "پادگانی", "Bootcamp", "دستوری، خشک و بدون پذیرش بهانه", 1.5),
    RUTHLESS("ruthless", "بی‌رحم 🔥", "Ruthless 🔥", "جریمه ۲ برابری و تیکه‌های سنگین", 2.0);

    companion object {
        fun fromKey(k: String): StrictnessLevel = entries.firstOrNull { it.key == k } ?: BOOTCAMP
    }
}

enum class TimerMode(
    val key: String,
    val labelFa: String,
    val labelEn: String,
    val minutes: Int,
    val isBreak: Boolean
) {
    IGNITION("ignition", "۲ دقیقه", "2 min", 2, false),
    POMODORO("pomodoro", "۲۵ دقیقه", "25 min", 25, false),
    KONKUR("konkur", "۵۰ دقیقه", "50 min", 50, false),
    BREAK("break", "استراحت", "Break", 5, true)
}

enum class PrayerCity(
    val key: String,
    val titleFa: String,
    val titleEn: String,
    val lat: Double,
    val lng: Double
) {
    QOM("qom", "قم", "Qom", 34.6416, 50.8746),
    TEHRAN("tehran", "تهران", "Tehran", 35.6892, 51.3890),
    TABRIZ("tabriz", "تبریز", "Tabriz", 38.0962, 46.2738);

    companion object {
        fun fromKey(k: String): PrayerCity = entries.firstOrNull { it.key == k } ?: TEHRAN
    }
}

data class PrayerSettings(
    val city: PrayerCity = PrayerCity.TEHRAN,
    val notifyFajr: Boolean = true,
    val notifyDhuhr: Boolean = true,
    val notifyMaghrib: Boolean = true,
    val playAdhanAudio: Boolean = true,
    val adhanUri: String = "",
    val adhanName: String = "صدای اذان محمود آقاتی (فایل صوتی را انتخاب کنید)"
)

data class WorkSchedule(
    val enabled: Boolean = true,
    val startHour: Int = 8,
    val endHour: Int = 16,
    val muteTauntsDuringWork: Boolean = true
)

data class PersonalReminder(
    val id: Int,
    val title: String,
    val hour: Int,
    val minute: Int,
    val done: Boolean = false
)

data class KonkurProfile(
    val examDateIso: String = "2027-05-07",
    val langPct: Int = 45,
    val mathPct: Int = 55,
    val spec1Pct: Int = 60,
    val spec2Pct: Int = 55,
    val gpa: Double = 17.5,
    val plannedDailyHours: Double = 4.0
)

data class SubjectItem(
    val id: String,
    val name: String,
    val colorHex: Long,
    val minutes: Int = 0,
    val coefficient: Int = 2 // Konkur coefficient (1..4)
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
    val startTime: String,
    val endTime: String,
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
    val language: AppLanguage = AppLanguage.FA,
    val themePreset: AppThemePreset = AppThemePreset.MATCHA_OATMEAL,
    val userName: String = "سرباز",
    val xp: Int = 0,
    val disciplineScore: Int = 0,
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
    val notificationPrefs: NotificationPrefs = NotificationPrefs(),
    val konkurProfile: KonkurProfile = KonkurProfile(),
    val workSchedule: WorkSchedule = WorkSchedule(),
    val personalReminders: List<PersonalReminder> = emptyList(),
    val prayerSettings: PrayerSettings = PrayerSettings(),
    val geminiApiKey: String = ""
)

fun defaultSubjects(): List<SubjectItem> = listOf(
    SubjectItem("sub-1", "ریاضی و مبانی", 0xFF5A7D5A, 0, 2),
    SubjectItem("sub-2", "زبان تخصصی", 0xFF6B8E78, 0, 2),
    SubjectItem("sub-3", "درس تخصصی ۱", 0xFF4A6B4A, 0, 4),
    SubjectItem("sub-4", "درس تخصصی ۲", 0xFFC27D5E, 0, 4),
    SubjectItem("sub-5", "مرور و تست‌زنی", 0xFF8A7968, 0, 1)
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
        text = "سلام! من «فرمانده غوغا» هستم. هم حواسم به درس، کار، کنکور و نمازت هست، هم هر سوالی درباره کار با برنامه داشتی کافیه بنویسی «راهنما» تا کامل توضیح بدم!",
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

fun Int.fmtNum(lang: AppLanguage): String = if (lang == AppLanguage.FA) this.toFa() else this.toString()
fun String.fmtDigits(lang: AppLanguage): String = if (lang == AppLanguage.FA) this.toFaDigits() else this

fun rankForXp(xp: Int, lang: AppLanguage = AppLanguage.FA): String = if (lang == AppLanguage.FA) {
    when {
        xp >= 2500 -> "فرمانده غوغا"
        xp >= 1200 -> "توفان ارشد"
        xp >= 500 -> "جنگجوی منظم"
        xp >= 150 -> "تازه‌کار بیدار"
        else -> "سرباز تنبل"
    }
} else {
    when {
        xp >= 2500 -> "Commander"
        xp >= 1200 -> "Storm Master"
        xp >= 500 -> "Disciplined"
        xp >= 150 -> "Awakened"
        else -> "Recruit"
    }
}

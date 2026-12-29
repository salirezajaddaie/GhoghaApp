package com.ghogha.app.data

import kotlin.math.roundToInt

data class TehranRealityReport(
    val daysRemaining: Long,
    val totalLoggedHours: Double,
    val actualDailyAvgHours: Double,
    val activeDaysCount: Int,
    val disciplineScore: Int,
    val totalViolations: Int,
    val realisticRankMin: Int,
    val realisticRankMax: Int,
    val tehranChancePct: Int,
    val verdictTitle: String,
    val brutalTruth: String,
    val requiredDailyHoursForTehran: Double,
    val universityStatusList: List<Pair<String, String>>
)

object TehranRealityEngine {

    fun evaluate(
        state: AppState,
        currentCycleDay: Int
    ): TehranRealityReport {
        val daysLeft = RankPredictorEngine.daysUntilExam(state.konkurProfile.examDateIso)
        val totalMins = state.monthLogs.values.sumOf { it.minutes }
        val totalHours = totalMins / 60.0
        val activeDays = state.monthLogs.values.count { it.minutes > 0 }
        val totalViolations = state.monthLogs.values.sumOf { it.violations }
        val elapsedDays = currentCycleDay.coerceAtLeast(1)
        val actualDailyAvg = totalHours / elapsedDays.toDouble()
        val disc = state.disciplineScore

        val neededTotalHours = 480.0
        val remainingNeeded = (neededTotalHours - totalHours).coerceAtLeast(60.0)
        val reqDaily = (remainingNeeded / daysLeft.coerceAtLeast(15)).coerceIn(2.5, 9.0)

        val hoursScore = (actualDailyAvg / reqDaily).coerceIn(0.0, 1.2) * 55.0
        val discScore = (disc / 100.0) * 30.0
        val consistencyRatio = activeDays.toDouble() / elapsedDays.toDouble()
        val consistencyScore = consistencyRatio * 15.0
        val violationPenalty = (totalViolations * 2.5).coerceAtMost(25.0)

        val realityIndex = (hoursScore + discScore + consistencyScore - violationPenalty).coerceIn(0.0, 100.0)

        val (rankMin, rankMax, chancePct, title, truth) = when {
            totalMins == 0 -> Quintuple(
                8000, 15000, 0,
                "⛔ هنوز استارت هم نزدی!",
                "داداش خیلی رک بگم: تا الان صفر دقیقه خوندی و نمره انضباطت ${disc.toFa()}٪ هست. با صفر دقیقه مطالعه نه تنها تهران، هیچ دانشگاه روزانه‌ای قبول نمی‌شی! اگه واقعاً هدفت تهرانه، همین الان اولین جلسه رو ثبت کن تا محاسبه واقعی شروع شه."
            )
            realityIndex < 25 -> Quintuple(
                3500, 8500, (realityIndex * 0.4).roundToInt().coerceIn(1, 10),
                "🚨 خطر قرمز! با این فرمون تهران رو فراموش کن",
                "با میانگین ${String.format("%.1f", actualDailyAvg).toFaDigits()} ساعت در روز و انضباط ${disc.toFa()}٪، رقیبای تهرانیت الان ۲ برابر تو دارن می‌خونن! برای قبولی تهران باید میانگینت رو به روزی ${String.format("%.1f", reqDaily).toFaDigits()} ساعت برسونی و تخلفاتت (${totalViolations.toFa()}) رو صفر کنی."
            )
            realityIndex < 50 -> Quintuple(
                1200, 3200, (12 + (realityIndex - 25) * 0.8).roundToInt(),
                "⚠️ ناکافی برای تهران (در حد دانشگاه‌های رده متوسط)",
                "شروع کردی و این خوبه، اما صادقانه بگم: با این نظم (${disc.toFa()}٪) و میانگین ${String.format("%.1f", actualDailyAvg).toFaDigits()} ساعت، نهایتاً رتبه بالای ۱۰۰۰ میاری که برای روزانه دانشگاه‌های برتر تهران کمه. باید ساعت مطالعه‌ات رو جدی‌تر بالا ببری."
            )
            realityIndex < 75 -> Quintuple(
                350, 950, (35 + (realityIndex - 50) * 1.4).roundToInt(),
                "📈 نزدیک به محدوده تهران، ولی لب مرزی!",
                "عملکردت رو به رشده! با این روند شانس شبانه تهران یا روزانه دانشگاه‌های خوب مثل تبریز رو داری، اما برای روزانه تهران/امیرکبیر/علم و صنعت هنوز نیاز به استمرار بیشتر و رسوندن انضباط به بالای ۸۰٪ داری."
            )
            realityIndex < 90 -> Quintuple(
                120, 350, (70 + (realityIndex - 75) * 1.3).roundToInt().coerceAtMost(90),
                "🔥 عالی! در مسیر واقعی قبولی تهران هستی",
                "دمت گرم! با میانگین ${String.format("%.1f", actualDailyAvg).toFaDigits()} ساعت و انضباط ${disc.toFa()}٪، دقیقاً همون ریتمی رو داری که بچه‌های قبولی تهران، امیرکبیر و علم و صنعت می‌زنن. فقط نذار افت کنه!"
            )
            else -> Quintuple(
                20, 120, 95,
                "🏆 توفان ارشد! رتبه برتر دانشگاه‌های تهران",
                "فوق‌العاده‌ای! با این انضباط (${disc.toFa()}٪) و استمرار، نه تنها تهران، بلکه شریف و امیرکبیر هم کاملاً در دسترسته. همین فرمون رو تا روز کنکور حفظ کن!"
            )
        }

        val uniStatus = listOf(
            "دانشگاه تهران / شریف (روزانه)" to when {
                chancePct >= 75 -> "✅ شانس بسیار بالا"
                chancePct >= 45 -> "⚠️ لب مرز (نیاز به تلاش بیشتر)"
                else -> "❌ با این روند بعید است"
            },
            "امیرکبیر / علم و صنعت / بهشتی" to when {
                chancePct >= 65 -> "✅ شانس بالا"
                chancePct >= 35 -> "⚠️ در حال نزدیک شدن"
                else -> "❌ فعلاً دور از دسترس"
            },
            "دانشگاه تبریز (روزانه)" to when {
                chancePct >= 45 -> "✅ شانس بسیار بالا"
                chancePct >= 20 -> "⚠️ نیاز به استمرار"
                else -> "❌ نیاز به شروع جدی"
            }
        )

        return TehranRealityReport(
            daysRemaining = daysLeft,
            totalLoggedHours = totalHours,
            actualDailyAvgHours = actualDailyAvg,
            activeDaysCount = activeDays,
            disciplineScore = disc,
            totalViolations = totalViolations,
            realisticRankMin = rankMin,
            realisticRankMax = rankMax,
            tehranChancePct = chancePct,
            verdictTitle = title,
            brutalTruth = truth,
            requiredDailyHoursForTehran = reqDaily,
            universityStatusList = uniStatus
        )
    }

    private data class Quintuple<A, B, C, D, E>(val a: A, val b: B, val c: C, val d: D, val e: E)
}

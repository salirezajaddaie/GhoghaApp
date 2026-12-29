package com.ghogha.app.data

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import kotlin.math.exp
import kotlin.math.pow
import kotlin.math.roundToInt

data class RankPredictionResult(
    val daysRemaining: Long,
    val currentWeightedPct: Double,
    val projectedWeightedPct: Double,
    val currentTaraz: Int,
    val projectedTaraz: Int,
    val currentEstimatedRank: Int,
    val projectedBestRank: Int,
    val projectedLikelyRank: Int,
    val projectedSafeRank: Int,
    val performanceBonusPct: Double,
    val admissionAdvice: String
)

object RankPredictorEngine {

    fun daysUntilExam(examDateIso: String): Long {
        return try {
            val target = LocalDate.parse(examDateIso, DateTimeFormatter.ISO_LOCAL_DATE)
            ChronoUnit.DAYS.between(LocalDate.now(), target).coerceAtLeast(0)
        } catch (e: Exception) {
            120L
        }
    }

    /**
     * Combines:
     * 1) Mock/Expected subject percentages + user's custom subject coefficients
     * 2) Actual study performance: total logged minutes, active days ratio, discipline score, and violation penalty
     * 3) Logistic diminishing-returns learning curve over remaining days
     * 4) 20% GPA impact + Taraz-to-Rank calibration
     */
    fun predict(
        profile: KonkurProfile,
        disciplineScore: Int,
        monthLogs: Map<Int, DayLog>,
        subjects: List<SubjectItem>
    ): RankPredictionResult {
        val daysLeft = daysUntilExam(profile.examDateIso)

        // Base weighted % using standard 4-subject Konkur profile
        val wCurrent = (
            profile.langPct * 2.0 +
                profile.mathPct * 2.0 +
                profile.spec1Pct * 4.0 +
                profile.spec2Pct * 4.0
            ) / 12.0

        // Actual study performance metrics
        val activeDays = monthLogs.values.count { it.minutes > 0 }
        val totalLoggedMins = monthLogs.values.sumOf { it.minutes }
        val totalViolations = monthLogs.values.sumOf { it.violations }
        val avgActiveDailyHours = if (activeDays > 0) (totalLoggedMins / 60.0) / activeDays else 0.0

        // Weighted focus on high-coefficient subjects
        val totalSubMins = subjects.sumOf { it.minutes }.coerceAtLeast(1)
        val highCoeffMins = subjects.filter { it.coefficient >= 3 }.sumOf { it.minutes }
        val highCoeffFocusRatio = highCoeffMins.toDouble() / totalSubMins.toDouble()

        // Performance multiplier from real study habits
        val consistencyFactor = (0.50 + (disciplineScore / 100.0) * 0.40 + (activeDays.coerceAtMost(20) / 20.0) * 0.15 - (totalViolations * 0.015))
            .coerceIn(0.45, 1.15)

        val blendedDailyHours = if (avgActiveDailyHours > 0.25) {
            (profile.plannedDailyHours * 0.55 + avgActiveDailyHours * 0.45) * consistencyFactor
        } else {
            profile.plannedDailyHours * consistencyFactor
        }
        val totalEffectiveHours = blendedDailyHours * daysLeft

        fun projectSubject(p: Int, difficultyK: Double): Double {
            val ceiling = 93.0
            if (p >= ceiling) return p.toDouble()
            val gain = (ceiling - p) * (1.0 - exp(-difficultyK * totalEffectiveHours))
            return (p + gain).coerceIn(0.0, 95.0)
        }

        val bonusK = 1.0 + highCoeffFocusRatio * 0.15
        val pLang = projectSubject(profile.langPct, 0.0009)
        val pMath = projectSubject(profile.mathPct, 0.0012)
        val pSpec1 = projectSubject(profile.spec1Pct, 0.0014 * bonusK)
        val pSpec2 = projectSubject(profile.spec2Pct, 0.0014 * bonusK)

        val wProjected = (pLang * 2.0 + pMath * 2.0 + pSpec1 * 4.0 + pSpec2 * 4.0) / 12.0
        val perfBonus = (wProjected - wCurrent).coerceAtLeast(0.0)

        val gpaNorm = ((profile.gpa - 12.0) / 8.0).coerceIn(0.0, 1.0) * 100.0
        val currentComposite = wCurrent * 0.80 + gpaNorm * 0.20
        val projectedComposite = wProjected * 0.80 + gpaNorm * 0.20

        val currentTaraz = (4500 + currentComposite * 52.0).roundToInt().coerceIn(4000, 10000)
        val projectedTaraz = (4500 + projectedComposite * 52.0).roundToInt().coerceIn(4000, 10000)

        fun tarazToRank(taraz: Int): Int {
            val normalized = ((taraz - 4500.0) / 5000.0).coerceIn(0.0, 1.0)
            val rank = 12000.0 * (1.0 - normalized).pow(3.4) + 1.0
            return rank.roundToInt().coerceIn(1, 15000)
        }

        val curRank = tarazToRank(currentTaraz)
        val likelyRank = tarazToRank(projectedTaraz)
        val bestRank = (likelyRank * 0.72).roundToInt().coerceAtLeast(1)
        val safeRank = (likelyRank * 1.28).roundToInt().coerceAtLeast(likelyRank + 5)

        val advice = when {
            likelyRank <= 50 -> "🔥 فوق‌العاده! با این عملکرد واقعی و درصدها، شانس بسیار بالایی برای دانشگاه‌های تهران، شریف، امیرکبیر و تبریز (روزانه) داری."
            likelyRank <= 200 -> "✨ عالیه! ترکیب درصدها و استمرار مطالعه‌ات تو رو در محدوده قبولی روزانه دانشگاه‌های برتر تهران و تبریز قرار داده."
            likelyRank <= 600 -> "💪 خیلی خوبه! برای روزانه دانشگاه تبریز و دانشگاه‌های خوب تهران شانس جدی داری؛ با تمرکز بیشتر روی دروس ضریب ۴ رتبه زیر ۲۰۰ در دسترسه."
            likelyRank <= 1500 -> "📈 مسیرت رو به رشده؛ با بالا بردن نمره انضباط و ثبت جلسات روزانه، رتبه تخمینیت سریع‌تر بهبود پیدا می‌کنه."
            else -> "⚡ هنوز زمان داری! با شروع منظم همین امروز و تمرکز روی دروس با ضریب بالا می‌تونی جهش بزرگی بزنی."
        }

        return RankPredictionResult(
            daysRemaining = daysLeft,
            currentWeightedPct = wCurrent,
            projectedWeightedPct = wProjected,
            currentTaraz = currentTaraz,
            projectedTaraz = projectedTaraz,
            currentEstimatedRank = curRank,
            projectedBestRank = bestRank,
            projectedLikelyRank = likelyRank,
            projectedSafeRank = safeRank,
            performanceBonusPct = perfBonus,
            admissionAdvice = advice
        )
    }
}

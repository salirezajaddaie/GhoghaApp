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

    fun predict(
        profile: KonkurProfile,
        disciplineScore: Int,
        actualAvgDailyMinutes: Int
    ): RankPredictionResult {
        val daysLeft = daysUntilExam(profile.examDateIso)

        val wCurrent = (
            profile.langPct * 2.0 +
                profile.mathPct * 2.0 +
                profile.spec1Pct * 4.0 +
                profile.spec2Pct * 4.0
            ) / 12.0

        val actualHours = actualAvgDailyMinutes / 60.0
        val consistencyFactor = (0.55 + (disciplineScore / 100.0) * 0.45).coerceIn(0.55, 1.0)
        val blendedDailyHours = if (actualHours > 0.3) {
            (profile.plannedDailyHours * 0.6 + actualHours * 0.4) * consistencyFactor
        } else {
            profile.plannedDailyHours * consistencyFactor
        }
        val totalEffectiveHours = blendedDailyHours * daysLeft

        fun projectSubject(p: Int, difficultyK: Double): Double {
            val ceiling = 92.0
            if (p >= ceiling) return p.toDouble()
            val gain = (ceiling - p) * (1.0 - exp(-difficultyK * totalEffectiveHours))
            return (p + gain).coerceIn(0.0, 95.0)
        }

        val pLang = projectSubject(profile.langPct, 0.0009)
        val pMath = projectSubject(profile.mathPct, 0.0012)
        val pSpec1 = projectSubject(profile.spec1Pct, 0.0014)
        val pSpec2 = projectSubject(profile.spec2Pct, 0.0014)

        val wProjected = (pLang * 2.0 + pMath * 2.0 + pSpec1 * 4.0 + pSpec2 * 4.0) / 12.0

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
            likelyRank <= 50 -> "🔥 فوق‌العاده! با این روند شانس بسیار بالایی برای دانشگاه‌های تهران، شریف، امیرکبیر و تبریز (روزانه) داری."
            likelyRank <= 200 -> "✨ عالیه! در محدوده قبولی روزانه دانشگاه‌های برتر تهران و دانشگاه تبریز هستی. استمرار رو حفظ کن!"
            likelyRank <= 600 -> "💪 خیلی خوبه! برای روزانه دانشگاه تبریز و دانشگاه‌های خوب تهران شانس جدی داری؛ با افزایش تست زمان‌دار رتبه زیر ۲۰۰ در دسترسه."
            likelyRank <= 1500 -> "📈 مسیرت رو به رشده؛ اگه نمره انضباط و ساعت مطالعه‌ات رو ۱ ساعت بیشتر کنی، جهش بزرگی به زیر ۵۰۰ می‌زنی."
            else -> "⚡ هنوز زمان داری! با شروع منظم همین امروز و تمرکز روی ۲ درس تخصصی ضریب ۴ می‌تونی رتبه‌ات رو چند هزار تا بهتر کنی."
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
            admissionAdvice = advice
        )
    }
}

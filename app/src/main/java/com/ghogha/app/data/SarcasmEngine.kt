package com.ghogha.app.data

object SarcasmEngine {

    fun notificationMessage(
        strictness: StrictnessLevel,
        todayMinutes: Int,
        goalMinutes: Int,
        violations: Int,
        userName: String
    ): Pair<String, String> {
        val pct = if (goalMinutes > 0) (todayMinutes * 100) / goalMinutes else 0
        return when {
            todayMinutes == 0 -> {
                val title = when (strictness) {
                    StrictnessLevel.SARCASTIC -> "🚨 $userName جان، امروز هنوز صفر دقیقه‌ای!"
                    StrictnessLevel.BOOTCAMP -> "⛔ ایست! گزارش مطالعه امروز: صفر!"
                    StrictnessLevel.RUTHLESS -> "🔥 تنبلی در اوج! صفر دقیقه مطالعه!"
                }
                val bodies = when (strictness) {
                    StrictnessLevel.SARCASTIC -> listOf(
                        "گوشی رو بوسیدی گذاشتی کنار یا هنوز داری ریلز می‌بینی؟ کتابات دارن خاک می‌خورن، پاشو ۲ دقیقه شروع کن!",
                        "رتبه برترها الان فصل دوم رو بستن، تو هنوز داری فکر می‌کنی از شنبه بخونی! بیا تو برنامه استارت بزن.",
                        "صفر دقیقه؟ واقعاً قراره با آرزو کردن قبول شی؟ همین الان دکمه ۲ دقیقه‌ای رو بزن!"
                    )
                    StrictnessLevel.BOOTCAMP -> listOf(
                        "سرباز $userName! ساعت داره می‌گذره و آمارت صفره. بدون هیچ بهانه‌ای همین الان یک جلسه ۲۵ دقیقه‌ای قفل کن!",
                        "تعلل ممنوع! گزارش امروزت خالیه. فوراً وارد اتاق فرمان شو و استارت ۲ دقیقه‌ای رو بزن."
                    )
                    StrictnessLevel.RUTHLESS -> listOf(
                        "خودتو گول نزن! با صفر دقیقه مطالعه، «غوغا» فقط یه کلمه قشنگ رو صفحه گوشیه. گوشی رو بذار زمین و شروع کن!",
                        "هر ساعتی که داری تلف می‌کنی یه نفر دیگه جاتو تو دانشگاه می‌گیره. الان وقت ترحم نیست، پاشو بخون!"
                    )
                }
                title to bodies.random()
            }
            pct < 50 -> {
                val title = "⚠️ فقط ${todayMinutes.toFa()} دقیقه از ${goalMinutes.toFa()} دقیقه!"
                val body = when (strictness) {
                    StrictnessLevel.SARCASTIC -> "خسته نباشی واقعاً! ${pct.toFa()}٪ هدف رو زدی و فکر کردی تمومه؟ پاشو یه جلسه دیگه ببند تا شرمنده خودت نشی."
                    StrictnessLevel.BOOTCAMP -> "نصف راه هم نرفتی (${pct.toFa()}٪). استراحت بیش از حد لغو شد؛ فوراً برگرد سر درس!"
                    StrictnessLevel.RUTHLESS -> "با ${todayMinutes.toFa()} دقیقه و ${violations.toFa()} تخلف می‌خوای غوغا کنی؟ این دست‌گرمی هم حساب نمی‌شه! برگرد!"
                }
                title to body
            }
            pct < 100 -> {
                val title = "⚡ ${pct.toFa()}٪ هدف امروزت رفت؛ کم نیار!"
                val body = "تا الان ${todayMinutes.toFa()} دقیقه خوندی. فقط ${(goalMinutes - todayMinutes).toFa()} دقیقه مونده تا هدف امروزت کامل بشه. تنبلی نکن و تمومش کن!"
                title to body
            }
            else -> {
                "🎖️ آفرین $userName! هدف امروزت (${todayMinutes.toFa()} دقیقه) تکمیل شد!" to
                    "امروز تنبلی رو شکست دادی! اگه هنوز انرژی داری یه مرور کوتاه بزن که رکورد ماهت رو بشکنی."
            }
        }
    }

    fun leaveAppTaunt(strictness: StrictnessLevel, xpPenalty: Int): Pair<String, String> {
        val title = "🚨 مچت رو گرفتم! خروج از جلسه تمرکز!"
        val body = when (strictness) {
            StrictnessLevel.SARCASTIC -> "کجا به سلامتی؟ اینستاگرام یا تلگرام؟ -${xpPenalty.toFa()} XP پرید! سریع برگرد سر درست!"
            StrictnessLevel.BOOTCAMP -> "تخلف حواس‌پرتی ثبت شد! جریمه -${xpPenalty.toFa()} XP. فوراً به اتاق فرمان برگرد!"
            StrictnessLevel.RUTHLESS -> "فرار از درس وسط تایمر؟ دقیقاً همون عادتی که عقبت می‌ندازه! -${xpPenalty.toFa()} XP جریمه شدی. برگرد!"
        }
        return title to body
    }

    fun replyToUser(
        input: String,
        strictness: StrictnessLevel,
        todayMinutes: Int,
        goalMinutes: Int,
        discipline: Int,
        violations: Int
    ): String {
        val t = input.lowercase()
        return when {
            t.contains("حوصله") || t.contains("حسش") -> when (strictness) {
                StrictnessLevel.SARCASTIC -> "اخی، حوصله نداری؟ کنکور هم حوصله کسی که امروز فقط ${todayMinutes.toFa()} دقیقه خونده رو نداره! دکمه ۲ دقیقه‌ای رو بزن، حوصله وسط کار میاد."
                StrictnessLevel.BOOTCAMP -> "حوصله در پادگان معنا ندارد! آمارت: ${todayMinutes.toFa()} دقیقه. دستور فوری: همین الان ۲ دقیقه شروع کن."
                StrictnessLevel.RUTHLESS -> "منتظر حوصله موندن یعنی دعوت‌نامه رسمی برای شکست! با انضباط ${discipline.toFa()}٪ حق ناز کردن نداری. پاشو ۲ دقیقه شروع کن!"
            }
            t.contains("خسته") || t.contains("خواب") -> "این خستگی جسمی نیست، فرار مغزت از کار عمیقه! یه لیوان آب خنک بخور، صورتت رو بشور و فقط ۲ دقیقه خلاصه‌برداری کن."
            t.contains("فردا") || t.contains("شنبه") -> "«از فردا جدی شروع می‌کنم» معروف‌ترین دروغ تاریخ کنکوری‌هاست! امروز ${todayMinutes.toFa()} دقیقه از ${goalMinutes.toFa()} دقیقه خوندی. همین الان قفلش رو بشکن!"
            t.contains("تمرکز") || t.contains("گوشی") -> "معلومه تمرکز نداری وقتی گوشی بغل دستته و امروز ${violations.toFa()} بار تخلف داشتی! گوشی رو بذار روی حالت سکوت و یک جلسه ۲۵ دقیقه‌ای شروع کن."
            t.contains("تحلیل") || t.contains("گزارش") -> {
                val pct = if (goalMinutes > 0) (todayMinutes * 100) / goalMinutes else 0
                "📊 گزارش بی‌رحمانه فرمانده:\n" +
                    "• مطالعه امروز: ${todayMinutes.toFa()} از ${goalMinutes.toFa()} دقیقه (${pct.toFa()}٪)\n" +
                    "• نمره انضباط: ${discipline.toFa()}٪ | تخلف امروز: ${violations.toFa()}\n\n" +
                    "دستور ۳ مرحله‌ای:\n" +
                    "۱) نوتیف شبکه‌های اجتماعی رو ببند.\n" +
                    "۲) همین الان دکمه استارت ۲ دقیقه‌ای رو بزن.\n" +
                    "۳) تا حداقل ۵۰٪ هدف امروز نرسیدی، حق چک کردن گوشی نداری!"
            }
            else -> "بهانه «$input» رد شد! امروز ${todayMinutes.toFa()} دقیقه خوندی و نمره انضباطت ${discipline.toFa()}٪ هست. حرف بسه، همین الان یک جلسه ۲ یا ۲۵ دقیقه‌ای قفل کن!"
        }
    }

    fun compareDaysVerdict(dayA: DayLog, dayB: DayLog): String {
        val diff = dayB.minutes - dayA.minutes
        return when {
            dayA.minutes == 0 && dayB.minutes == 0 ->
                "هر دو روز صفر دقیقه؟! داری رکورد تنبلی رو جابجا می‌کنی! این ماه رو نسوزون!"
            diff > 30 ->
                "پیشرفت عالی! روز ${dayB.dayIndex.toFa()} نسبت به روز ${dayA.dayIndex.toFa()} دقیقاً ${diff.toFa()} دقیقه بیشتر خوندی. همین فرمون رو نگه دار 🔥"
            diff in 1..30 ->
                "روز ${dayB.dayIndex.toFa()} کمی بهتر بود (+${diff.toFa()} دقیقه)، ولی هنوز جای غوغا کردن داری!"
            diff == 0 ->
                "دقیقاً مساوی (${dayA.minutes.toFa()} دقیقه)! فردا باید این رکورد رو بشکنی."
            else ->
                "افت عملکرد! روز ${dayB.dayIndex.toFa()} دقیقاً ${(-diff).toFa()} دقیقه کمتر از روز ${dayA.dayIndex.toFa()} خوندی. به خودت بیا و جبران کن! 🚨"
        }
    }

    fun alarmWakeupQuestions(userName: String): List<String> = listOf(
        "صبح بخیر $userName! بیداری یا هنوز زیر پتویی؟ بنویس الان حالت چطوره تا مطمئن شم چشمت باز شده (پیام ۱ از ۴)",
        "عالی! اولین درسی که امروز قراره بخونی چیه؟ اسمش رو بنویس (پیام ۲ از ۴)",
        "امروز چقدر قراره بخونی و چه تعهدی به خودت می‌دی؟ کوتاه بنویس (پیام ۳ از ۴)",
        "آخرین مرحله! بنویس «بیدار شدم و امروز غوغا می‌کنم» تا آلارم کاملاً خاموش بشه (پیام ۴ از ۴)"
    )
}

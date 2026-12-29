package com.ghogha.app.data

object SarcasmEngine {

    private var lastReplyIndex = -1

    private fun pickNonRepeating(options: List<String>): String {
        if (options.size <= 1) return options.firstOrNull() ?: ""
        var idx = options.indices.random()
        if (idx == lastReplyIndex) idx = (idx + 1) % options.size
        lastReplyIndex = idx
        return options[idx]
    }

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
        state: AppState,
        todayMinutes: Int,
        violations: Int,
        daysToExam: Long,
        likelyRank: Int
    ): String {
        val t = input.lowercase().trim()
        val name = state.userName
        val goal = state.dailyGoalMinutes
        val disc = state.disciplineScore

        return when {
                        t.contains("راهنما") || t.contains("چجوری") || t.contains("کار با") || t.contains("help") || t.contains("guide") ->
                "📘 راهنمای کامل اپلیکیشن پروژه غوغا:\n" +
                    "۱) تب «تمرکز»: تایمر ۲، ۲۵ و ۵۰ دقیقه‌ای، انتخاب و ویرایش نام و ضریب دروس، رادار ضد خروج و ثبت ساعت دقیق شروع و پایان هر درس.\n" +
                    "۲) تب «رتبه و کار»: پیش‌بینی هوشمند رتبه بر اساس درصدها + عملکرد واقعی مطالعه‌ات، روزشمار کنکور، ثبت ساعات کاری (برای سکوت نوتیف سر کار) و یادآور ساعتی کارهای روزمره.\n" +
                    "۳) تب «آلارم»: آلارم بیدارباش با صدای دلخواه که فقط با ۴ پیام چت خاموش می‌شه و اگه خوابت ببره دوباره زنگ می‌زنه.\n" +
                    "۴) آیکون 🕌 بالا: اوقات شرعی قم/تهران/تبریز، پخش اذان (با انتخاب فایل صوتی محمود آقاتی) و دعاهای معتبر قرآنی.\n" +
                    "۵) آیکون ⚙️/🔔 بالا: تغییر زبان (فارسی/English)، انتخاب از بین ۸ قالب پس‌زمینه و تنظیمات نوتیفیکیشن."

            t.contains("سلام") || t.contains("چطوری") || t.contains("خوبی") -> pickNonRepeating(
                listOf(
                    "سلام $name! فقط ${daysToExam.toInt().toFa()} روز تا کنکور ارشد مونده و رتبه‌ی پیش‌بینی‌شده فعلیت حدود ${likelyRank.toFa()} هست. بگو امروز چه برنامه‌ای داری تا بترکونیم!",
                    "درود رفیق! امروز تا الان ${todayMinutes.toFa()} دقیقه خوندی. اگه از سر کار اومدی یه نفس عمیق بکش، بعد ۲ دقیقه استارت بزن که مغزت گرم شه.",
                    "سلام و خسته نباشید! نمره انضباطت ${disc.toFa()}٪ هست. حاضری امروز یه رکورد جدید بزنی؟"
                )
            )
            t.contains("سر کار") || t.contains("کار") || t.contains("شیفت") || t.contains("خسته") -> pickNonRepeating(
                listOf(
                    "می‌دونم همزمان کار کردن و کنکور خوندن واقعاً سنگینه و دمت گرم که می‌جنگی! اما دقیقاً همون ۳۰ دقیقه مطالعه‌ی باکیفیت بعد از کار، تو رو از بقیه جلو می‌ندازه. یه استراحت کوتاه بکن و فقط ۲ دقیقه شروع کن.",
                    "خستگی کار واقعیه، اما نذار بهانه بشه برای صفر موندن امروز! حتی یک جلسه ۲۵ دقیقه‌ای سبک (مثلاً مرور لغات یا خلاصه) زنجیره‌ات رو حفظ می‌کنه.",
                    "قرآن می‌گه «وَأَنْ لَيْسَ لِلْإِنْسَانِ إِلَّا مَا سَعَىٰ»؛ تو داری هم نون حلال درمیاری هم برای آینده‌ات می‌جنگی. یه لیوان آب بخور، ۱۰ دقیقه چشماتو ببند و بعد یه جلسه کوتاه بزن."
                )
            )
            t.contains("رتبه") || t.contains("کنکور") || t.contains("قبول") || t.contains("ارشد") -> pickNonRepeating(
                listOf(
                    "با ${daysToExam.toInt().toFa()} روز باقی‌مانده و روند فعلی، رتبه‌ات حدود ${likelyRank.toFa()} پیش‌بینی می‌شه. کلید جهش تو اینه که روی ۲ درس تخصصی ضریب ۴ تمرکز کنی و تست زمان‌دار بزنی!",
                    "تو خودت گفتی وقتی می‌خونی درصد بالا می‌زنی! پس مشکل استعداد نیست، فقط «شروع کردن» و «استمرار»ه. هر ۱ ساعت اضافه مطالعه روزانه، رتبه‌ات رو صدها پله بهتر می‌کنه.",
                    "برو تو تب «رتبه و کار» درصدهای واقعیت رو وارد کن تا الگوریتم دقیق‌تر بهت بگه چه درسی بیشترین تاثیر رو روی رتبه‌ات داره."
                )
            )
            t.contains("حوصله") || t.contains("حسش") || t.contains("تنبلی") -> pickNonRepeating(
                listOf(
                    "اخی، حوصله نداری؟ انگیزه قبل از عمل نمیاد، محصولِ شروع کردنه! فقط دکمه ۲ دقیقه‌ای رو بزن؛ اگه بعد ۲ دقیقه بازم حسش نبود، مختاری!",
                    "امروز ${todayMinutes.toFa()} دقیقه از ${goal.toFa()} دقیقه خوندی. مغزت داره مقاومت می‌کنه تا بره سمت گوشی! یه بار فقط ۲ دقیقه بهش نه بگو و شروع کن.",
                    "فرق رتبه زیر ۱۰۰ با بقیه اینه که وقتی حوصله ندارن هم ۲۵ دقیقه می‌خونن. پاشو $name، بذار امروز رو با افتخار ببندی!"
                )
            )
            t.contains("استرس") || t.contains("نگران") || t.contains("ناامید") || t.contains("نمی‌رسم") || t.contains("نمیرسم") -> pickNonRepeating(
                listOf(
                    "نفس عمیق بکش! «فَإِنَّ مَعَ الْعُسْرِ يُسْرًا» (شرح ۵). هنوز ${daysToExam.toInt().toFa()} روز کامل وقت داری؛ استرس فقط انرژیتو می‌سوزونه، ولی اقدام کوچک همین الان آرومت می‌کنه.",
                    "به کل مسیر نگاه نکن که بترسی؛ فقط به «همین ۲۵ دقیقه بعدی» نگاه کن! تو فقط مسئول تلاش امروزتی، نتیجه‌اش با خداست.",
                    "دعای حضرت موسی رو بخون: «رَبِّ اشْرَحْ لِي صَدْرِي وَيَسِّرْ لِي أَمْرِي» (طه ۲۵-۲۶). آروم شو و یه ریزتسک خیلی ساده رو انتخاب کن و بزن."
                )
            )
            t.contains("نماز") || t.contains("دعا") || t.contains("آیه") || t.contains("قرآن") -> {
                val item = SpiritualRepository.allItems.random()
                "🌿 ${item.category}:\n«${item.arabic}»\n${item.persian}\n(${item.source})\n\nمی‌تونی از آیکون 🕌 بالای صفحه اوقات شرعی شهرت رو هم ببینی."
            }
            t.contains("فردا") || t.contains("شنبه") -> pickNonRepeating(
                listOf(
                    "«از فردا جدی شروع می‌کنم» معروف‌ترین تله‌ی ذهنیه! همین الان ۵ دقیقه بخون تا فردا با انرژی و بدون عذاب وجدان ادامه بدی.",
                    "فردا هم دقیقاً همین حس امروز رو داری مگر اینکه همین الان قفلش رو بشکنی! دکمه ۲ دقیقه‌ای منتظرته."
                )
            )
            t.contains("تحلیل") || t.contains("گزارش") -> {
                val pct = if (goal > 0) (todayMinutes * 100) / goal else 0
                "📊 گزارش جامع فرمانده:\n" +
                    "• مانده تا کنکور: ${daysToExam.toInt().toFa()} روز | رتبه تخمینی: ~${likelyRank.toFa()}\n" +
                    "• مطالعه امروز: ${todayMinutes.toFa()} از ${goal.toFa()} د (${pct.toFa()}٪)\n" +
                    "• نمره انضباط: ${disc.toFa()}٪ | تخلف امروز: ${violations.toFa()}\n\n" +
                    "پیشنهاد فوری:\n" +
                    "۱) گوشی رو بذار روی سکوت.\n" +
                    "۲) یک جلسه ۲۵ دقیقه‌ای روی درس ضریب ۴ قفل کن.\n" +
                    "۳) بعد از جلسه حتماً ۵ دقیقه استراحت واقعی (بدون گوشی) داشته باش."
            }
            else -> pickNonRepeating(
                listOf(
                    "شنیدم چی گفتی $name! با توجه به اینکه ${daysToExam.toInt().toFa()} روز تا کنکور مونده و امروز ${todayMinutes.toFa()} دقیقه خوندی، بهترین کار الان اینه که یه هدف خیلی کوچیک بنویسی و فقط ۲۵ دقیقه تمرکز کنی.",
                    "حرفت منطقیه، ولی یادت نره «قِيمَةُ كُلِّ امْرِئٍ مَا يُحْسِنُهُ». بیا الان روی یه مبحث مشخص قفل کنیم و بعدش نتیجه رو ببینیم!",
                    "یه سوال ازت دارم: اگه همین الان یه جلسه ۲۵ دقیقه‌ای بزنی، یک ساعت دیگه چه حسی داری؟ عالیه نه؟ پس بزن بریم!",
                    "به‌جای فکر کردن زیاد، فقط قدم اول رو بردار. من اینجام که حواسم بهت باشه؛ دکمه استارت ۲ دقیقه‌ای رو بزن تا موتورت روشن شه ⚡"
                )
            )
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

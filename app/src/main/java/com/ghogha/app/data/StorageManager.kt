package com.ghogha.app.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

class StorageManager(context: Context) {
    private val prefs = context.getSharedPreferences("ghogha_native_prefs", Context.MODE_PRIVATE)
    private val keyState = "app_state_json_v1"

    fun loadState(): AppState {
        val raw = prefs.getString(keyState, null) ?: return AppState()
        return try {
            val j = JSONObject(raw)
            val subjectsArr = j.optJSONArray("subjects")
            val subjects = if (subjectsArr != null && subjectsArr.length() > 0) {
                (0 until subjectsArr.length()).map { i ->
                    val o = subjectsArr.getJSONObject(i)
                    SubjectItem(o.getString("id"), o.getString("name"), o.getLong("colorHex"), o.optInt("minutes", 0), o.optInt("coefficient", 2))
                }
            } else defaultSubjects()

            val tasksArr = j.optJSONArray("tasks")
            val tasks = if (tasksArr != null) {
                (0 until tasksArr.length()).map { i ->
                    val o = tasksArr.getJSONObject(i)
                    TaskItem(o.getString("id"), o.getString("title"), o.getString("subjectId"), o.optBoolean("done", false))
                }
            } else defaultTasks()

            val logsObj = j.optJSONObject("monthLogs")
            val monthLogs = mutableMapOf<Int, DayLog>()
            if (logsObj != null) {
                val keys = logsObj.keys()
                while (keys.hasNext()) {
                    val k = keys.next()
                    val o = logsObj.getJSONObject(k)
                    val idx = k.toIntOrNull() ?: continue
                    monthLogs[idx] = DayLog(idx, o.optString("dateIso", ""), o.optInt("minutes", 0), o.optInt("sessions", 0), o.optInt("violations", 0))
                }
            }

            val sessArr = j.optJSONArray("sessionLogs")
            val sessionLogs = if (sessArr != null) {
                (0 until sessArr.length()).map { i ->
                    val o = sessArr.getJSONObject(i)
                    StudySessionLog(
                        o.getString("id"), o.optInt("dayIndex", 1), o.optString("dateIso", ""),
                        o.optString("subjectId", ""), o.optString("subjectName", ""),
                        o.optString("startTime", "00:00"), o.optString("endTime", "00:00"),
                        o.optInt("durationMinutes", 0), o.optString("microGoal", "")
                    )
                }
            } else emptyList()

            val alarmsArr = j.optJSONArray("alarms")
            val alarms = if (alarmsArr != null) {
                (0 until alarmsArr.length()).map { i ->
                    val o = alarmsArr.getJSONObject(i)
                    AlarmItem(
                        o.getInt("id"), o.getInt("hour"), o.getInt("minute"),
                        o.optString("label", "بیدارباش مطالعه"), o.optBoolean("enabled", true),
                        o.optString("ringtoneUri", ""), o.optString("ringtoneName", "صدای زنگ پیش‌فرض گوشی")
                    )
                }
            } else emptyList()

            val remArr = j.optJSONArray("personalReminders")
            val reminders = if (remArr != null) {
                (0 until remArr.length()).map { i ->
                    val o = remArr.getJSONObject(i)
                    PersonalReminder(o.getInt("id"), o.getString("title"), o.getInt("hour"), o.getInt("minute"), o.optBoolean("done", false))
                }
            } else emptyList()

            val kpObj = j.optJSONObject("konkurProfile")
            val konkurProfile = if (kpObj != null) {
                KonkurProfile(
                    kpObj.optString("examDateIso", "2027-05-07"), kpObj.optInt("langPct", 45), kpObj.optInt("mathPct", 55),
                    kpObj.optInt("spec1Pct", 60), kpObj.optInt("spec2Pct", 55), kpObj.optDouble("gpa", 17.5), kpObj.optDouble("plannedDailyHours", 4.0)
                )
            } else KonkurProfile()

            val wsObj = j.optJSONObject("workSchedule")
            val workSchedule = if (wsObj != null) {
                WorkSchedule(wsObj.optBoolean("enabled", true), wsObj.optInt("startHour", 8), wsObj.optInt("endHour", 16), wsObj.optBoolean("muteTauntsDuringWork", true))
            } else WorkSchedule()

            val psObj = j.optJSONObject("prayerSettings")
            val prayerSettings = if (psObj != null) {
                PrayerSettings(PrayerCity.fromKey(psObj.optString("city", "tehran")), psObj.optBoolean("notifyFajr", true), psObj.optBoolean("notifyDhuhr", true), psObj.optBoolean("notifyMaghrib", true), psObj.optBoolean("playAdhanAudio", true), psObj.optString("adhanUri", ""), psObj.optString("adhanName", "صدای اذان محمود آقاتی (فایل صوتی را انتخاب کنید)"))
            } else PrayerSettings()

            val archArr = j.optJSONArray("archivedMonths")
            val archived = if (archArr != null) {
                (0 until archArr.length()).map { i ->
                    val o = archArr.getJSONObject(i)
                    ArchivedMonth(o.getInt("cycleNumber"), o.getString("startDate"), o.getString("endDate"), o.getInt("totalMinutes"), o.getInt("activeDays"), o.getInt("totalViolations"), o.getInt("bestDayMinutes"))
                }
            } else emptyList()

            val chatArr = j.optJSONArray("chatHistory")
            val chat = if (chatArr != null && chatArr.length() > 0) {
                (0 until chatArr.length()).map { i ->
                    val o = chatArr.getJSONObject(i)
                    ChatMessage(o.getString("id"), o.getBoolean("isCoach"), o.getString("text"), o.optBoolean("showIgnitionAction", false))
                }
            } else defaultChat()

            val np = j.optJSONObject("notificationPrefs")
            val notifPrefs = if (np != null) {
                val hoursArr = np.optJSONArray("fixedHours")
                val hours = if (hoursArr != null) (0 until hoursArr.length()).map { hoursArr.getInt(it) } else listOf(9, 13, 18, 21)
                NotificationPrefs(np.optBoolean("enabled", true), np.optInt("wakeHour", 8), np.optInt("sleepHour", 23), np.optInt("intervalHours", 2), hours, np.optBoolean("tauntOnZeroStudy", true), np.optBoolean("tauntOnLeaveApp", true))
            } else NotificationPrefs()

            val loaded = AppState(
                j.optBoolean("onboardingCompleted", false), AppLanguage.fromKey(j.optString("language", "fa")), AppThemePreset.fromKey(j.optString("themePreset", "matcha_oatmeal")), j.optString("userName", "سرباز"), j.optInt("xp", 0), j.optInt("disciplineScore", 0),
                StrictnessLevel.fromKey(j.optString("strictness", "bootcamp")), j.optBoolean("focusGuardEnabled", true), j.optInt("dailyGoalMinutes", 240),
                j.optInt("cycleNumber", 1), j.optString("cycleStartDate", LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)),
                j.optString("activeSubjectId", subjects.first().id), subjects, tasks, monthLogs, sessionLogs, alarms, archived,
                chat.takeLast(30), notifPrefs, konkurProfile, workSchedule, reminders, prayerSettings, j.optString("geminiApiKey", "")
            )
            checkMonthlyRollover(loaded)
        } catch (e: Exception) {
            AppState()
        }
    }

    fun checkMonthlyRollover(state: AppState): AppState {
        val today = LocalDate.now()
        val start = try { LocalDate.parse(state.cycleStartDate, DateTimeFormatter.ISO_LOCAL_DATE) } catch (e: Exception) { today }
        val daysElapsed = ChronoUnit.DAYS.between(start, today).toInt()
        if (daysElapsed >= 30) {
            val archive = ArchivedMonth(
                state.cycleNumber, state.cycleStartDate, start.plusDays(29).format(DateTimeFormatter.ISO_LOCAL_DATE),
                state.monthLogs.values.sumOf { it.minutes }, state.monthLogs.values.count { it.minutes > 0 },
                state.monthLogs.values.sumOf { it.violations }, state.monthLogs.values.maxOfOrNull { it.minutes } ?: 0
            )
            val rolled = state.copy(cycleNumber = state.cycleNumber + 1, cycleStartDate = today.format(DateTimeFormatter.ISO_LOCAL_DATE), monthLogs = emptyMap(), sessionLogs = emptyList(), archivedMonths = listOf(archive) + state.archivedMonths)
            saveState(rolled)
            return rolled
        }
        return state
    }

    fun getCurrentCycleDay(state: AppState): Int {
        val today = LocalDate.now()
        val start = try { LocalDate.parse(state.cycleStartDate, DateTimeFormatter.ISO_LOCAL_DATE) } catch (e: Exception) { today }
        return (ChronoUnit.DAYS.between(start, today).toInt() + 1).coerceIn(1, 30)
    }

    fun saveState(state: AppState) {
        val j = JSONObject().apply {
            put("onboardingCompleted", state.onboardingCompleted); put("geminiApiKey", state.geminiApiKey); put("language", state.language.key); put("themePreset", state.themePreset.key); put("userName", state.userName); put("xp", state.xp); put("disciplineScore", state.disciplineScore)
            put("strictness", state.strictness.key); put("focusGuardEnabled", state.focusGuardEnabled); put("dailyGoalMinutes", state.dailyGoalMinutes)
            put("cycleNumber", state.cycleNumber); put("cycleStartDate", state.cycleStartDate); put("activeSubjectId", state.activeSubjectId)
            put("subjects", JSONArray().apply { state.subjects.forEach { s -> put(JSONObject().apply { put("id", s.id); put("name", s.name); put("colorHex", s.colorHex); put("minutes", s.minutes); put("coefficient", s.coefficient) }) } })
            put("tasks", JSONArray().apply { state.tasks.forEach { t -> put(JSONObject().apply { put("id", t.id); put("title", t.title); put("subjectId", t.subjectId); put("done", t.done) }) } })
            put("monthLogs", JSONObject().apply { state.monthLogs.forEach { (idx, l) -> put(idx.toString(), JSONObject().apply { put("dateIso", l.dateIso); put("minutes", l.minutes); put("sessions", l.sessions); put("violations", l.violations) }) } })
            put("sessionLogs", JSONArray().apply { state.sessionLogs.takeLast(200).forEach { s -> put(JSONObject().apply { put("id", s.id); put("dayIndex", s.dayIndex); put("dateIso", s.dateIso); put("subjectId", s.subjectId); put("subjectName", s.subjectName); put("startTime", s.startTime); put("endTime", s.endTime); put("durationMinutes", s.durationMinutes); put("microGoal", s.microGoal) }) } })
            put("alarms", JSONArray().apply { state.alarms.forEach { a -> put(JSONObject().apply { put("id", a.id); put("hour", a.hour); put("minute", a.minute); put("label", a.label); put("enabled", a.enabled); put("ringtoneUri", a.ringtoneUri); put("ringtoneName", a.ringtoneName) }) } })
            put("personalReminders", JSONArray().apply { state.personalReminders.forEach { r -> put(JSONObject().apply { put("id", r.id); put("title", r.title); put("hour", r.hour); put("minute", r.minute); put("done", r.done) }) } })
            put("konkurProfile", JSONObject().apply { val k = state.konkurProfile; put("examDateIso", k.examDateIso); put("langPct", k.langPct); put("mathPct", k.mathPct); put("spec1Pct", k.spec1Pct); put("spec2Pct", k.spec2Pct); put("gpa", k.gpa); put("plannedDailyHours", k.plannedDailyHours) })
            put("workSchedule", JSONObject().apply { val w = state.workSchedule; put("enabled", w.enabled); put("startHour", w.startHour); put("endHour", w.endHour); put("muteTauntsDuringWork", w.muteTauntsDuringWork) })
            put("prayerSettings", JSONObject().apply { val p = state.prayerSettings; put("city", p.city.key); put("notifyFajr", p.notifyFajr); put("notifyDhuhr", p.notifyDhuhr); put("notifyMaghrib", p.notifyMaghrib); put("playAdhanAudio", p.playAdhanAudio); put("adhanUri", p.adhanUri); put("adhanName", p.adhanName) })
            put("archivedMonths", JSONArray().apply { state.archivedMonths.forEach { a -> put(JSONObject().apply { put("cycleNumber", a.cycleNumber); put("startDate", a.startDate); put("endDate", a.endDate); put("totalMinutes", a.totalMinutes); put("activeDays", a.activeDays); put("totalViolations", a.totalViolations); put("bestDayMinutes", a.bestDayMinutes) }) } })
            put("chatHistory", JSONArray().apply { state.chatHistory.takeLast(30).forEach { c -> put(JSONObject().apply { put("id", c.id); put("isCoach", c.isCoach); put("text", c.text); put("showIgnitionAction", c.showIgnitionAction) }) } })
            put("notificationPrefs", JSONObject().apply { val n = state.notificationPrefs; put("enabled", n.enabled); put("wakeHour", n.wakeHour); put("sleepHour", n.sleepHour); put("intervalHours", n.intervalHours); put("fixedHours", JSONArray().apply { n.fixedHours.forEach { put(it) } }); put("tauntOnZeroStudy", n.tauntOnZeroStudy); put("tauntOnLeaveApp", n.tauntOnLeaveApp) })
        }
        prefs.edit().putString(keyState, j.toString()).apply()
    }
}

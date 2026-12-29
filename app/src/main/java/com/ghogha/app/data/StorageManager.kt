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
                    SubjectItem(
                        id = o.getString("id"),
                        name = o.getString("name"),
                        colorHex = o.getLong("colorHex"),
                        minutes = o.optInt("minutes", 0)
                    )
                }
            } else defaultSubjects()

            val tasksArr = j.optJSONArray("tasks")
            val tasks = if (tasksArr != null) {
                (0 until tasksArr.length()).map { i ->
                    val o = tasksArr.getJSONObject(i)
                    TaskItem(
                        id = o.getString("id"),
                        title = o.getString("title"),
                        subjectId = o.getString("subjectId"),
                        done = o.optBoolean("done", false)
                    )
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
                    monthLogs[idx] = DayLog(
                        dayIndex = idx,
                        dateIso = o.optString("dateIso", ""),
                        minutes = o.optInt("minutes", 0),
                        sessions = o.optInt("sessions", 0),
                        violations = o.optInt("violations", 0)
                    )
                }
            }

            val sessArr = j.optJSONArray("sessionLogs")
            val sessionLogs = if (sessArr != null) {
                (0 until sessArr.length()).map { i ->
                    val o = sessArr.getJSONObject(i)
                    StudySessionLog(
                        id = o.getString("id"),
                        dayIndex = o.optInt("dayIndex", 1),
                        dateIso = o.optString("dateIso", ""),
                        subjectId = o.optString("subjectId", ""),
                        subjectName = o.optString("subjectName", ""),
                        startTime = o.optString("startTime", "00:00"),
                        endTime = o.optString("endTime", "00:00"),
                        durationMinutes = o.optInt("durationMinutes", 0),
                        microGoal = o.optString("microGoal", "")
                    )
                }
            } else emptyList()

            val alarmsArr = j.optJSONArray("alarms")
            val alarms = if (alarmsArr != null) {
                (0 until alarmsArr.length()).map { i ->
                    val o = alarmsArr.getJSONObject(i)
                    AlarmItem(
                        id = o.getInt("id"),
                        hour = o.getInt("hour"),
                        minute = o.getInt("minute"),
                        label = o.optString("label", "بیدارباش مطالعه"),
                        enabled = o.optBoolean("enabled", true),
                        ringtoneUri = o.optString("ringtoneUri", ""),
                        ringtoneName = o.optString("ringtoneName", "صدای زنگ پیش‌فرض گوشی")
                    )
                }
            } else emptyList()

            val archArr = j.optJSONArray("archivedMonths")
            val archived = if (archArr != null) {
                (0 until archArr.length()).map { i ->
                    val o = archArr.getJSONObject(i)
                    ArchivedMonth(
                        cycleNumber = o.getInt("cycleNumber"),
                        startDate = o.getString("startDate"),
                        endDate = o.getString("endDate"),
                        totalMinutes = o.getInt("totalMinutes"),
                        activeDays = o.getInt("activeDays"),
                        totalViolations = o.getInt("totalViolations"),
                        bestDayMinutes = o.getInt("bestDayMinutes")
                    )
                }
            } else emptyList()

            val chatArr = j.optJSONArray("chatHistory")
            val chat = if (chatArr != null && chatArr.length() > 0) {
                (0 until chatArr.length()).map { i ->
                    val o = chatArr.getJSONObject(i)
                    ChatMessage(
                        id = o.getString("id"),
                        isCoach = o.getBoolean("isCoach"),
                        text = o.getString("text"),
                        showIgnitionAction = o.optBoolean("showIgnitionAction", false)
                    )
                }
            } else defaultChat()

            val np = j.optJSONObject("notificationPrefs")
            val notifPrefs = if (np != null) {
                val hoursArr = np.optJSONArray("fixedHours")
                val hours = if (hoursArr != null) {
                    (0 until hoursArr.length()).map { hoursArr.getInt(it) }
                } else listOf(9, 13, 18, 21)
                NotificationPrefs(
                    enabled = np.optBoolean("enabled", true),
                    wakeHour = np.optInt("wakeHour", 8),
                    sleepHour = np.optInt("sleepHour", 23),
                    intervalHours = np.optInt("intervalHours", 2),
                    fixedHours = hours,
                    tauntOnZeroStudy = np.optBoolean("tauntOnZeroStudy", true),
                    tauntOnLeaveApp = np.optBoolean("tauntOnLeaveApp", true)
                )
            } else NotificationPrefs()

            val loaded = AppState(
                onboardingCompleted = j.optBoolean("onboardingCompleted", false),
                userName = j.optString("userName", "سرباز"),
                xp = j.optInt("xp", 0),
                disciplineScore = j.optInt("disciplineScore", 70),
                strictness = StrictnessLevel.fromKey(j.optString("strictness", "bootcamp")),
                focusGuardEnabled = j.optBoolean("focusGuardEnabled", true),
                dailyGoalMinutes = j.optInt("dailyGoalMinutes", 240),
                cycleNumber = j.optInt("cycleNumber", 1),
                cycleStartDate = j.optString("cycleStartDate", LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)),
                activeSubjectId = j.optString("activeSubjectId", subjects.first().id),
                subjects = subjects,
                tasks = tasks,
                monthLogs = monthLogs,
                sessionLogs = sessionLogs,
                alarms = alarms,
                archivedMonths = archived,
                chatHistory = chat.takeLast(30),
                notificationPrefs = notifPrefs
            )
            checkMonthlyRollover(loaded)
        } catch (e: Exception) {
            AppState()
        }
    }

    fun checkMonthlyRollover(state: AppState): AppState {
        val today = LocalDate.now()
        val start = try {
            LocalDate.parse(state.cycleStartDate, DateTimeFormatter.ISO_LOCAL_DATE)
        } catch (e: Exception) {
            today
        }
        val daysElapsed = ChronoUnit.DAYS.between(start, today).toInt()
        if (daysElapsed >= 30) {
            val totalMins = state.monthLogs.values.sumOf { it.minutes }
            val activeDays = state.monthLogs.values.count { it.minutes > 0 }
            val totalViol = state.monthLogs.values.sumOf { it.violations }
            val bestDay = state.monthLogs.values.maxOfOrNull { it.minutes } ?: 0
            val archive = ArchivedMonth(
                cycleNumber = state.cycleNumber,
                startDate = state.cycleStartDate,
                endDate = start.plusDays(29).format(DateTimeFormatter.ISO_LOCAL_DATE),
                totalMinutes = totalMins,
                activeDays = activeDays,
                totalViolations = totalViol,
                bestDayMinutes = bestDay
            )
            val rolled = state.copy(
                cycleNumber = state.cycleNumber + 1,
                cycleStartDate = today.format(DateTimeFormatter.ISO_LOCAL_DATE),
                monthLogs = emptyMap(),
                sessionLogs = emptyList(),
                archivedMonths = listOf(archive) + state.archivedMonths
            )
            saveState(rolled)
            return rolled
        }
        return state
    }

    fun getCurrentCycleDay(state: AppState): Int {
        val today = LocalDate.now()
        val start = try {
            LocalDate.parse(state.cycleStartDate, DateTimeFormatter.ISO_LOCAL_DATE)
        } catch (e: Exception) {
            today
        }
        val diff = ChronoUnit.DAYS.between(start, today).toInt()
        return (diff + 1).coerceIn(1, 30)
    }

    fun saveState(state: AppState) {
        val j = JSONObject().apply {
            put("onboardingCompleted", state.onboardingCompleted)
            put("userName", state.userName)
            put("xp", state.xp)
            put("disciplineScore", state.disciplineScore)
            put("strictness", state.strictness.key)
            put("focusGuardEnabled", state.focusGuardEnabled)
            put("dailyGoalMinutes", state.dailyGoalMinutes)
            put("cycleNumber", state.cycleNumber)
            put("cycleStartDate", state.cycleStartDate)
            put("activeSubjectId", state.activeSubjectId)

            put("subjects", JSONArray().apply {
                state.subjects.forEach { s ->
                    put(JSONObject().apply {
                        put("id", s.id)
                        put("name", s.name)
                        put("colorHex", s.colorHex)
                        put("minutes", s.minutes)
                    })
                }
            })

            put("tasks", JSONArray().apply {
                state.tasks.forEach { t ->
                    put(JSONObject().apply {
                        put("id", t.id)
                        put("title", t.title)
                        put("subjectId", t.subjectId)
                        put("done", t.done)
                    })
                }
            })

            put("monthLogs", JSONObject().apply {
                state.monthLogs.forEach { (dayIdx, log) ->
                    put(dayIdx.toString(), JSONObject().apply {
                        put("dateIso", log.dateIso)
                        put("minutes", log.minutes)
                        put("sessions", log.sessions)
                        put("violations", log.violations)
                    })
                }
            })

            put("sessionLogs", JSONArray().apply {
                state.sessionLogs.takeLast(200).forEach { s ->
                    put(JSONObject().apply {
                        put("id", s.id)
                        put("dayIndex", s.dayIndex)
                        put("dateIso", s.dateIso)
                        put("subjectId", s.subjectId)
                        put("subjectName", s.subjectName)
                        put("startTime", s.startTime)
                        put("endTime", s.endTime)
                        put("durationMinutes", s.durationMinutes)
                        put("microGoal", s.microGoal)
                    })
                }
            })

            put("alarms", JSONArray().apply {
                state.alarms.forEach { a ->
                    put(JSONObject().apply {
                        put("id", a.id)
                        put("hour", a.hour)
                        put("minute", a.minute)
                        put("label", a.label)
                        put("enabled", a.enabled)
                        put("ringtoneUri", a.ringtoneUri)
                        put("ringtoneName", a.ringtoneName)
                    })
                }
            })

            put("archivedMonths", JSONArray().apply {
                state.archivedMonths.forEach { a ->
                    put(JSONObject().apply {
                        put("cycleNumber", a.cycleNumber)
                        put("startDate", a.startDate)
                        put("endDate", a.endDate)
                        put("totalMinutes", a.totalMinutes)
                        put("activeDays", a.activeDays)
                        put("totalViolations", a.totalViolations)
                        put("bestDayMinutes", a.bestDayMinutes)
                    })
                }
            })

            put("chatHistory", JSONArray().apply {
                state.chatHistory.takeLast(30).forEach { c ->
                    put(JSONObject().apply {
                        put("id", c.id)
                        put("isCoach", c.isCoach)
                        put("text", c.text)
                        put("showIgnitionAction", c.showIgnitionAction)
                    })
                }
            })

            put("notificationPrefs", JSONObject().apply {
                put("enabled", state.notificationPrefs.enabled)
                put("wakeHour", state.notificationPrefs.wakeHour)
                put("sleepHour", state.notificationPrefs.sleepHour)
                put("intervalHours", state.notificationPrefs.intervalHours)
                put("fixedHours", JSONArray().apply {
                    state.notificationPrefs.fixedHours.forEach { put(it) }
                })
                put("tauntOnZeroStudy", state.notificationPrefs.tauntOnZeroStudy)
                put("tauntOnLeaveApp", state.notificationPrefs.tauntOnLeaveApp)
            })
        }
        prefs.edit().putString(keyState, j.toString()).apply()
    }
}

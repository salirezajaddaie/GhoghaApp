package com.ghogha.app.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.ghogha.app.alarm.AlarmScheduler
import com.ghogha.app.data.*
import com.ghogha.app.notifications.NotificationHelper
import com.ghogha.app.notifications.PrayerScheduler
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter

class GhoghaViewModel(application: Application) : AndroidViewModel(application) {
    private val storage = StorageManager(application)
    private val timeFmt = DateTimeFormatter.ofPattern("HH:mm")

    private val _state = MutableStateFlow(storage.loadState())
    val state: StateFlow<AppState> = _state.asStateFlow()

    private val _timerMode = MutableStateFlow(TimerMode.POMODORO)
    val timerMode: StateFlow<TimerMode> = _timerMode.asStateFlow()

    private val _remainingSeconds = MutableStateFlow(TimerMode.POMODORO.minutes * 60)
    val remainingSeconds: StateFlow<Int> = _remainingSeconds.asStateFlow()

    private val _isRunning = MutableStateFlow(false)
    val isRunning: StateFlow<Boolean> = _isRunning.asStateFlow()

    private val _microGoal = MutableStateFlow("")
    val microGoal: StateFlow<String> = _microGoal.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    private val _showAbortDialog = MutableStateFlow(false)
    val showAbortDialog: StateFlow<Boolean> = _showAbortDialog.asStateFlow()

    private val _showIgnitionDoneDialog = MutableStateFlow(false)
    val showIgnitionDoneDialog: StateFlow<Boolean> = _showIgnitionDoneDialog.asStateFlow()

    private var timerJob: Job? = null
    private var lastLeaveViolationMs = 0L
    private var sessionStartTimeStr: String = ""

    init {
        NotificationHelper.createChannel(application)
        if (_state.value.onboardingCompleted) {
            NotificationHelper.scheduleReminders(application, _state.value.notificationPrefs)
            AlarmScheduler.rescheduleAll(application, _state.value.alarms)
            PrayerScheduler.scheduleAll(application, _state.value.prayerSettings)
        }
    }

    fun currentCycleDay(): Int = storage.getCurrentCycleDay(_state.value)
    fun todayLog(): DayLog {
        val idx = currentCycleDay()
        return _state.value.monthLogs[idx] ?: DayLog(idx, LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE))
    }
    fun sessionsForDay(dayIndex: Int): List<StudySessionLog> = _state.value.sessionLogs.filter { it.dayIndex == dayIndex }.reversed()

    fun getRankPrediction(): RankPredictionResult {
        val s = _state.value
        return RankPredictorEngine.predict(s.konkurProfile, s.disciplineScore, s.monthLogs, s.subjects)
    }

    fun setLanguage(lang: AppLanguage) {
        updateState { it.copy(language = lang) }
        showToast(if (lang == AppLanguage.FA) "زبان برنامه فارسی شد 🇮🇷" else "Language switched to English 🇬🇧")
    }

    fun setThemePreset(preset: AppThemePreset) {
        updateState { it.copy(themePreset = preset) }
        showToast(if (_state.value.language == AppLanguage.FA) "قالب رنگی تغییر کرد 🎨" else "Theme updated 🎨")
    }

    fun addSubjectWithCoeff(name: String, coeff: Int, colorHex: Long) {
        val c = name.trim(); if (c.isEmpty()) return
        updateState { it.copy(subjects = it.subjects + SubjectItem("sub-${System.currentTimeMillis()}", c, colorHex, 0, coeff.coerceIn(1, 4))) }
        showToast(if (_state.value.language == AppLanguage.FA) "درس «$c» (ضریب ${coeff.toFa()}) اضافه شد ✅" else "Subject '$c' (Coeff $coeff) added ✅")
    }

    fun updateSubject(id: String, newName: String, newCoeff: Int) {
        val c = newName.trim(); if (c.isEmpty()) return
        updateState { s -> s.copy(subjects = s.subjects.map { if (it.id == id) it.copy(name = c, coefficient = newCoeff.coerceIn(1, 4)) else it }) }
        showToast(if (_state.value.language == AppLanguage.FA) "درس ویرایش شد ✅" else "Subject updated ✅")
    }

    fun isCurrentlyAtWork(): Boolean {
        val w = _state.value.workSchedule
        if (!w.enabled) return false
        return LocalTime.now().hour in w.startHour until w.endHour
    }

    private fun updateState(transform: (AppState) -> AppState) {
        val next = transform(_state.value)
        _state.value = next
        storage.saveState(next)
    }

    fun showToast(msg: String) {
        _toastMessage.value = msg
        viewModelScope.launch { delay(3200); if (_toastMessage.value == msg) _toastMessage.value = null }
    }

    fun completeOnboarding(userName: String, strictness: StrictnessLevel, dailyGoalMins: Int, notifPrefs: NotificationPrefs) {
        updateState { it.copy(onboardingCompleted = true, userName = userName.ifBlank { "سرباز" }, strictness = strictness, dailyGoalMinutes = dailyGoalMins.coerceIn(30, 720), notificationPrefs = notifPrefs) }
        NotificationHelper.scheduleReminders(getApplication(), notifPrefs)
        PrayerScheduler.scheduleAll(getApplication(), _state.value.prayerSettings)
        showToast("اتاق فرمان آماده شد! با آرامش و قدرت شروع کن 🌿")
    }

    fun updateNotificationPrefs(prefs: NotificationPrefs) { updateState { it.copy(notificationPrefs = prefs) }; NotificationHelper.scheduleReminders(getApplication(), prefs); showToast("تنظیمات نوتیفیکیشن ذخیره شد ✅") }

    fun sendTestNotificationNow() {
        val s = _state.value; val log = todayLog()
        val (title, body) = SarcasmEngine.notificationMessage(s.strictness, log.minutes, s.dailyGoalMinutes, log.violations, s.userName)
        NotificationHelper.showNotification(getApplication(), title, body, id = 3001)
        showToast("نوتیفیکیشن تستی ارسال شد 🔔")
    }

    fun updateKonkurProfile(profile: KonkurProfile) { updateState { it.copy(konkurProfile = profile) }; showToast("اطلاعات کنکور و پیش‌بینی رتبه به‌روزرسانی شد 📊") }
    fun updateWorkSchedule(schedule: WorkSchedule) { updateState { it.copy(workSchedule = schedule) }; showToast("برنامه کاری ذخیره شد 💼") }

    fun addPersonalReminder(title: String, hour: Int, minute: Int) {
        val clean = title.trim(); if (clean.isEmpty()) return
        val nextId = (_state.value.personalReminders.maxOfOrNull { it.id } ?: 1) + 1
        val item = PersonalReminder(nextId, clean, hour, minute, false)
        updateState { it.copy(personalReminders = listOf(item) + it.personalReminders) }
        PrayerScheduler.schedulePersonalReminder(getApplication(), item)
        showToast("یادآور «$clean» ثبت شد 📌")
    }

    fun togglePersonalReminder(id: Int) {
        var updatedItem: PersonalReminder? = null
        updateState { s -> s.copy(personalReminders = s.personalReminders.map { r -> if (r.id == id) { val u = r.copy(done = !r.done); updatedItem = u; u } else r }) }
        updatedItem?.let { PrayerScheduler.schedulePersonalReminder(getApplication(), it) }
    }

    fun deletePersonalReminder(id: Int) {
        PrayerScheduler.cancelPersonalReminder(getApplication(), id)
        updateState { s -> s.copy(personalReminders = s.personalReminders.filterNot { it.id == id }) }
    }

    fun updatePrayerSettings(settings: PrayerSettings) {
        updateState { it.copy(prayerSettings = settings) }
        PrayerScheduler.scheduleAll(getApplication(), settings)
        showToast("اوقات شرعی به وقت ${settings.city.titleFa} تنظیم شد 🕌")
    }

    fun addAlarm(hour: Int, minute: Int, label: String, ringtoneUri: String, ringtoneName: String) {
        val nextId = ((_state.value.alarms.maxOfOrNull { it.id } ?: 100) + 1)
        val alarm = AlarmItem(nextId, hour, minute, label.ifBlank { "بیدارباش مطالعه" }, true, ringtoneUri, ringtoneName)
        updateState { it.copy(alarms = it.alarms + alarm) }
        AlarmScheduler.scheduleAlarm(getApplication(), alarm)
        showToast("آلارم تنظیم شد ⏰")
    }

    fun toggleAlarm(alarmId: Int, enabled: Boolean) {
        var target: AlarmItem? = null
        updateState { s -> s.copy(alarms = s.alarms.map { a -> if (a.id == alarmId) { val u = a.copy(enabled = enabled); target = u; u } else a }) }
        target?.let { if (enabled) AlarmScheduler.scheduleAlarm(getApplication(), it) else AlarmScheduler.cancelAlarm(getApplication(), it.id) }
    }

    fun deleteAlarm(alarmId: Int) { AlarmScheduler.cancelAlarm(getApplication(), alarmId); updateState { s -> s.copy(alarms = s.alarms.filterNot { it.id == alarmId }) } }
    fun setStrictness(level: StrictnessLevel) { updateState { it.copy(strictness = level) }; showToast("سطح سختگیری: ${level.titleFa}") }
    fun toggleFocusGuard(enabled: Boolean) { updateState { it.copy(focusGuardEnabled = enabled) } }
    fun setActiveSubject(id: String) { updateState { it.copy(activeSubjectId = id) } }
    fun setMicroGoal(text: String) { _microGoal.value = text }

    fun selectTimerMode(mode: TimerMode) {
        if (_isRunning.value && !_timerMode.value.isBreak) { _showAbortDialog.value = true; return }
        stopTimerInternal(); _timerMode.value = mode; _remainingSeconds.value = mode.minutes * 60
    }

    fun startTwoMinuteIgnition() {
        if (_isRunning.value && !_timerMode.value.isBreak) { showToast("الان در حال تمرکز هستی! ادامه بده 🌿"); return }
        stopTimerInternal(); _timerMode.value = TimerMode.IGNITION; _remainingSeconds.value = TimerMode.IGNITION.minutes * 60; startTimerInternal()
        showToast("موتور ۲ دقیقه‌ای روشن شد! فقط شروع کن ⚡")
    }

    fun onStartOrAbortClick() {
        if (_isRunning.value) { if (_timerMode.value.isBreak) stopTimerInternal() else _showAbortDialog.value = true; return }
        if ((_timerMode.value == TimerMode.POMODORO || _timerMode.value == TimerMode.KONKUR) && _microGoal.value.isBlank()) {
            showToast("⛔ اول تعهد این جلسه را بنویس تا تایمر قفل و باز شود!"); return
        }
        startTimerInternal()
    }

    private fun startTimerInternal() {
        if (_isRunning.value) return
        _isRunning.value = true; sessionStartTimeStr = LocalTime.now().format(timeFmt)
        timerJob = viewModelScope.launch {
            while (_remainingSeconds.value > 0 && _isRunning.value) { delay(1000); _remainingSeconds.value = (_remainingSeconds.value - 1).coerceAtLeast(0) }
            if (_remainingSeconds.value == 0 && _isRunning.value) onSessionCompleted()
        }
    }

    private fun stopTimerInternal() { _isRunning.value = false; timerJob?.cancel(); timerJob = null }
    fun dismissAbortDialog() { _showAbortDialog.value = false }
    fun dismissIgnitionDialog() { _showIgnitionDoneDialog.value = false }

    fun confirmStrictAbort() {
        val mult = _state.value.strictness.penaltyMultiplier; val xpPen = (20 * mult).toInt(); val discPen = (10 * mult).toInt()
        stopTimerInternal(); _remainingSeconds.value = _timerMode.value.minutes * 60; _showAbortDialog.value = false
        val dayIdx = currentCycleDay(); val curLog = todayLog()
        updateState { s ->
            val updatedLogs = s.monthLogs.toMutableMap(); updatedLogs[dayIdx] = curLog.copy(violations = curLog.violations + 1)
            s.copy(xp = (s.xp - xpPen).coerceAtLeast(0), disciplineScore = (s.disciplineScore - discPen).coerceAtLeast(0), monthLogs = updatedLogs)
        }
        showToast("جلسه لغو شد! -${xpPen.toFa()} XP جریمه ثبت شد ⛔")
    }

    fun onAppBackgrounded() {
        val s = _state.value
        if (!_isRunning.value || _timerMode.value.isBreak || !s.focusGuardEnabled) return
        val now = System.currentTimeMillis(); if (now - lastLeaveViolationMs < 4000L) return; lastLeaveViolationMs = now
        val mult = s.strictness.penaltyMultiplier; val xpPen = (15 * mult).toInt(); val discPen = (8 * mult).toInt()
        val dayIdx = currentCycleDay(); val curLog = todayLog()
        updateState { st ->
            val updatedLogs = st.monthLogs.toMutableMap(); updatedLogs[dayIdx] = curLog.copy(violations = curLog.violations + 1)
            st.copy(xp = (st.xp - xpPen).coerceAtLeast(0), disciplineScore = (st.disciplineScore - discPen).coerceAtLeast(0), monthLogs = updatedLogs)
        }
        if (s.notificationPrefs.tauntOnLeaveApp) {
            val (title, body) = SarcasmEngine.leaveAppTaunt(s.strictness, xpPen)
            NotificationHelper.showNotification(getApplication(), title, body, id = 4001)
        }
    }

    private fun onSessionCompleted() {
        stopTimerInternal(); val mode = _timerMode.value
        if (mode.isBreak) { _timerMode.value = TimerMode.POMODORO; _remainingSeconds.value = TimerMode.POMODORO.minutes * 60; showToast("استراحت تمام شد! 🌿"); return }
        val mins = mode.minutes; val dayIdx = currentCycleDay(); val curLog = todayLog()
        val xpGain = if (mode == TimerMode.IGNITION) 15 else mins * 2
        val endTimeStr = LocalTime.now().format(timeFmt)
        val startStr = sessionStartTimeStr.ifBlank { LocalTime.now().minusMinutes(mins.toLong()).format(timeFmt) }
        val goalSnapshot = _microGoal.value.trim()
        updateState { s ->
            val activeSub = s.subjects.firstOrNull { it.id == s.activeSubjectId } ?: s.subjects.first()
            val updatedLogs = s.monthLogs.toMutableMap(); updatedLogs[dayIdx] = curLog.copy(minutes = curLog.minutes + mins, sessions = curLog.sessions + 1)
            val updatedSubjects = s.subjects.map { sub -> if (sub.id == activeSub.id) sub.copy(minutes = sub.minutes + mins) else sub }
            val newSession = StudySessionLog("sess-${System.currentTimeMillis()}", dayIdx, LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE), activeSub.id, activeSub.name, startStr, endTimeStr, mins, goalSnapshot)
            s.copy(xp = s.xp + xpGain, disciplineScore = (s.disciplineScore + if (mode == TimerMode.IGNITION) 3 else 6).coerceAtMost(100), monthLogs = updatedLogs, subjects = updatedSubjects, sessionLogs = s.sessionLogs + newSession)
        }
        _remainingSeconds.value = mode.minutes * 60; _microGoal.value = ""
        NotificationHelper.showNotification(getApplication(), "🌿 جلسه ${mins.toFa()} دقیقه‌ای تکمیل شد!", "از ${startStr.toFaDigits()} تا ${endTimeStr.toFaDigits()} ثبت شد", id = 5001)
        showToast("🌿 ${mins.toFa()} دقیقه ثبت شد")
        if (mode == TimerMode.IGNITION) _showIgnitionDoneDialog.value = true
    }

    fun continueFromIgnition(nextMode: TimerMode) { _showIgnitionDoneDialog.value = false; _timerMode.value = nextMode; _remainingSeconds.value = nextMode.minutes * 60; startTimerInternal() }

    fun setGeminiApiKey(key: String) {
        updateState { it.copy(geminiApiKey = key.trim()) }
        showToast("کلید هوش مصنوعی ذخیره شد 🤖")
    }

    fun sendChatMessage(text: String) {
        val clean = text.trim(); if (clean.isEmpty()) return
        val s = _state.value; val log = todayLog(); val pred = getRankPrediction()
        val userMsg = ChatMessage("u-${System.currentTimeMillis()}", false, clean)
        updateState { it.copy(chatHistory = it.chatHistory + userMsg) }
        viewModelScope.launch {
            val aiReply = GeminiAiClient.askCoach(s.geminiApiKey, clean, s, log.minutes, log.violations, pred.daysRemaining, pred.projectedLikelyRank)
            val finalReply = aiReply ?: SarcasmEngine.replyToUser(clean, s, log.minutes, log.violations, pred.daysRemaining, pred.projectedLikelyRank)
            val coachMsg = ChatMessage("c-${System.currentTimeMillis() + 1}", true, finalReply, showIgnitionAction = true)
            updateState { it.copy(chatHistory = it.chatHistory + coachMsg) }
        }
    }

    fun addSubject(name: String, colorHex: Long) { val c = name.trim(); if (c.isNotEmpty()) updateState { it.copy(subjects = it.subjects + SubjectItem("sub-${System.currentTimeMillis()}", c, colorHex, 0)) } }
    fun deleteSubject(id: String) { if (_state.value.subjects.size > 1) updateState { s -> val r = s.subjects.filterNot { it.id == id }; s.copy(subjects = r, activeSubjectId = if (s.activeSubjectId == id) r.first().id else s.activeSubjectId) } }
    fun addTask(title: String, subjectId: String) { val c = title.trim(); if (c.isNotEmpty()) updateState { it.copy(tasks = listOf(TaskItem("t-${System.currentTimeMillis()}", c, subjectId, false)) + it.tasks) } }
    fun toggleTask(id: String) { updateState { s -> var d = 0; val u = s.tasks.map { t -> if (t.id == id) { val nd = !t.done; d = if (nd) 25 else -25; t.copy(done = nd) } else t }; s.copy(tasks = u, xp = (s.xp + d).coerceAtLeast(0)) } }
    fun deleteTask(id: String) { updateState { s -> s.copy(tasks = s.tasks.filterNot { it.id == id }) } }
    fun archiveAndStartNewMonth() {
        val s = _state.value; val todayStr = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)
        val arch = ArchivedMonth(s.cycleNumber, s.cycleStartDate, todayStr, s.monthLogs.values.sumOf { it.minutes }, s.monthLogs.values.count { it.minutes > 0 }, s.monthLogs.values.sumOf { it.violations }, s.monthLogs.values.maxOfOrNull { it.minutes } ?: 0)
        updateState { it.copy(cycleNumber = it.cycleNumber + 1, cycleStartDate = todayStr, monthLogs = emptyMap(), sessionLogs = emptyList(), archivedMonths = listOf(arch) + it.archivedMonths) }
        showToast("دوره ماهانه جدید از روز ۱ شروع شد! 🔄")
    }
}

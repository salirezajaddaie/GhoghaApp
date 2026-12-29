package com.ghogha.app.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.ghogha.app.alarm.AlarmScheduler
import com.ghogha.app.data.*
import com.ghogha.app.notifications.NotificationHelper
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
        }
    }

    fun currentCycleDay(): Int = storage.getCurrentCycleDay(_state.value)

    fun todayLog(): DayLog {
        val idx = currentCycleDay()
        return _state.value.monthLogs[idx] ?: DayLog(
            dayIndex = idx,
            dateIso = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)
        )
    }

    fun sessionsForDay(dayIndex: Int): List<StudySessionLog> =
        _state.value.sessionLogs.filter { it.dayIndex == dayIndex }.reversed()

    private fun updateState(transform: (AppState) -> AppState) {
        val next = transform(_state.value)
        _state.value = next
        storage.saveState(next)
    }

    fun showToast(msg: String) {
        _toastMessage.value = msg
        viewModelScope.launch {
            delay(3200)
            if (_toastMessage.value == msg) _toastMessage.value = null
        }
    }

    fun completeOnboarding(
        userName: String,
        strictness: StrictnessLevel,
        dailyGoalMins: Int,
        notifPrefs: NotificationPrefs
    ) {
        updateState {
            it.copy(
                onboardingCompleted = true,
                userName = userName.ifBlank { "سرباز" },
                strictness = strictness,
                dailyGoalMinutes = dailyGoalMins.coerceIn(30, 720),
                notificationPrefs = notifPrefs
            )
        }
        NotificationHelper.scheduleReminders(getApplication(), notifPrefs)
        showToast("اتاق فرمان آماده شد! با آرامش و قدرت شروع کن 🌿")
    }

    fun updateNotificationPrefs(prefs: NotificationPrefs) {
        updateState { it.copy(notificationPrefs = prefs) }
        NotificationHelper.scheduleReminders(getApplication(), prefs)
        showToast("تنظیمات نوتیفیکیشن ذخیره شد ✅")
    }

    fun sendTestNotificationNow() {
        val s = _state.value
        val log = todayLog()
        val (title, body) = SarcasmEngine.notificationMessage(
            strictness = s.strictness,
            todayMinutes = log.minutes,
            goalMinutes = s.dailyGoalMinutes,
            violations = log.violations,
            userName = s.userName
        )
        NotificationHelper.showNotification(getApplication(), title, body, id = 3001)
        showToast("نوتیفیکیشن تستی ارسال شد 🔔")
    }

    // Alarm management
    fun addAlarm(hour: Int, minute: Int, label: String, ringtoneUri: String, ringtoneName: String) {
        val nextId = ((_state.value.alarms.maxOfOrNull { it.id } ?: 100) + 1)
        val alarm = AlarmItem(
            id = nextId,
            hour = hour,
            minute = minute,
            label = label.ifBlank { "بیدارباش مطالعه" },
            enabled = true,
            ringtoneUri = ringtoneUri,
            ringtoneName = ringtoneName
        )
        updateState { it.copy(alarms = it.alarms + alarm) }
        AlarmScheduler.scheduleAlarm(getApplication(), alarm)
        val tStr = "${hour.toString().padStart(2, '0')}:${minute.toString().padStart(2, '0')}".toFaDigits()
        showToast("آلارم برای ساعت $tStr تنظیم شد ⏰")
    }

    fun toggleAlarm(alarmId: Int, enabled: Boolean) {
        var target: AlarmItem? = null
        updateState { s ->
            val updated = s.alarms.map { a ->
                if (a.id == alarmId) {
                    val u = a.copy(enabled = enabled)
                    target = u
                    u
                } else a
            }
            s.copy(alarms = updated)
        }
        target?.let {
            if (enabled) AlarmScheduler.scheduleAlarm(getApplication(), it)
            else AlarmScheduler.cancelAlarm(getApplication(), it.id)
        }
    }

    fun deleteAlarm(alarmId: Int) {
        AlarmScheduler.cancelAlarm(getApplication(), alarmId)
        updateState { s -> s.copy(alarms = s.alarms.filterNot { it.id == alarmId }) }
        showToast("آلارم حذف شد")
    }

    fun setStrictness(level: StrictnessLevel) {
        updateState { it.copy(strictness = level) }
        showToast("سطح سختگیری: ${level.titleFa}")
    }

    fun toggleFocusGuard(enabled: Boolean) {
        updateState { it.copy(focusGuardEnabled = enabled) }
    }

    fun setActiveSubject(id: String) {
        updateState { it.copy(activeSubjectId = id) }
    }

    fun setMicroGoal(text: String) {
        _microGoal.value = text
    }

    fun selectTimerMode(mode: TimerMode) {
        if (_isRunning.value && !_timerMode.value.isBreak) {
            _showAbortDialog.value = true
            return
        }
        stopTimerInternal()
        _timerMode.value = mode
        _remainingSeconds.value = mode.minutes * 60
    }

    fun startTwoMinuteIgnition() {
        if (_isRunning.value && !_timerMode.value.isBreak) {
            showToast("الان در حال تمرکز هستی! ادامه بده 🌿")
            return
        }
        stopTimerInternal()
        _timerMode.value = TimerMode.IGNITION
        _remainingSeconds.value = TimerMode.IGNITION.minutes * 60
        startTimerInternal()
        showToast("موتور ۲ دقیقه‌ای روشن شد! فقط شروع کن ⚡")
    }

    fun onStartOrAbortClick() {
        if (_isRunning.value) {
            if (_timerMode.value.isBreak) {
                stopTimerInternal()
            } else {
                _showAbortDialog.value = true
            }
            return
        }
        if ((_timerMode.value == TimerMode.POMODORO || _timerMode.value == TimerMode.KONKUR)
            && _microGoal.value.isBlank()
        ) {
            showToast("⛔ اول تعهد این جلسه را بنویس تا تایمر قفل و باز شود!")
            return
        }
        startTimerInternal()
    }

    private fun startTimerInternal() {
        if (_isRunning.value) return
        _isRunning.value = true
        sessionStartTimeStr = LocalTime.now().format(timeFmt)
        timerJob = viewModelScope.launch {
            while (_remainingSeconds.value > 0 && _isRunning.value) {
                delay(1000)
                _remainingSeconds.value = (_remainingSeconds.value - 1).coerceAtLeast(0)
            }
            if (_remainingSeconds.value == 0 && _isRunning.value) {
                onSessionCompleted()
            }
        }
    }

    private fun stopTimerInternal() {
        _isRunning.value = false
        timerJob?.cancel()
        timerJob = null
    }

    fun dismissAbortDialog() {
        _showAbortDialog.value = false
    }

    fun dismissIgnitionDialog() {
        _showIgnitionDoneDialog.value = false
    }

    fun confirmStrictAbort() {
        val mult = _state.value.strictness.penaltyMultiplier
        val xpPen = (20 * mult).toInt()
        val discPen = (10 * mult).toInt()
        stopTimerInternal()
        _remainingSeconds.value = _timerMode.value.minutes * 60
        _showAbortDialog.value = false

        val dayIdx = currentCycleDay()
        val curLog = todayLog()
        updateState { s ->
            val updatedLogs = s.monthLogs.toMutableMap()
            updatedLogs[dayIdx] = curLog.copy(violations = curLog.violations + 1)
            val msg = ChatMessage(
                id = "abort-${System.currentTimeMillis()}",
                isCoach = true,
                text = "رسماً اعتراف کردی تسلیم تنبلی شدی! -${xpPen.toFa()} XP و -${discPen.toFa()}٪ انضباط جریمه شدی. هر وقت آماده بودی دکمه ۲ دقیقه‌ای اینجاست.",
                showIgnitionAction = true
            )
            s.copy(
                xp = (s.xp - xpPen).coerceAtLeast(0),
                disciplineScore = (s.disciplineScore - discPen).coerceAtLeast(0),
                monthLogs = updatedLogs,
                chatHistory = s.chatHistory + msg
            )
        }
        showToast("جلسه لغو شد! -${xpPen.toFa()} XP جریمه ثبت شد ⛔")
    }

    fun onAppBackgrounded() {
        val s = _state.value
        if (!_isRunning.value || _timerMode.value.isBreak || !s.focusGuardEnabled) return
        val now = System.currentTimeMillis()
        if (now - lastLeaveViolationMs < 4000L) return
        lastLeaveViolationMs = now

        val mult = s.strictness.penaltyMultiplier
        val xpPen = (15 * mult).toInt()
        val discPen = (8 * mult).toInt()
        val dayIdx = currentCycleDay()
        val curLog = todayLog()

        updateState { st ->
            val updatedLogs = st.monthLogs.toMutableMap()
            updatedLogs[dayIdx] = curLog.copy(violations = curLog.violations + 1)
            val msg = ChatMessage(
                id = "viol-${System.currentTimeMillis()}",
                isCoach = true,
                text = "🚨 مچت رو گرفتم! وسط جلسه تمرکز از برنامه خارج شدی. جریمه -${xpPen.toFa()} XP ثبت شد. برگرد سر درست!"
            )
            st.copy(
                xp = (st.xp - xpPen).coerceAtLeast(0),
                disciplineScore = (st.disciplineScore - discPen).coerceAtLeast(0),
                monthLogs = updatedLogs,
                chatHistory = st.chatHistory + msg
            )
        }

        if (s.notificationPrefs.tauntOnLeaveApp) {
            val (title, body) = SarcasmEngine.leaveAppTaunt(s.strictness, xpPen)
            NotificationHelper.showNotification(getApplication(), title, body, id = 4001)
        }
    }

    private fun onSessionCompleted() {
        stopTimerInternal()
        val mode = _timerMode.value
        if (mode.isBreak) {
            _timerMode.value = TimerMode.POMODORO
            _remainingSeconds.value = TimerMode.POMODORO.minutes * 60
            showToast("استراحت تمام شد! با آرامش برگرد سر درس 🌿")
            return
        }

        val mins = mode.minutes
        val dayIdx = currentCycleDay()
        val curLog = todayLog()
        val xpGain = if (mode == TimerMode.IGNITION) 15 else mins * 2
        val endTimeStr = LocalTime.now().format(timeFmt)
        val startStr = sessionStartTimeStr.ifBlank { LocalTime.now().minusMinutes(mins.toLong()).format(timeFmt) }
        val goalSnapshot = _microGoal.value.trim()

        updateState { s ->
            val activeSub = s.subjects.firstOrNull { it.id == s.activeSubjectId } ?: s.subjects.first()
            val updatedLogs = s.monthLogs.toMutableMap()
            updatedLogs[dayIdx] = curLog.copy(
                minutes = curLog.minutes + mins,
                sessions = curLog.sessions + 1
            )
            val updatedSubjects = s.subjects.map { sub ->
                if (sub.id == activeSub.id) sub.copy(minutes = sub.minutes + mins) else sub
            }
            val newSession = StudySessionLog(
                id = "sess-${System.currentTimeMillis()}",
                dayIndex = dayIdx,
                dateIso = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE),
                subjectId = activeSub.id,
                subjectName = activeSub.name,
                startTime = startStr,
                endTime = endTimeStr,
                durationMinutes = mins,
                microGoal = goalSnapshot
            )
            s.copy(
                xp = s.xp + xpGain,
                disciplineScore = (s.disciplineScore + if (mode == TimerMode.IGNITION) 3 else 6).coerceAtMost(100),
                monthLogs = updatedLogs,
                subjects = updatedSubjects,
                sessionLogs = s.sessionLogs + newSession
            )
        }

        _remainingSeconds.value = mode.minutes * 60
        _microGoal.value = ""
        NotificationHelper.showNotification(
            getApplication(),
            "🌿 جلسه ${mins.toFa()} دقیقه‌ای تکمیل شد!",
            "از ${startStr.toFaDigits()} تا ${endTimeStr.toFaDigits()} ثبت شد (+${xpGain.toFa()} XP)",
            id = 5001
        )
        showToast("🌿 ${mins.toFa()} دقیقه (${startStr.toFaDigits()} تا ${endTimeStr.toFaDigits()}) ثبت شد")
        if (mode == TimerMode.IGNITION) {
            _showIgnitionDoneDialog.value = true
        }
    }

    fun continueFromIgnition(nextMode: TimerMode) {
        _showIgnitionDoneDialog.value = false
        _timerMode.value = nextMode
        _remainingSeconds.value = nextMode.minutes * 60
        if (_microGoal.value.isBlank()) _microGoal.value = "ادامه مستقیم از استارت ۲ دقیقه‌ای"
        startTimerInternal()
    }

    fun sendChatMessage(text: String) {
        val clean = text.trim()
        if (clean.isEmpty()) return
        val s = _state.value
        val log = todayLog()
        val userMsg = ChatMessage(id = "u-${System.currentTimeMillis()}", isCoach = false, text = clean)
        val reply = SarcasmEngine.replyToUser(
            input = clean,
            strictness = s.strictness,
            todayMinutes = log.minutes,
            goalMinutes = s.dailyGoalMinutes,
            discipline = s.disciplineScore,
            violations = log.violations
        )
        val coachMsg = ChatMessage(
            id = "c-${System.currentTimeMillis() + 1}",
            isCoach = true,
            text = reply,
            showIgnitionAction = true
        )
        updateState { it.copy(chatHistory = it.chatHistory + userMsg + coachMsg) }
    }

    fun addSubject(name: String, colorHex: Long) {
        val clean = name.trim()
        if (clean.isEmpty()) return
        val item = SubjectItem("sub-${System.currentTimeMillis()}", clean, colorHex, 0)
        updateState { it.copy(subjects = it.subjects + item) }
        showToast("درس «$clean» اضافه شد ✅")
    }

    fun deleteSubject(id: String) {
        if (_state.value.subjects.size <= 1) {
            showToast("حداقل یک درس باید بماند!")
            return
        }
        updateState { s ->
            val rem = s.subjects.filterNot { it.id == id }
            s.copy(
                subjects = rem,
                activeSubjectId = if (s.activeSubjectId == id) rem.first().id else s.activeSubjectId
            )
        }
    }

    fun addTask(title: String, subjectId: String) {
        val clean = title.trim()
        if (clean.isEmpty()) return
        val task = TaskItem("t-${System.currentTimeMillis()}", clean, subjectId, false)
        updateState { it.copy(tasks = listOf(task) + it.tasks) }
    }

    fun toggleTask(id: String) {
        updateState { s ->
            var deltaXp = 0
            val updated = s.tasks.map { t ->
                if (t.id == id) {
                    val nowDone = !t.done
                    deltaXp = if (nowDone) 25 else -25
                    t.copy(done = nowDone)
                } else t
            }
            s.copy(
                tasks = updated,
                xp = (s.xp + deltaXp).coerceAtLeast(0),
                disciplineScore = if (deltaXp > 0) (s.disciplineScore + 2).coerceAtMost(100) else s.disciplineScore
            )
        }
    }

    fun deleteTask(id: String) {
        updateState { s -> s.copy(tasks = s.tasks.filterNot { it.id == id }) }
    }

    fun archiveAndStartNewMonth() {
        val s = _state.value
        val totalMins = s.monthLogs.values.sumOf { it.minutes }
        val activeDays = s.monthLogs.values.count { it.minutes > 0 }
        val totalViol = s.monthLogs.values.sumOf { it.violations }
        val bestDay = s.monthLogs.values.maxOfOrNull { it.minutes } ?: 0
        val todayStr = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)
        val arch = ArchivedMonth(
            cycleNumber = s.cycleNumber,
            startDate = s.cycleStartDate,
            endDate = todayStr,
            totalMinutes = totalMins,
            activeDays = activeDays,
            totalViolations = totalViol,
            bestDayMinutes = bestDay
        )
        updateState {
            it.copy(
                cycleNumber = it.cycleNumber + 1,
                cycleStartDate = todayStr,
                monthLogs = emptyMap(),
                sessionLogs = emptyList(),
                archivedMonths = listOf(arch) + it.archivedMonths
            )
        }
        showToast("دوره ماهانه جدید (ماه ${_state.value.cycleNumber.toFa()}) از روز ۱ شروع شد! 🔄")
    }
}

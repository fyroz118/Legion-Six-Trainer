package ai.venice.legionsix

import android.app.Application
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.speech.tts.TextToSpeech
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import ai.venice.legionsix.data.*
import ai.venice.legionsix.runner.KeepAliveService
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.Locale

data class RunState(
    val steps: List<Step>,
    val index: Int,
    val remaining: Int,
    val paused: Boolean,
    val title: String,
    val key: String,
    val block: Int,
    val week: Int,
    val finished: Boolean = false
) {
    val current: Step get() = steps[index]
    val next: Step? get() = steps.getOrNull(index + 1)
    val progress: Float get() = index.toFloat() / steps.size.coerceAtLeast(1)
}

class AppViewModel(app: Application) : AndroidViewModel(app) {

    private val prefs = Prefs(app)

    private val _state = MutableStateFlow(prefs.load())
    val state: StateFlow<AppState> = _state.asStateFlow()

    private val _runner = MutableStateFlow<RunState?>(null)
    val runner: StateFlow<RunState?> = _runner.asStateFlow()

    private var timerJob: Job? = null
    private var tts: TextToSpeech? = null
    private var ttsReady = false
    private val tone = ToneGenerator(AudioManager.STREAM_MUSIC, 70)

    init {
        tts = TextToSpeech(app) { status ->
            ttsReady = status == TextToSpeech.SUCCESS
            if (ttsReady) tts?.language = Locale.UK
        }
    }

    private fun update(block: (AppState) -> AppState) {
        _state.value = block(_state.value)
        prefs.save(_state.value)
    }

    fun completeOnboarding() = update { it.copy(onboarded = true) }
    fun setBlock(b: Int) = update { it.copy(block = b, week = 1, dayOverride = null) }
    fun setWeek(w: Int) = update { it.copy(week = w.coerceIn(1, 12)) }
    fun setDay(d: String?) = update { it.copy(dayOverride = d) }
    fun toggleFloor() = update { it.copy(floor = !it.floor) }
    fun togglePartner() = update { it.copy(partner = !it.partner) }
    fun toggleVoice() = update { it.copy(voice = !it.voice) }
    fun toggleSound() = update { it.copy(sound = !it.sound) }

    fun sessionsFor(day: String): List<String> {
        val s = _state.value
        val table = Program.schedule.getValue(s.block)
        return if (s.floor) {
            if (day == "mon" || day == "thu") table[day] ?: emptyList() else emptyList()
        } else table[day] ?: emptyList()
    }

    fun addLog(key: String, rpe: Int, note: String) {
        val s = _state.value
        val entry = LogEntry(
            id = System.currentTimeMillis(),
            time = System.currentTimeMillis(),
            key = key,
            name = Program.names[key] ?: key,
            block = s.block,
            week = s.week,
            rpe = rpe,
            note = note,
            floor = s.floor
        )
        update { it.copy(logs = listOf(entry) + it.logs) }
    }

    fun deleteLog(id: Long) = update { st -> st.copy(logs = st.logs.filterNot { it.id == id }) }
    fun clearLogs() = update { it.copy(logs = emptyList()) }

    fun toggleGate(gate: Int, index: Int) {
        update { st ->
            val cur = st.gates[gate] ?: emptyList()
            val list = cur.toMutableList()
            while (list.size <= index) list += false
            list[index] = !list[index]
            st.copy(gates = st.gates + (gate to list))
        }
    }

    fun start(key: String) {
        val s = _state.value
        val steps = SessionBuilder.build(s.block, s.week, key, s.partner)
        if (steps.isEmpty()) return
        val title = Program.names[key] ?: key
        _runner.value = RunState(steps, 0, steps[0].secs, false, title, key, s.block, s.week)
        KeepAliveService.start(getApplication(), title)
        enter(0)
    }

    private fun enter(i: Int) {
        timerJob?.cancel()
        val r = _runner.value ?: return
        val step = r.steps[i]
        _runner.value = r.copy(index = i, remaining = step.secs, paused = false, finished = false)

        when (step.kind) {
            Kind.WORK -> {
                speak((step.set?.let { "Set $it. " } ?: "") + step.title + ". " + step.detail)
                if (step.secs > 0) runTimer()
            }
            Kind.REST -> {
                speak(if (step.secs >= 60) "Rest. ${step.secs / 60} minutes." else "Rest. ${step.secs} seconds.")
                runTimer()
            }
            Kind.NOTE -> speak(step.title + ". " + step.detail)
        }
    }

    private fun runTimer() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1000)
                val r = _runner.value ?: return@launch
                if (r.paused) continue
                val left = r.remaining - 1
                if (left in 1..3) beep()
                if (left <= 0) {
                    _runner.value = r.copy(remaining = 0)
                    buzz()
                    next()
                    return@launch
                }
                _runner.value = r.copy(remaining = left)
            }
        }
    }

    fun togglePause() {
        val r = _runner.value ?: return
        val paused = !r.paused
        _runner.value = r.copy(paused = paused)
        if (!paused) runTimer()
    }

    fun next() {
        val r = _runner.value ?: return
        if (r.index >= r.steps.lastIndex) { finish(); return }
        enter(r.index + 1)
    }

    fun prev() {
        val r = _runner.value ?: return
        if (r.index > 0) enter(r.index - 1)
    }

    fun finish() {
        timerJob?.cancel()
        _runner.value = _runner.value?.copy(finished = true)
        speak("Session complete.")
    }

    fun exit() {
        timerJob?.cancel()
        _runner.value = null
        tts?.stop()
        KeepAliveService.stop(getApplication())
    }

    private fun speak(text: String) {
        if (!_state.value.voice || !ttsReady) return
        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "l6")
    }

    private fun beep() {
        if (!_state.value.sound) return
        runCatching { tone.startTone(ToneGenerator.TONE_PROP_BEEP, 70) }
    }

    private fun buzz() {
        if (!_state.value.sound) return
        runCatching {
            val v: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                getApplication<Application>().getSystemService(VibratorManager::class.java).defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                getApplication<Application>().getSystemService(Vibrator::class.java)
            }
            v?.vibrate(VibrationEffect.createWaveform(longArrayOf(0, 60, 40, 60), -1))
        }
    }

    override fun onCleared() {
        timerJob?.cancel()
        tts?.shutdown()
        tone.release()
        KeepAliveService.stop(getApplication())
    }
}

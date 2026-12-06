package com.nvemuri.parallelnotes.audio

import android.app.Application
import android.media.MediaRecorder
import android.os.Build
import android.os.SystemClock
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.io.File
import kotlin.math.log10

enum class RecorderState { IDLE, RECORDING, PAUSED }

/**
 * Microphone recording for a note, driving the recorder UI: state, elapsed time and a rolling
 * level history for the waveform.
 *
 * In-process MediaRecorder only — no foreground service yet (that's Phase 3), so Android may
 * stop the recording if the app sits in the background for long. Audio is written as
 * 16 kHz mono AAC (.m4a) at 32 kbps to files/recordings/, matching the pipeline's target
 * encoding. Nothing uploads or transcribes it yet.
 */
class RecorderViewModel(application: Application) : AndroidViewModel(application) {

    private val _state = MutableStateFlow(RecorderState.IDLE)
    val state: StateFlow<RecorderState> = _state.asStateFlow()

    private val _elapsedMs = MutableStateFlow(0L)
    val elapsedMs: StateFlow<Long> = _elapsedMs.asStateFlow()

    /** Recent input levels, 0..1, oldest first; one sample per [SAMPLE_MS]. */
    private val _levels = MutableStateFlow(List(LEVEL_HISTORY) { 0f })
    val levels: StateFlow<List<Float>> = _levels.asStateFlow()

    /** The last finished recording, for the panel to confirm the save. */
    private val _lastSaved = MutableStateFlow<SavedRecording?>(null)
    val lastSaved: StateFlow<SavedRecording?> = _lastSaved.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    data class SavedRecording(val file: File, val durationMs: Long)

    private var recorder: MediaRecorder? = null
    private var outputFile: File? = null
    private var accumulatedMs = 0L      // time recorded before the current run
    private var runStartedAt = 0L       // elapsedRealtime when the current run began
    private var ticker: Job? = null

    fun start(noteId: String) {
        if (_state.value != RecorderState.IDLE) return
        val dir = File(getApplication<Application>().filesDir, "recordings").apply { mkdirs() }
        val name = (noteId.ifBlank { "note" }) + "_" + System.currentTimeMillis() + ".m4a"
        val file = File(dir, name)
        val r = newRecorder()
        try {
            r.setAudioSource(MediaRecorder.AudioSource.MIC)
            r.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
            r.setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
            r.setAudioChannels(1)
            r.setAudioSamplingRate(16_000)
            r.setAudioEncodingBitRate(32_000)
            r.setOutputFile(file.absolutePath)
            r.prepare()
            r.start()
        } catch (e: Exception) {
            Log.e(TAG, "Couldn't start recording", e)
            r.release()
            file.delete()
            _error.value = "Couldn't start recording"
            return
        }
        recorder = r
        outputFile = file
        accumulatedMs = 0L
        runStartedAt = SystemClock.elapsedRealtime()
        _elapsedMs.value = 0L
        _levels.value = List(LEVEL_HISTORY) { 0f }
        _lastSaved.value = null
        _error.value = null
        _state.value = RecorderState.RECORDING
        startTicker()
    }

    fun pause() {
        if (_state.value != RecorderState.RECORDING) return
        runCatching { recorder?.pause() }.onFailure { Log.e(TAG, "pause failed", it); return }
        accumulatedMs += SystemClock.elapsedRealtime() - runStartedAt
        _elapsedMs.value = accumulatedMs
        _state.value = RecorderState.PAUSED
    }

    fun resume() {
        if (_state.value != RecorderState.PAUSED) return
        runCatching { recorder?.resume() }.onFailure { Log.e(TAG, "resume failed", it); return }
        runStartedAt = SystemClock.elapsedRealtime()
        _state.value = RecorderState.RECORDING
    }

    fun stop() {
        if (_state.value == RecorderState.IDLE) return
        if (_state.value == RecorderState.RECORDING) {
            accumulatedMs += SystemClock.elapsedRealtime() - runStartedAt
        }
        ticker?.cancel()
        val r = recorder
        val file = outputFile
        recorder = null
        outputFile = null
        // stop() throws if no audio was captured (e.g. stopped immediately); drop the file then.
        val ok = runCatching { r?.stop() }.isSuccess
        r?.release()
        _state.value = RecorderState.IDLE
        _elapsedMs.value = accumulatedMs
        _levels.value = List(LEVEL_HISTORY) { 0f }
        if (ok && file != null) {
            _lastSaved.value = SavedRecording(file, accumulatedMs)
        } else {
            file?.delete()
        }
    }

    fun clearError() { _error.value = null }

    private fun startTicker() {
        ticker?.cancel()
        ticker = viewModelScope.launch {
            while (isActive) {
                delay(SAMPLE_MS)
                if (_state.value == RecorderState.RECORDING) {
                    _elapsedMs.value = accumulatedMs + SystemClock.elapsedRealtime() - runStartedAt
                    val amp = runCatching { recorder?.maxAmplitude ?: 0 }.getOrDefault(0)
                    _levels.value = _levels.value.drop(1) + levelOf(amp)
                }
            }
        }
    }

    @Suppress("DEPRECATION")
    private fun newRecorder(): MediaRecorder =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) MediaRecorder(getApplication())
        else MediaRecorder()

    override fun onCleared() {
        stop()
        super.onCleared()
    }

    companion object {
        private const val TAG = "RecorderViewModel"
        const val SAMPLE_MS = 60L
        const val LEVEL_HISTORY = 64

        /** Peak amplitude (0..32767) to a 0..1 level on a log scale, -50 dB..0 dB. */
        fun levelOf(amplitude: Int): Float {
            if (amplitude <= 0) return 0f
            val db = 20 * log10(amplitude / 32767f)
            return ((db + 50f) / 50f).coerceIn(0f, 1f)
        }
    }
}

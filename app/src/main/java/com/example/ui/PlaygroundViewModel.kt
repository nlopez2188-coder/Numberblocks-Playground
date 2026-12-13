package com.example.ui

import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.model.NumberblockSpec
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SpeechBannerState(
    val badgeValue: Int,
    val badgeColor: Color,
    val badgeTextColor: Color,
    val hasRedOutline: Boolean,
    val message: String,
    val equation: String? = null
)

data class PlaygroundUiState(
    val isEngineReady: Boolean = false,
    val loadError: String? = null,
    val blockCount: Int = 0,
    val totalSum: Int = 0,
    val isVoiceEnabled: Boolean = true,
    val autoMergeOnBump: Boolean = true,
    val speechBanner: SpeechBannerState? = null
)

sealed interface PlaygroundCommand {
    data class Speak(val text: String, val pitch: Float, val blockId: Int) : PlaygroundCommand
    data object StopSpeech : PlaygroundCommand
    data class SetMute(val muted: Boolean) : PlaygroundCommand
    data class EvaluateJs(val script: String) : PlaygroundCommand
    data object ReloadWebView : PlaygroundCommand
}

class PlaygroundViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(PlaygroundUiState())
    val uiState: StateFlow<PlaygroundUiState> = _uiState.asStateFlow()

    private val _commands = MutableSharedFlow<PlaygroundCommand>(extraBufferCapacity = 32)
    val commands: SharedFlow<PlaygroundCommand> = _commands.asSharedFlow()

    private var bannerClearJob: Job? = null

    fun onEngineReady() {
        _uiState.update { it.copy(isEngineReady = true, loadError = null) }
    }

    fun onEngineError(message: String) {
        _uiState.update { it.copy(isEngineReady = false, loadError = message) }
    }

    fun retryLoad() {
        _uiState.update { it.copy(isEngineReady = false, loadError = null) }
        _commands.tryEmit(PlaygroundCommand.ReloadWebView)
    }

    fun spawnBlock(value: Int) {
        _commands.tryEmit(PlaygroundCommand.EvaluateJs("window.NumberblocksAPI && window.NumberblocksAPI.spawnBlock($value);"))
    }

    fun resetCamera() {
        _commands.tryEmit(PlaygroundCommand.EvaluateJs("window.NumberblocksAPI && window.NumberblocksAPI.resetCamera();"))
    }

    fun clearAll() {
        _commands.tryEmit(PlaygroundCommand.EvaluateJs("window.NumberblocksAPI && window.NumberblocksAPI.clearAll(false);"))
    }

    fun toggleVoice() {
        val next = !_uiState.value.isVoiceEnabled
        _uiState.update { it.copy(isVoiceEnabled = next) }
        _commands.tryEmit(PlaygroundCommand.SetMute(!next))
    }

    fun toggleAutoMerge() {
        val next = !_uiState.value.autoMergeOnBump
        _uiState.update { it.copy(autoMergeOnBump = next) }
        _commands.tryEmit(
            PlaygroundCommand.EvaluateJs("window.NumberblocksAPI && window.NumberblocksAPI.setAutoMerge($next);")
        )
    }

    fun onSpeakStateChanged(blockId: Int, isSpeaking: Boolean) {
        _commands.tryEmit(
            PlaygroundCommand.EvaluateJs("window.NumberblocksAPI && window.NumberblocksAPI.setBlockSpeaking($blockId, $isSpeaking);")
        )
    }

    // Bridge callbacks from Cannon.js WebView
    fun onStatsChanged(count: Int, totalSum: Int) {
        _uiState.update { it.copy(blockCount = count, totalSum = totalSum) }
    }

    fun onBlockSpawned(blockId: Int, value: Int) {
        val spec = NumberblockSpec.byValue(value)
        val line = spec.spawnLines.random()
        showBanner(spec, line, equation = null)
        speakIfEnabled(line, spec.ttsPitch, blockId)
    }

    fun onBlockTapped(blockId: Int, value: Int) {
        val spec = NumberblockSpec.byValue(value)
        val line = spec.tapLines.random()
        showBanner(spec, line, equation = null)
        speakIfEnabled(line, spec.ttsPitch, blockId)
    }

    fun onBlocksMerged(mergedBlockId: Int, firstVal: Int, secondVal: Int, sumVal: Int) {
        val spec = NumberblockSpec.byValue(sumVal)
        val firstWord = NumberblockSpec.byValue(firstVal).word
        val secondWord = NumberblockSpec.byValue(secondVal).word
        val spoken = "$firstWord plus $secondWord equals ${spec.word}! I am ${spec.word}!"
        val equation = "$firstVal + $secondVal = $sumVal"
        showBanner(spec, "I am ${spec.word}!", equation = equation)
        speakIfEnabled(spoken, spec.ttsPitch, mergedBlockId)
    }

    fun onTooBigAttempt(firstVal: Int, secondVal: Int) {
        val spec = NumberblockSpec.byValue(10)
        val line = "Oops! $firstVal plus $secondVal is more than ten!"
        showBanner(spec, line, equation = "$firstVal + $secondVal > 10")
        speakIfEnabled(line, 1.10f, -1)
    }

    fun onPlaygroundCleared() {
        bannerClearJob?.cancel()
        _uiState.update { it.copy(speechBanner = null) }
        _commands.tryEmit(PlaygroundCommand.StopSpeech)
    }

    private fun speakIfEnabled(text: String, pitch: Float, blockId: Int) {
        if (_uiState.value.isVoiceEnabled) {
            _commands.tryEmit(PlaygroundCommand.Speak(text, pitch, blockId))
        }
    }

    private fun showBanner(spec: NumberblockSpec, message: String, equation: String?) {
        _uiState.update {
            it.copy(
                speechBanner = SpeechBannerState(
                    badgeValue = spec.value,
                    badgeColor = spec.badgeColor,
                    badgeTextColor = spec.badgeTextColor,
                    hasRedOutline = spec.hasRedOutline,
                    message = message,
                    equation = equation
                )
            )
        }
        bannerClearJob?.cancel()
        bannerClearJob = viewModelScope.launch {
            delay(3000)
            _uiState.update { it.copy(speechBanner = null) }
        }
    }
}

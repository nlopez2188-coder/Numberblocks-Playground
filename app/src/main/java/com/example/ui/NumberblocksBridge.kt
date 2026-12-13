package com.example.ui

import android.os.Handler
import android.os.Looper
import android.webkit.JavascriptInterface

class NumberblocksBridge(
    private val viewModel: PlaygroundViewModel
) {
    private val mainHandler = Handler(Looper.getMainLooper())

    @JavascriptInterface
    fun onEngineReady() {
        mainHandler.post { viewModel.onEngineReady() }
    }

    @JavascriptInterface
    fun onEngineError(message: String) {
        mainHandler.post { viewModel.onEngineError(message) }
    }

    @JavascriptInterface
    fun onPlaygroundStatsChanged(count: Int, totalSum: Int) {
        mainHandler.post { viewModel.onStatsChanged(count, totalSum) }
    }

    @JavascriptInterface
    fun onBlockSpawned(blockId: Int, value: Int) {
        mainHandler.post { viewModel.onBlockSpawned(blockId, value) }
    }

    @JavascriptInterface
    fun onBlockTapped(blockId: Int, value: Int) {
        mainHandler.post { viewModel.onBlockTapped(blockId, value) }
    }

    @JavascriptInterface
    fun onBlocksMerged(mergedBlockId: Int, firstVal: Int, secondVal: Int, sumVal: Int) {
        mainHandler.post { viewModel.onBlocksMerged(mergedBlockId, firstVal, secondVal, sumVal) }
    }

    @JavascriptInterface
    fun onTooBigAttempt(firstVal: Int, secondVal: Int) {
        mainHandler.post { viewModel.onTooBigAttempt(firstVal, secondVal) }
    }

    @JavascriptInterface
    fun onPlaygroundCleared() {
        mainHandler.post { viewModel.onPlaygroundCleared() }
    }
}

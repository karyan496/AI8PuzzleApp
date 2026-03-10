package com.example.ai8puzzle.utils

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class TimerManager(private val onTick: (Int) -> Unit) {

    private var timerJob: Job? = null
    private var elapsedSeconds = 0
    private var isRunning = false

    fun start() {
        if (isRunning) return
        isRunning = true
        timerJob = CoroutineScope(Dispatchers.Main).launch {
            while (isRunning) {
                delay(1000)
                elapsedSeconds++
                onTick(elapsedSeconds)
            }
        }
    }

    fun stop() {
        isRunning = false
        timerJob?.cancel()
        timerJob = null
    }

    fun reset() {
        stop()
        elapsedSeconds = 0
        onTick(0)
    }

    fun getElapsedSeconds(): Int = elapsedSeconds

    fun formatTime(seconds: Int): String {
        val minutes = seconds / 60
        val secs = seconds % 60
        return String.format("%02d:%02d", minutes, secs)
    }
}

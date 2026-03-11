package com.study.barakahfocus.ui.pomodoro

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.study.barakahfocus.data.model.PomodoroSession
import com.study.barakahfocus.data.repository.AppRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PomodoroViewModel @Inject constructor(private val repo: AppRepository) : ViewModel() {
    var focusMs = 25 * 60 * 1000L

    fun saveSession(durationMs: Long, type: String) = viewModelScope.launch {
        repo.insertSession(PomodoroSession(
            durationMinutes = (durationMs / 60000).toInt(),
            sessionType = type,
            wasCompleted = true
        ))
    }
}

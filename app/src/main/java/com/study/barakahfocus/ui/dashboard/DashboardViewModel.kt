package com.study.barakahfocus.ui.dashboard

import androidx.lifecycle.ViewModel
import com.study.barakahfocus.data.repository.AppRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class DashboardViewModel @Inject constructor(private val repo: AppRepository) : ViewModel() {
    val todayMinutes = repo.getTodayMinutes()
    val stats        = repo.getUserStats()
    val dueCount     = repo.getDueCount()
}

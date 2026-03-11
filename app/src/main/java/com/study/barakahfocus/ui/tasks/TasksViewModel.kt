package com.study.barakahfocus.ui.tasks

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.study.barakahfocus.data.model.Task
import com.study.barakahfocus.data.repository.AppRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TasksViewModel @Inject constructor(private val repo: AppRepository) : ViewModel() {
    val tasks = repo.getAllTasks()
    fun insertTask(t: Task)   = viewModelScope.launch { repo.insertTask(t) }
    fun deleteTask(t: Task)   = viewModelScope.launch { repo.deleteTask(t) }
    fun completeTask(id: Long) = viewModelScope.launch { repo.completeTask(id) }
}

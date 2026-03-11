package com.study.barakahfocus.ui.notes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.study.barakahfocus.data.model.Note
import com.study.barakahfocus.data.repository.AppRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class NotesViewModel @Inject constructor(private val repo: AppRepository) : ViewModel() {
    val allNotes = repo.getAllNotes()
    fun search(q: String) = repo.searchNotes(q)
    fun saveNote(n: Note)   = viewModelScope.launch { repo.saveNote(n) }
    fun deleteNote(n: Note) = viewModelScope.launch { repo.deleteNote(n) }
}

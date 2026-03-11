package com.study.barakahfocus.ui.flashcards

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.study.barakahfocus.data.model.Flashcard
import com.study.barakahfocus.data.model.SrsRating
import com.study.barakahfocus.data.repository.AppRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class FlashcardsViewModel @Inject constructor(private val repo: AppRepository) : ViewModel() {
    val dueCards  = repo.getDueFlashcards()
    val allCards  = repo.getAllFlashcards()
    val dueCount  = repo.getDueCount()

    fun insertCard(f: Flashcard) = viewModelScope.launch { repo.insertFlashcard(f) }
    fun deleteCard(f: Flashcard) = viewModelScope.launch { repo.deleteFlashcard(f) }
    fun review(f: Flashcard, r: SrsRating) = viewModelScope.launch { repo.reviewFlashcard(f, r) }
}

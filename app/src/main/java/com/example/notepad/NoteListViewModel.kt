package com.example.notepad

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.notepad.Note
import com.example.notepad.NoteRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

class NoteListViewModel(private val repository: NoteRepository) : ViewModel() {

    val notes: StateFlow<List<Note>> =
        repository.getAllNotes().stateIn(
            viewModelScope,
            SharingStarted.Lazily,
            emptyList()
        )
}

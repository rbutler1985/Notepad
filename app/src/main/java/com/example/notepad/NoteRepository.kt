package com.example.notepad

import kotlinx.coroutines.flow.Flow

class NoteRepository(private val dao: NoteDao) {

    fun getAllNotes(): Flow<List<Note>> = dao.getAllNotes()

    fun getNoteById(id: Int): Flow<Note?> = dao.getNoteById(id)

    suspend fun insert(note: Note) = dao.insert(note)

    suspend fun delete(note: Note) = dao.delete(note)
}

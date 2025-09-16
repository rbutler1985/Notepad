package com.example.notepad

import android.content.Context
import androidx.room.Room

object NoteDatabaseProvider {
    @Volatile
    private var INSTANCE: NoteDatabase? = null

    fun getDatabase(context: Context): NoteDatabase {
        return INSTANCE ?: synchronized(this) {
            Room.databaseBuilder(
                context.applicationContext,
                NoteDatabase::class.java,
                "note_db"
            ).build().also { INSTANCE = it }
        }
    }
}

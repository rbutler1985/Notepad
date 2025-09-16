package com.example.notepad

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.room.Room
import com.example.notepad.Note
import com.example.notepad.NoteDatabase
import com.example.notepad.NoteRepository
import com.example.notepad.NoteListViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: NoteListViewModel by viewModels {
        val db = NoteDatabaseProvider.getDatabase(applicationContext)
        val repo = NoteRepository(db.noteDao())

        object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return NoteListViewModel(repo) as T
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                NoteListScreen(
                    notesViewModel = viewModel,
                    onNoteClick = { note ->
                        val intent = Intent(this, NoteActivity::class.java)
                        intent.putExtra("noteId", note.id)
                        startActivity(intent)
                    },
                    onAddClick = {
                        val intent = Intent(this, NoteActivity::class.java)
                        startActivity(intent)
                    }
                )
            }
        }
    }
}

@Composable
fun NoteListScreen(
    notesViewModel: NoteListViewModel,
    onNoteClick: (Note) -> Unit,
    onAddClick: () -> Unit
) {
    val notes by notesViewModel.notes.collectAsState()

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = onAddClick) {
                Icon(Icons.Default.Add, contentDescription = "Add Note")
            }
        }
    ) { paddingValues ->
        LazyColumn(
            contentPadding = paddingValues,
            modifier = Modifier.fillMaxSize()
        ) {
            items(notes) { note ->
                NoteListItem(note = note, onClick = { onNoteClick(note) })
            }
        }
    }
}

@Composable
fun NoteListItem(note: Note, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp)
            .clickable { onClick() },
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = note.title, style = MaterialTheme.typography.titleLarge)
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = note.content, maxLines = 1, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

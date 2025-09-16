package com.example.notepad

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.room.Room
import com.example.notepad.Note
import com.example.notepad.NoteDatabase
import com.example.notepad.NoteRepository
import com.example.notepad.NoteViewModel

class NoteActivity : ComponentActivity() {

    private val viewModel: NoteViewModel by viewModels {
        val db = NoteDatabaseProvider.getDatabase(applicationContext)
        val repo = NoteRepository(db.noteDao())

        object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return NoteViewModel(repo) as T
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val noteId = intent.getIntExtra("noteId", -1)

        // Load the note once Activity starts
        if (noteId != -1) {
            viewModel.loadNoteById(noteId)
        }

        setContent {
            MaterialTheme {
                NoteScreen(
                    viewModel = viewModel,
                    noteId = noteId,
                    onSave = { title, content ->
                        val note = if (noteId == -1) {
                            Note(title = title, content = content)
                        } else {
                            Note(id = noteId, title = title, content = content)
                        }
                        viewModel.saveNote(note)
                        finish()
                    },
                    onDelete = {
                        viewModel.note.value?.let {
                            viewModel.deleteNote(it)
                        }
                        finish()
                    }
                )
            }
        }
    }

}
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NoteScreen(
    viewModel: NoteViewModel,
    noteId: Int,
    onSave: (String, String) -> Unit,
    onDelete: () -> Unit
) {
    val noteState by viewModel.note.collectAsState()

    var title by remember { mutableStateOf("") }
    var content by remember { mutableStateOf("") }

    // Sync once when note loads
    LaunchedEffect(noteState) {
        noteState?.let {
            title = it.title
            content = it.content
        }
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Note") }) }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .padding(16.dp)
                .fillMaxSize()
        ) {
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Title") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = content,
                onValueChange = { content = it },
                label = { Text("Content") },
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Button(onClick = { onSave(title, content) }) {
                    Text("Save")
                }
                if (noteId != -1) {
                    Button(
                        onClick = onDelete,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.error
                        )
                    ) {
                        Text("Delete")
                    }
                }
            }
        }
    }
}



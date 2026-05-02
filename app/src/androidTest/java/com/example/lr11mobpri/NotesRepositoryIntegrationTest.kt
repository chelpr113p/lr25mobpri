package com.example.lr11mobpri

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.lr11mobpri.data.local.AppDatabase
import com.example.lr11mobpri.data.repository.NoteRepositoryImpl
import com.example.lr11mobpri.domain.model.Note
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
@OptIn(ExperimentalCoroutinesApi::class)
class NotesRepositoryIntegrationTest {

    private lateinit var db: AppDatabase
    private lateinit var repository: NoteRepositoryImpl

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        val dao = db.noteDao()
        repository = NoteRepositoryImpl(db, Dispatchers.Unconfined)
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun addNoteAndGetAllNotesWorksWithRealRoom() = runTest {
        val note = Note(title = "Integration test", content = "Room test")
        val addResult = repository.addNote(note)
        assertTrue(addResult.isSuccess)

        val getResult = repository.getAllNotes()
        assertTrue(getResult.isSuccess)
        val notes = getResult.getOrNull()
        assertEquals(1, notes?.size)
        assertEquals("Integration test", notes?.first()?.title)
    }

    @Test
    fun deleteNoteRemovesNoteFromDatabase() = runTest {
        val note = Note(title = "To delete", content = "Content")
        repository.addNote(note)
        var notes = repository.getAllNotes().getOrNull()
        assertNotNull(notes)
        assertEquals(1, notes?.size)

        repository.deleteNote(note)
        notes = repository.getAllNotes().getOrNull()
        assertTrue(notes.isNullOrEmpty())
    }
}
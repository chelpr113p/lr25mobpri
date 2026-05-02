package com.example.lr11mobpri.data.repository

import com.example.lr11mobpri.FakeNoteDao
import com.example.lr11mobpri.data.local.AppDatabase
import com.example.lr11mobpri.data.local.mapper.toEntity
import com.example.lr11mobpri.domain.model.Note
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class NoteRepositoryImplTest {

    private lateinit var fakeDao: FakeNoteDao
    private lateinit var mockDatabase: AppDatabase
    private lateinit var repository: NoteRepositoryImpl

    @Before
    fun setup() {
        fakeDao = FakeNoteDao()
        // Создаём мок AppDatabase, который возвращает fakeDao при вызове noteDao()
        mockDatabase = mockk(relaxed = true)
        every { mockDatabase.noteDao() } returns fakeDao

        repository = NoteRepositoryImpl(mockDatabase, Dispatchers.Unconfined)
    }

    @Test
    fun `addNote adds note and getAllNotes returns it`() = runTest {
        val note = Note(title = "Test", content = "Content")
        repository.addNote(note)

        val result = repository.getAllNotes()
        assertTrue(result.isSuccess)
        val notes = result.getOrNull()
        assertEquals(1, notes?.size)
        assertEquals("Test", notes?.first()?.title)
    }

    @Test
    fun `deleteNote removes note`() = runTest {
        val note = Note(title = "To delete", content = "Content")
        repository.addNote(note)
        var result = repository.getAllNotes()
        assertEquals(1, result.getOrNull()?.size)

        repository.deleteNote(note)
        result = repository.getAllNotes()
        assertTrue(result.getOrNull().isNullOrEmpty())
    }
}
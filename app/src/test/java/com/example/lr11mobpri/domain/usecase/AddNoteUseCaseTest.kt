package com.example.lr11mobpri.domain.usecase

import com.example.lr11mobpri.FakeNoteRepository
import com.example.lr11mobpri.domain.model.Note
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

class AddNoteUseCaseTest {
    private lateinit var repository: FakeNoteRepository
    private lateinit var addNoteUseCase: AddNoteUseCase

    @Before
    fun setup() {
        repository = FakeNoteRepository()
        addNoteUseCase = AddNoteUseCase(repository)
    }

    @Test
    fun `addNote succeeds with valid title`() = runBlocking {
        val note = Note(title = "Valid title", content = "Some content")
        val result = addNoteUseCase(note)
        assertTrue(result.isSuccess)

        val notes = repository.getAllNotes().getOrNull()
        assertEquals(1, notes?.size)
        assertEquals("Valid title", notes?.first()?.title)
    }

    @Test
    fun `addNote fails when title is blank`() = runBlocking {
        val note = Note(title = "", content = "Content")
        val result = addNoteUseCase(note)
        assertTrue(result.isFailure)
        assertEquals("Заголовок не может быть пустым", result.exceptionOrNull()?.message)
    }

    @Test
    fun `addNote fails when repository throws error`() = runBlocking {
        repository.setShouldThrowError(true)
        val note = Note(title = "Title", content = "Content")
        val result = addNoteUseCase(note)
        assertTrue(result.isFailure)
        assertEquals("Test error", result.exceptionOrNull()?.message)
    }
}
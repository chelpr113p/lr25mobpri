package com.example.lr11mobpri.domain.usecase

import com.example.lr11mobpri.FakeNoteRepository
import com.example.lr11mobpri.domain.model.Note
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

class GetNotesUseCaseTest {
    private lateinit var repository: FakeNoteRepository
    private lateinit var getNotesUseCase: GetNotesUseCase

    @Before
    fun setup() {
        repository = FakeNoteRepository()
        getNotesUseCase = GetNotesUseCase(repository)
    }

    @Test
    fun `getNotes returns list when repository has notes`() = runBlocking {

        val note = Note(title = "Test", content = "Content")
        repository.addNote(note)

        val result = getNotesUseCase()

        assertTrue(result.isSuccess)
        assertEquals(1, result.getOrNull()?.size)
        assertEquals("Test", result.getOrNull()?.first()?.title)
    }

    @Test
    fun `getNotes returns empty list when repository is empty`() = runBlocking {
        val result = getNotesUseCase()
        assertTrue(result.isSuccess)
        assertTrue(result.getOrNull().isNullOrEmpty())
    }

    @Test
    fun `getNotes returns failure when repository throws error`() = runBlocking {
        repository.setShouldThrowError(true)
        val result = getNotesUseCase()
        assertTrue(result.isFailure)
        assertEquals("Test error", result.exceptionOrNull()?.message)
    }
}
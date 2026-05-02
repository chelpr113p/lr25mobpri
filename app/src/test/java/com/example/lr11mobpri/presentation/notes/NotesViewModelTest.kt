package com.example.lr11mobpri.presentation.notes

import com.example.lr11mobpri.domain.model.Note
import com.example.lr11mobpri.domain.usecase.AddNoteUseCase
import com.example.lr11mobpri.domain.usecase.DeleteNoteUseCase
import com.example.lr11mobpri.domain.usecase.GetNotesUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class NotesViewModelTest {
    private lateinit var getNotesUseCase: GetNotesUseCase
    private lateinit var addNoteUseCase: AddNoteUseCase
    private lateinit var deleteNoteUseCase: DeleteNoteUseCase
    private lateinit var viewModel: NotesViewModel

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        // Создаём фейковые реализации UseCase без репозитория
        getNotesUseCase = FakeGetNotesUseCase()
        addNoteUseCase = FakeAddNoteUseCase()
        deleteNoteUseCase = FakeDeleteNoteUseCase()
        viewModel = NotesViewModel(getNotesUseCase, addNoteUseCase, deleteNoteUseCase)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `loadNotes updates state with notes on success`() = runTest {
        // Задаём данные во фейковом UseCase
        (getNotesUseCase as FakeGetNotesUseCase).setResult(Result.success(listOf(
            Note(id = 1, title = "Test", content = "Content")
        )))

        viewModel.loadNotes()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertNull(state.error)
        assertEquals(1, state.notes.size)
        assertEquals("Test", state.notes[0].title)
    }

    @Test
    fun `loadNotes sets error on failure`() = runTest {
        (getNotesUseCase as FakeGetNotesUseCase).setResult(Result.failure(Exception("Network error")))

        viewModel.loadNotes()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertEquals("Network error", state.error)
        assertTrue(state.notes.isEmpty())
    }

    @Test
    fun `addNote calls useCase and reloads notes`() = runTest {

        (getNotesUseCase as FakeGetNotesUseCase).setResult(Result.success(emptyList()))
        viewModel.loadNotes()
        advanceUntilIdle()

        viewModel.addNote("New title", "New content")
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertNull(state.error)
        assertTrue((addNoteUseCase as FakeAddNoteUseCase).wasCalled)
    }

    class FakeGetNotesUseCase : GetNotesUseCase(FakeNoteRepo()) {
        private var result: Result<List<Note>> = Result.success(emptyList())
        fun setResult(r: Result<List<Note>>) { result = r }
        override suspend fun invoke(): Result<List<Note>> = result
    }

    class FakeAddNoteUseCase : AddNoteUseCase(FakeNoteRepo()) {
        var wasCalled = false
        override suspend fun invoke(note: Note): Result<Unit> {
            wasCalled = true
            return if (note.title.isBlank()) Result.failure(IllegalArgumentException()) else Result.success(Unit)
        }
    }

    class FakeDeleteNoteUseCase : DeleteNoteUseCase(FakeNoteRepo()) {
        override suspend fun invoke(note: Note): Result<Unit> = Result.success(Unit)
    }

    class FakeNoteRepo : com.example.lr11mobpri.domain.repository.NoteRepository {
        override suspend fun getAllNotes(): Result<List<Note>> = Result.success(emptyList())
        override suspend fun addNote(note: Note): Result<Unit> = Result.success(Unit)
        override suspend fun deleteNote(note: Note): Result<Unit> = Result.success(Unit)
    }
}
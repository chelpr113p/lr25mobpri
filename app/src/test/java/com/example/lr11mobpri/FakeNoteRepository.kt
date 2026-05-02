package com.example.lr11mobpri

import com.example.lr11mobpri.domain.model.Note
import com.example.lr11mobpri.domain.repository.NoteRepository

class FakeNoteRepository : NoteRepository {
    private val notes = mutableListOf<Note>()
    private var shouldThrowError = false

    fun setShouldThrowError(value: Boolean) { shouldThrowError = value }

    override suspend fun getAllNotes(): Result<List<Note>> {
        return if (shouldThrowError) Result.failure(Exception("Test error"))
        else Result.success(notes)
    }

    override suspend fun addNote(note: Note): Result<Unit> {
        return if (shouldThrowError) Result.failure(Exception("Test error"))
        else {
            val newNote = note.copy(id = (notes.size + 1).toLong())
            notes.add(newNote)
            Result.success(Unit)
        }
    }

    override suspend fun deleteNote(note: Note): Result<Unit> {
        return if (shouldThrowError) Result.failure(Exception("Test error"))
        else {
            notes.removeAll { it.id == note.id }
            Result.success(Unit)
        }
    }
}
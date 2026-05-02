package com.example.lr11mobpri.domain.usecase

import com.example.lr11mobpri.domain.model.Note
import com.example.lr11mobpri.domain.repository.NoteRepository
import javax.inject.Inject

open class AddNoteUseCase @Inject constructor(
    private val repository: NoteRepository
) {
    open suspend operator fun invoke(note: Note): Result<Unit> {
        if (note.title.isBlank()) {
            return Result.failure(IllegalArgumentException("Заголовок не может быть пустым"))
        }
        return repository.addNote(note)
    }
}
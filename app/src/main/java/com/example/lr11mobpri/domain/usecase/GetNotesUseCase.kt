package com.example.lr11mobpri.domain.usecase

import com.example.lr11mobpri.domain.model.Note
import com.example.lr11mobpri.domain.repository.NoteRepository
import javax.inject.Inject

open class GetNotesUseCase @Inject constructor(
    private val repository: NoteRepository
) {
    open suspend operator fun invoke(): Result<List<Note>> = repository.getAllNotes()
}
package com.example.lr11mobpri

import com.example.lr11mobpri.data.local.dao.NoteDao
import com.example.lr11mobpri.data.local.entity.NoteEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

class FakeNoteDao : NoteDao {
    private val storage = mutableListOf<NoteEntity>()

    override fun getAll(): Flow<List<NoteEntity>> = flowOf(storage.toList())

    override suspend fun insert(note: NoteEntity): Long {
        val newId = (storage.size + 1).toLong()
        val newNote = note.copy(id = newId)
        storage.add(newNote)
        return newId
    }

    override suspend fun delete(note: NoteEntity) {
        storage.removeAll { it.id == note.id }
    }
}
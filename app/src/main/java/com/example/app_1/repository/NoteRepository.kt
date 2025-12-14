package com.example.app_1.repository

import com.example.app_1.data.local.Note
import com.example.app_1.data.local.NoteDao
import com.example.app_1.data.remote.PlaceHolderApi
import kotlinx.coroutines.flow.Flow

class NoteRepository(private val noteDao: NoteDao, private val api: PlaceHolderApi) {

    val allNotes: Flow<List<Note>> = noteDao.getAllNotes()

    suspend fun insert(note: Note) {
        noteDao.insertNote(note)
    }

    suspend fun delete(note: Note) {
        noteDao.deleteNote(note)
    }

    suspend fun getRemoteNotes(): List<Note> {
        val response = api.getPosts()
        // Map remote notes to local Note objects for display
        return response.posts.map { remote ->
            Note(
                title = remote.title,
                content = remote.body
            )
        }
    }
}

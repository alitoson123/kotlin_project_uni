package com.example.app_1.ui.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.example.app_1.data.local.Note
import com.example.app_1.repository.NoteRepository
import kotlinx.coroutines.launch

class NoteViewModel(private val repository: NoteRepository) : ViewModel() {

    // Using LiveData for easy observation in Views
    val allNotes: LiveData<List<Note>> = repository.allNotes.asLiveData()

    private val _remoteNotes = MutableLiveData<List<Note>>()
    val remoteNotes: LiveData<List<Note>> = _remoteNotes

    private val _error = MutableLiveData<String>()
    val error: LiveData<String> = _error

    fun insert(note: Note) = viewModelScope.launch {
        repository.insert(note)
    }

    fun delete(note: Note) = viewModelScope.launch {
        repository.delete(note)
    }

    fun fetchRemoteNotes() = viewModelScope.launch {
        try {
            val notes = repository.getRemoteNotes()
            _remoteNotes.postValue(notes)
        } catch (e: Exception) {
            e.printStackTrace()
            _error.postValue(e.message ?: "Unknown Error")
        }
    }
}

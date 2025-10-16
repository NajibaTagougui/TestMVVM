package com.example.testmvvm.viewmodel

// viewmodel/PersistenceViewModel.kt

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class PersistenceViewModel : ViewModel() {

    // === DONNÉES QUI PERSISTENT (ViewModel) ===
    private val _persistentCounter = MutableStateFlow(0)
    val persistentCounter: StateFlow<Int> = _persistentCounter.asStateFlow()

    private val _persistentMessage = MutableStateFlow("")
    val persistentMessage: StateFlow<String> = _persistentMessage.asStateFlow()

    private val _persistentItems = MutableStateFlow<List<String>>(emptyList())
    val persistentItems: StateFlow<List<String>> = _persistentItems.asStateFlow()

    // === MÉTHODES POUR DONNÉES PERSISTANTES ===
    fun incrementPersistentCounter() {
        _persistentCounter.value += 1
    }

    fun updatePersistentMessage(message: String) {
        _persistentMessage.value = message
    }

    fun addPersistentItem() {
        viewModelScope.launch {
            val newItem = "Item persistant ${_persistentItems.value.size + 1}"
            _persistentItems.value = _persistentItems.value + newItem
        }
    }

    fun clearPersistentData() {
        viewModelScope.launch {
            _persistentCounter.value = 0
            _persistentMessage.value = ""
            _persistentItems.value = emptyList()
        }
    }
}
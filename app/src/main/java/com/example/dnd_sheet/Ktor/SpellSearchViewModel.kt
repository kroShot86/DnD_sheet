package com.example.dnd_sheet.Screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dnd_sheet.CatalogCacheRepository
import com.example.dnd_sheet.Models.SpellDto
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface SpellUiState {
    data object Idle : SpellUiState
    data object Loading : SpellUiState
    data class Success(
        val spells: List<SpellDto>,
        val lastUpdated: Long?,
        val isStale: Boolean,
        val errorMessage: String? = null
    ) : SpellUiState
    data class Error(val message: String) : SpellUiState
}

@HiltViewModel
class SpellSearchViewModel @Inject constructor(
    private val cacheRepository: CatalogCacheRepository
) : ViewModel() {

    private var allSpells: List<SpellDto> = emptyList()
    private var lastUpdated: Long? = null
    private var lastError: String? = null
    private var isStale = true
    private var searchJob: Job? = null

    private val _searchQuery = MutableStateFlow("")
    private val _uiState = MutableStateFlow<SpellUiState>(SpellUiState.Idle)
    val uiState: StateFlow<SpellUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            _searchQuery
                .debounce(300L)
                .distinctUntilChanged()
                .collectLatest { query ->
                    if (query.isBlank()) _uiState.value = SpellUiState.Idle
                    else triggerSearch(query)
                }
        }
        viewModelScope.launch {
            val cached = cacheRepository.getSpells()
            allSpells = cached.data
            lastUpdated = cached.lastUpdated
            lastError = cached.lastError
            isStale = true
            emitForCurrentQuery()
            refresh()
        }
    }

    fun onQueryChange(query: String) {
        _searchQuery.value = query
    }

    fun refresh() {
        viewModelScope.launch {
            _uiState.value = SpellUiState.Loading
            val result = cacheRepository.refreshSpells()
            val cached = cacheRepository.getSpells()
            allSpells = cached.data
            lastUpdated = cached.lastUpdated
            lastError = cached.lastError
            isStale = result.isFailure
            emitForCurrentQuery()
        }
    }

    private fun triggerSearch(query: String) {
        searchJob?.cancel()
        searchJob = viewModelScope.launch { emitForCurrentQuery() }
    }

    private fun emitForCurrentQuery() {
        val query = _searchQuery.value
        if (query.isBlank()) {
            _uiState.value = SpellUiState.Idle
            return
        }
        val filtered = allSpells.filter {
            it.nameRu.contains(query, ignoreCase = true) || it.nameEn.contains(query, ignoreCase = true)
        }.take(10)
        _uiState.value = SpellUiState.Success(
            spells = filtered,
            lastUpdated = lastUpdated,
            isStale = isStale,
            errorMessage = lastError
        )
    }
}
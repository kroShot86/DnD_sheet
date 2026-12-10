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
        val errorMessage: String? = null,
        val isRefreshing: Boolean = false
    ) : SpellUiState
    data class Error(val message: String) : SpellUiState
}

@HiltViewModel
class SpellSearchViewModel @Inject constructor(
    private val cacheRepository: CatalogCacheRepository
) : ViewModel() {

    private var searchJob: Job? = null

    private val _searchQuery = MutableStateFlow("")
    private val _uiState = MutableStateFlow<SpellUiState>(SpellUiState.Idle)
    val uiState: StateFlow<SpellUiState> = _uiState.asStateFlow()

    init {
        //refresh()

        viewModelScope.launch {
            _searchQuery
                .debounce(300L)
                .distinctUntilChanged()
                .collectLatest { query ->
                    if (query.isBlank()) {
                        val currentState = _uiState.value
                        if (currentState is SpellUiState.Success) {
                            _uiState.value = currentState.copy(spells = emptyList())
                        } else {
                            _uiState.value = SpellUiState.Idle
                        }
                    } else {
                        triggerSearch(query)
                    }
                }
        }
    }

    fun onQueryChange(query: String) {
        _searchQuery.value = query
    }

    fun refresh() {
        viewModelScope.launch {
            println("SERVER_REQUEST: silentRefresh started at ${System.currentTimeMillis()}")
            _uiState.value = SpellUiState.Loading
            val result = cacheRepository.refreshSpells()
            val query = _searchQuery.value

            val cached = cacheRepository.searchSpells(query)

            if (result.isFailure) {
                _uiState.value = SpellUiState.Success(
                    spells = cached.data,
                    lastUpdated = cached.lastUpdated,
                    isStale = true,
                    errorMessage = result.exceptionOrNull()?.message
                )
                return@launch
            }

            if (query.isBlank()) {
                _uiState.value = SpellUiState.Success(
                    spells = emptyList(),
                    lastUpdated = cached.lastUpdated,
                    isStale = result.isFailure,
                    errorMessage = result.exceptionOrNull()?.message
                )
            } else {
                _uiState.value = SpellUiState.Success(
                    spells = cached.data,
                    lastUpdated = cached.lastUpdated,
                    isStale = result.isFailure,
                    errorMessage = result.exceptionOrNull()?.message
                )
            }
        }
    }

    private fun triggerSearch(query: String, refreshError: String? = null) {
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            val cached = cacheRepository.searchSpells(query)

            _uiState.value = SpellUiState.Success(
                spells = cached.data,
                lastUpdated = cached.lastUpdated,
                isStale = cached.lastError != null || refreshError != null,
                errorMessage = refreshError ?: cached.lastError,
                isRefreshing = false
            )
        }
    }

    fun silentRefresh() {
        viewModelScope.launch {
            println("SERVER_REQUEST: silentRefresh started at ${System.currentTimeMillis()}")
            val result = cacheRepository.refreshSpells()
            val query = _searchQuery.value
            val cached = cacheRepository.searchSpells(query)

            _uiState.value = SpellUiState.Success(
                spells = cached.data,
                lastUpdated = cached.lastUpdated,
                isStale = result.isFailure,
                errorMessage = result.exceptionOrNull()?.message
            )
        }
    }

}
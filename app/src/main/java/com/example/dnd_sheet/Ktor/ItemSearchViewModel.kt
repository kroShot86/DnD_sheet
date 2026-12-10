package com.example.dnd_sheet.Ktor

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dnd_sheet.CatalogCacheRepository
import com.example.dnd_sheet.Models.ItemDto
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

sealed interface ItemUiState {
    data object Idle : ItemUiState
    data object Loading : ItemUiState
    data class Success(
        val items: List<ItemDto>,
        val lastUpdated: Long?,
        val isStale: Boolean,
        val errorMessage: String? = null,
        val isRefreshing: Boolean = false
    ) : ItemUiState
    data class Error(val message: String) : ItemUiState
}

@HiltViewModel
class ItemSearchViewModel @Inject constructor(
    private val cacheRepository: CatalogCacheRepository
) : ViewModel() {

    private var searchJob: Job? = null

    private val _searchQuery = MutableStateFlow("")
    private val _uiState = MutableStateFlow<ItemUiState>(ItemUiState.Idle)
    val uiState: StateFlow<ItemUiState> = _uiState.asStateFlow()

    init {
        //refresh()

        viewModelScope.launch {
            _searchQuery
                .debounce(300L)
                .distinctUntilChanged()
                .collectLatest { query ->
                    if (query.isBlank()) {
                        val current = _uiState.value
                        if (current is ItemUiState.Success) {
                            _uiState.value = current.copy(items = emptyList())
                        } else {
                            _uiState.value = ItemUiState.Idle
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
            val currentState = _uiState.value
            if (currentState is ItemUiState.Success) {
                _uiState.value = currentState.copy(isRefreshing = true)
            } else {
                _uiState.value = ItemUiState.Loading
            }

            val result = cacheRepository.refreshItems()
            val query = _searchQuery.value

            val cached = cacheRepository.searchItems(query)

            _uiState.value = ItemUiState.Success(
                items = cached.data,
                lastUpdated = cached.lastUpdated,
                isStale = result.isFailure,
                errorMessage = result.exceptionOrNull()?.message,
                isRefreshing = false
            )
        }
    }

    private fun triggerSearch(query: String, refreshError: String? = null) {
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            val cached = cacheRepository.searchItems(query)

            _uiState.value = ItemUiState.Success(
                items = cached.data,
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
            val cached = cacheRepository.searchItems(_searchQuery.value)
            _uiState.value = ItemUiState.Success(
                items = cached.data,
                lastUpdated = cached.lastUpdated,
                isStale = true,
                errorMessage = null
            )

            val result = cacheRepository.refreshItems()
            val query = _searchQuery.value
            val updated = cacheRepository.searchItems(query)

            _uiState.value = ItemUiState.Success(
                items = updated.data,
                lastUpdated = updated.lastUpdated,
                isStale = result.isFailure,
                errorMessage = result.exceptionOrNull()?.message
            )
        }
    }
}
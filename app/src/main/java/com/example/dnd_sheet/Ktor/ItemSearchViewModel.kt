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
        val errorMessage: String? = null
    ) : ItemUiState
    data class Error(val message: String) : ItemUiState
}

@HiltViewModel
class ItemSearchViewModel @Inject constructor(
    private val cacheRepository: CatalogCacheRepository
) : ViewModel() {

    private var allItems: List<ItemDto> = emptyList()
    private var lastUpdated: Long? = null
    private var lastError: String? = null
    private var isStale = true
    private var searchJob: Job? = null

    private val _searchQuery = MutableStateFlow("")
    private val _uiState = MutableStateFlow<ItemUiState>(ItemUiState.Idle)
    val uiState: StateFlow<ItemUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            _searchQuery
                .debounce(300L)
                .distinctUntilChanged()
                .collectLatest { query ->
                    if (query.isBlank()) _uiState.value = ItemUiState.Idle
                    else triggerSearch(query)
                }
        }

        viewModelScope.launch {
            val cached = cacheRepository.getItems()
            allItems = cached.data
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
            _uiState.value = ItemUiState.Loading
            val result = cacheRepository.refreshItems()
            val cached = cacheRepository.getItems()
            allItems = cached.data
            lastUpdated = cached.lastUpdated
            lastError = cached.lastError
            isStale = result.isFailure
            emitForCurrentQuery()
        }
    }

    private fun triggerSearch(query: String) {
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            emitForCurrentQuery()
        }
    }

    private fun emitForCurrentQuery() {
        val query = _searchQuery.value
        if (query.isBlank()) {
            _uiState.value = ItemUiState.Idle
            return
        }
        val filtered = allItems.filter { it.name.contains(query, ignoreCase = true) }.take(10)
        _uiState.value = ItemUiState.Success(
            items = filtered,
            lastUpdated = lastUpdated,
            isStale = isStale,
            errorMessage = lastError
        )
    }
}
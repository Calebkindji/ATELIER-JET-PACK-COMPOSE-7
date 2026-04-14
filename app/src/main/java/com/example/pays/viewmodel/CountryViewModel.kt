package com.example.pays.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pays.data.CountryApi
import com.example.pays.model.Country
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed class CountryUiState {
    object Loading : CountryUiState()
    data class Success(val countries: List<Country>) : CountryUiState()
    data class Error(val message: String) : CountryUiState()
}

class CountryViewModel: ViewModel() {
    private val _uiState = MutableStateFlow<CountryUiState>(CountryUiState.Loading)
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    // Combined state for filtered countries
    val filteredUiState: StateFlow<CountryUiState> = combine(_uiState, _searchQuery) { state, query ->
        when (state) {
            is CountryUiState.Success -> {
                if (query.isEmpty()) {
                    state
                } else {
                    val filtered = state.countries.filter {
                        it.name.common.contains(query, ignoreCase = true)
                    }
                    CountryUiState.Success(filtered)
                }
            }
            else -> state
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), CountryUiState.Loading)

    private val api = CountryApi.Factory.create()

    fun onSearchQueryChanged(query: String) {
        _searchQuery.value = query
    }

    fun fetchAllCountries() {
        fetch { api.getAllCountries() }
    }

    fun fetchAfricanCountries() {
        fetch { api.getCountriesByRegion("africa") }
    }

    private fun fetch(call: suspend () -> List<Country>) {
        _uiState.value = CountryUiState.Loading
        _searchQuery.value = "" // Reset search on new fetch
        viewModelScope.launch {
            try {
                Log.d("CountryViewModel", "Fetching countries...")
                val result = call()
                Log.d("CountryViewModel", "Fetched ${result.size} countries")
                _uiState.value = CountryUiState.Success(result)
            } catch (e: Exception) {
                Log.e("CountryViewModel", "Error fetching countries", e)
                _uiState.value = CountryUiState.Error(e.localizedMessage ?: "Erreur inconnue")
            }
        }
    }
}

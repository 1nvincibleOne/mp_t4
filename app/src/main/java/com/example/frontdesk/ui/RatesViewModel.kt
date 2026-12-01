package com.example.frontdesk.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.frontdesk.FrontDeskApplication
import com.example.frontdesk.data.RatesRepository
import com.example.frontdesk.model.CurrencyRate
import com.google.gson.JsonParseException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

sealed interface RatesUiState {
    object Loading : RatesUiState
    data class Success(val rates: List<CurrencyRate>, val updatedAt: Long?) : RatesUiState
    data class Error(val message: String) : RatesUiState
}

class RatesViewModel(private val repository: RatesRepository) : ViewModel() {
    private val _uiState = MutableStateFlow<RatesUiState>(RatesUiState.Loading)
    val uiState: StateFlow<RatesUiState> = _uiState.asStateFlow()

    init {
        load()
    }

    fun load() {
        _uiState.value = RatesUiState.Loading
        viewModelScope.launch {
            _uiState.value = try {
                val result = repository.getRates()
                RatesUiState.Success(result.rates, result.updatedAt)
            } catch (e: IOException) {
                RatesUiState.Error("No internet connection. Check Wi-Fi or mobile data and try again")
            } catch (e: HttpException) {
                RatesUiState.Error("The rates server answered with error ${e.code()}")
            } catch (e: JsonParseException) {
                RatesUiState.Error("The rates server sent data the app can't read")
            } catch (e: IllegalStateException) {
                RatesUiState.Error(e.message ?: "The rates service returned an error")
            }
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as FrontDeskApplication
                RatesViewModel(app.ratesRepository)
            }
        }
    }
}

package com.nea14.wikispeciestree

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nea14.wikispeciestree.common.AppHttpClient
import com.nea14.wikispeciestree.common.RootData
import io.ktor.client.call.body
import io.ktor.client.request.get
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.launch

class TipOfTheDayViewModel : ViewModel() {

    private val _tipOfTheDay = MutableStateFlow<TipOfTheDay?>(null)
    val tipOfTheDay = _tipOfTheDay.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage = _errorMessage.asStateFlow()

    init {
        viewModelScope.launch {
            RootData.selectedLanguageKey1
                .filterNotNull()
                .drop(1)   // пропускаем начальное значение при старте
                .collect { loadTip() }
        }
    }

    internal fun loadTip() {
        viewModelScope.launch {
            _errorMessage.value = null
            _isLoading.value = true
            println("Loading tip...")
            try {
                _tipOfTheDay.value = AppHttpClient.instance.get("api/get_tip_of_the_day")
                    .body<TipOfTheDay>()
                println("Loading tip: Success: ${tipOfTheDay.value}")
            } catch (e: CancellationException) {
                println("Loading tip: Error: CancellationException")
                throw e
            } catch (e: Exception) {
                _errorMessage.value = e.message
                println("Loading tip: Error: ${errorMessage.value}")
            } finally {
                _isLoading.value = false
            }
        }
    }

    internal fun clearError() {
        _errorMessage.value = null
    }
}
package com.nea14.wikispeciestree

import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.ktor.client.call.body
import io.ktor.client.request.get
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

class TipOfTheDayViewModel : ViewModel() {

    var tipOfTheDay by mutableStateOf<TipOfTheDay?>(null)
        private set

    var isLoading by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    internal fun load() {
        viewModelScope.launch {
            errorMessage = null
            isLoading = true
            println("Loading tip...")
            try {
                tipOfTheDay = AppHttpClient.instance.get("http://127.0.0.1:8000/api/get_tip_of_the_day").body<TipOfTheDay>()
                println("Loading tip: Success: $tipOfTheDay")
            } catch (e: CancellationException) {
                println("Loading tip: Error: CancellationException")
                throw e
            } catch (e: Exception) {
                errorMessage = e.message
                println("Loading tip: Error: $errorMessage")
            } finally {
                isLoading = false
            }
        }
    }

    internal fun clearError() {
        errorMessage = null
    }
}
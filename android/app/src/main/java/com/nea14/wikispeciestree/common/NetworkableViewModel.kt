package com.nea14.wikispeciestree.common

import androidx.lifecycle.ViewModel
import io.ktor.client.call.body
import io.ktor.client.request.get
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow

open class NetworkableViewModel : ViewModel() {

    val isLoading = MutableStateFlow(false)

    val errorMessage = MutableStateFlow<String?>(null)

    protected suspend inline fun <reified TResult> load(
        url: String,
        crossinline onSuccess: (result: TResult) -> Unit
    ) {
        errorMessage.value = null
        isLoading.value = true
        println("NetworkableViewModel: load(): $url started")
        try {
            val result = AppHttpClient.instance
                .get(url)
                .body<TResult>()
            println("NetworkableViewModel: load(): $url finished")
            onSuccess(result)
        } catch (e: CancellationException) {
            println("NetworkableViewModel: load(): $url ERROR: CancellationException")
            throw e
        } catch (e: Exception) {
            errorMessage.value = e.message
            println("NetworkableViewModel: load(): $url ERROR: $e")
        } finally {
            isLoading.value = false
        }
    }

    fun clearError() {
        errorMessage.value = null
    }
}
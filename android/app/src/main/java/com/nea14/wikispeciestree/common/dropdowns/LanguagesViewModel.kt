package com.nea14.wikispeciestree.common.dropdowns

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nea14.wikispeciestree.common.AppHttpClient
import com.nea14.wikispeciestree.common.LanguageListItem
import com.nea14.wikispeciestree.common.RootData
import com.nea14.wikispeciestree.common.TranslationRoot
import io.ktor.client.call.body
import io.ktor.client.request.get
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.launch

class LanguagesViewModel : ViewModel() {
    private val _languages = MutableStateFlow<List<LanguageListItem>>(emptyList())
    val languages = _languages.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage = _errorMessage.asStateFlow()

    init {
        viewModelScope.launch {
            RootData.selectedLanguageKey1
                .filterNotNull()
                .drop(1)   // пропускаем начальное значение при старте
                .collect { loadTranslations() }
        }
    }

    internal suspend fun loadTranslations() {
        _errorMessage.value = null
        _isLoading.value = true
        println("Loading translations...")
        try {
            val langKey = RootData.selectedLanguageKey1.value
            val translationRoot = AppHttpClient.instance.get("api/get_translations/$langKey")
                .body<TranslationRoot>()
            println("Loading translations: Success: new LangKey1 = ${translationRoot.lang_key}, translationRoot = $translationRoot")
            RootData.selectedLanguageKey1.value = translationRoot.lang_key
            RootData.translationRoot.value = translationRoot
        } catch (e: CancellationException) {
            println("Loading translations: Error: CancellationException")
            throw e
        } catch (e: Exception) {
            _errorMessage.value = e.message
            println("Loading translations: Error: $errorMessage")
        } finally {
            _isLoading.value = false
        }
    }

    fun loadLanguages() {
        viewModelScope.launch {
            _errorMessage.value = null
            _isLoading.value = true
            try {
                val languages = AppHttpClient.instance
                    .get("api/get_languages_list")
                    .body<List<LanguageListItem>>()
                _languages.value = languages
                RootData.languagesList = languages
            } catch (e: Exception) {
                _errorMessage.value = e.message
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun clearError() {
        _errorMessage.value = null
    }
}

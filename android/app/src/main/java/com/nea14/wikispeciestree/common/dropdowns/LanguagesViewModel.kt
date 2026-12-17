package com.nea14.wikispeciestree.common.dropdowns

import androidx.lifecycle.viewModelScope
import com.nea14.wikispeciestree.common.LanguageListItem
import com.nea14.wikispeciestree.common.NetworkableViewModel
import com.nea14.wikispeciestree.common.RootData
import com.nea14.wikispeciestree.common.TranslationRoot
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.launch

class LanguagesViewModel : NetworkableViewModel() {

    init {
        viewModelScope.launch {
            RootData.selectedLanguageKey1
                .filterNotNull()
                .drop(2)   // пропускаем начальное значение при старте и автовыборе языка
                .collect { loadTranslations() }
        }
    }

    internal suspend fun loadTranslations() {
        val langKey = RootData.selectedLanguageKey1.value
        load<TranslationRoot>("api/get_translations/$langKey") {
            RootData.selectedLanguageKey1.value = it.lang_key
            RootData.translationRoot.value = it
        }
    }

    fun loadLanguages() {
        viewModelScope.launch {
            load<List<LanguageListItem>>("api/get_languages_list") {
                RootData.languagesList.value = it
            }
        }
    }
}

package com.nea14.wikispeciestree

import androidx.lifecycle.viewModelScope
import com.nea14.wikispeciestree.common.NetworkableViewModel
import com.nea14.wikispeciestree.common.RootData
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.launch

class TipOfTheDayViewModel : NetworkableViewModel() {

    private val _tipOfTheDay = MutableStateFlow<TipOfTheDay?>(null)
    val tipOfTheDay = _tipOfTheDay.asStateFlow()

    init {
        viewModelScope.launch {
            RootData.selectedLanguageKey1
                .filterNotNull()
                .drop(2)   // пропускаем начальное значение при старте и автовыборе языка
                .collectLatest { loadTip() }
        }
    }

    internal fun loadTip() {
        viewModelScope.launch {
            load<TipOfTheDay>("api/get_tip_of_the_day") {
                _tipOfTheDay.value = it
            }
        }
    }
}
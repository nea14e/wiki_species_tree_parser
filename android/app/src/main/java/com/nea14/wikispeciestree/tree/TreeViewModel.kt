package com.nea14.wikispeciestree.tree

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow

class TreeViewModel : ViewModel() {
    var id = MutableStateFlow<Int?>(null)
}
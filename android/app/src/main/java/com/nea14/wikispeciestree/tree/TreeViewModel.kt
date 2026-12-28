package com.nea14.wikispeciestree.tree

import androidx.lifecycle.viewModelScope
import com.nea14.wikispeciestree.common.NetworkableViewModel
import com.nea14.wikispeciestree.common.RootData
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class TreeViewModel : NetworkableViewModel() {
    val id = MutableStateFlow<Int?>(null)

    val tree = MutableStateFlow<Tree?>(null)

    init {
        viewModelScope.launch {
            id.collectLatest { loadTree() }
            RootData.selectedLanguageKey1.collectLatest { loadTree() }
            RootData.selectedLanguageKey2.collectLatest { loadTree() }
        }
    }

    private fun loadTree() {
        viewModelScope.launch {
            val id = id.value
            val langKey1 = RootData.selectedLanguageKey1.value
            val langKey2 = RootData.selectedLanguageKey2.value
            if (id != null) {
                load<Tree>(
                    "api/get_tree_by_id_short/$id" +
                            "?parent_mode=regular" +
                            "&language_key1=$langKey1" +
                            "&language_key2=$langKey2"
                ) {
                    tree.value = it
                }
            } else {
                load<Tree>(
                    "api/get_tree_default" +
                            "?parent_mode=regular" +
                            "&language_key1=$langKey1" +
                            "&language_key2=$langKey2"
                ) {
                    tree.value = it
                }
            }
        }
    }

    fun selectItem(item: Item) {
        if (item.is_selected) {
            return
        }
        id.value = item.id
    }

    fun loadMore(level: Level) {
        viewModelScope.launch {
            val item = level.items.firstOrNull() ?: return@launch
            val langKey1 = RootData.selectedLanguageKey1.value
            val langKey2 = RootData.selectedLanguageKey2.value
            load<List<Item>>(
                "api/get_tree_siblings/${item.id}" +
                        "?parent_mode=regular" +
                        "&language_key1=$langKey1" +
                        "&language_key2=$langKey2"
            ) { newItems ->
                val newTree = tree.value?.addSiblingsToItem(item, newItems)
                tree.value = newTree
            }
        }
    }
}
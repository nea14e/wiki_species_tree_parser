package com.nea14.wikispeciestree.tree

import androidx.lifecycle.viewModelScope
import com.nea14.wikispeciestree.common.NetworkableViewModel
import com.nea14.wikispeciestree.common.RootData
import com.nea14.wikispeciestree.common.Translations
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class TreeViewModel : NetworkableViewModel() {
    val id = MutableStateFlow<Int?>(null)

    val parentMode = MutableStateFlow(ParentModeEnum.REGULAR)
    val parentModeItemsList = MutableStateFlow(
        listOf(
            ParentModeItem(ParentModeEnum.REGULAR, "regular"),
            ParentModeItem(ParentModeEnum.NAMED_ONLY, "named only"),
            ParentModeItem(ParentModeEnum.ALL, "all")
        )
    )

    val tree = MutableStateFlow<Tree?>(null)

    init {
        viewModelScope.launch {
            id.collectLatest { loadTree() }
        }
        viewModelScope.launch {
            parentMode.collectLatest {
                println("parent_mode listener: $it")
                loadTree()
            }
        }
        viewModelScope.launch {
            RootData.selectedLanguageKey1.collectLatest { loadTree() }
        }
        viewModelScope.launch {
            RootData.selectedLanguageKey2.collectLatest { loadTree() }
        }
        viewModelScope.launch {
            RootData.translationRoot.collectLatest { updateParentModeItems(it.translations) }
        }
    }

    private fun loadTree() {
        viewModelScope.launch {
            val id = id.value
            val parentMode = parentMode.value
            println("parent_mode in load(): $parentMode")
            val langKey1 = RootData.selectedLanguageKey1.value
            val langKey2 = RootData.selectedLanguageKey2.value
            if (id != null) {
                load<Tree>(
                    "api/get_tree_by_id_short/$id" +
                            "?parent_mode=${parentMode.name.lowercase()}" +
                            "&language_key1=$langKey1" +
                            "&language_key2=$langKey2"
                ) {
                    tree.value = it
                    this@TreeViewModel.parentMode.value = it._parent_mode
                }
            } else {
                load<Tree>(
                    "api/get_tree_default" +
                            "?parent_mode=${parentMode.name.lowercase()}" +
                            "&language_key1=$langKey1" +
                            "&language_key2=$langKey2"
                ) {
                    tree.value = it
                    this@TreeViewModel.parentMode.value = it._parent_mode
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
            val parentMode = parentMode.value
            val langKey1 = RootData.selectedLanguageKey1.value
            val langKey2 = RootData.selectedLanguageKey2.value
            load<List<Item>>(
                "api/get_tree_siblings/${item.id}" +
                        "?parent_mode=${parentMode.name.lowercase()}" +
                        "&language_key1=$langKey1" +
                        "&language_key2=$langKey2"
            ) { newItems ->
                val newTree = tree.value?.addSiblingsToItem(item, newItems)
                tree.value = newTree
            }
        }
    }

    private fun updateParentModeItems(translations: Translations?) {
        if (translations == null) {
            return
        }
        parentModeItemsList.value = listOf(
            ParentModeItem(ParentModeEnum.REGULAR, translations.parent_mode_regular),
            ParentModeItem(ParentModeEnum.NAMED_ONLY, translations.parent_mode_named_only),
            ParentModeItem(ParentModeEnum.ALL, translations.parent_mode_all)
        )
    }

    fun selectParentMode(item: ParentModeItem) {
        println("parent_mode changed: ${item.parentMode}")
        parentMode.value = item.parentMode
    }
}
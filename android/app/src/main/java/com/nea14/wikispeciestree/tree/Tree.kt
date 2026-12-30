package com.nea14.wikispeciestree.tree

import kotlinx.serialization.Serializable

@Suppress("PropertyName")
@Serializable
data class Tree(
    val _id: Int?,
    val levels: List<Level>,
    val _parent_mode: ParentModeEnum,
    val _language_key1: String,
    val _language_key2: String
)


fun Tree.addSiblingsToItem(item: Item, newItems: List<Item>): Tree {
    val newTree = this.copy(levels = this.levels.map { level ->
        val foundIndex = level.items.indexOfFirst { it.id == item.id }
        if (foundIndex == -1) {
            return@map level
        }
        return@map level.copy(
            items = level.items.subList(0, level.items.size) + newItems,
            load_more_count = null
        )
    })
    return newTree
}
package com.nea14.wikispeciestree.tree

import kotlinx.serialization.Serializable

@Suppress("PropertyName")
@Serializable
data class Level(
    val type: String?,
    val items: List<Item>,
    val rank_for_language1: String?,
    val rank_latin: String?,
    val level_parent_id: Int?,
    val level_parent_title: String?,
    val is_level_has_selected_item: Boolean,
    val is_level_has_expanded_item: Boolean,
    val load_more_count: Int?,
)
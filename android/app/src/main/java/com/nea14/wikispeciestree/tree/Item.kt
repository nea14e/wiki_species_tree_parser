package com.nea14.wikispeciestree.tree

import kotlinx.serialization.Serializable


@Suppress("PropertyName")
@Serializable
data class Item(
    val id: Int,
    val page_id: String,
    val image_url: String?,
    val parent_id: Int?,
    val is_expanded: Boolean,
    val is_selected: Boolean,
    val leaves_count: Int?,
    val title_for_language1: String?,
    val title_for_language2: String?,
    val title_latin: String?,
)
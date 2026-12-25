package com.nea14.wikispeciestree.tree

import kotlinx.serialization.Serializable

@Suppress("PropertyName")
@Serializable
data class Tree(
    val _id: Int,
    val levels: List<Level>,
    val _parent_mode: ParentModeEnum,
    val _language_key1: String,
    val _language_key2: String
)
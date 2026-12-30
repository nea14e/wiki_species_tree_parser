package com.nea14.wikispeciestree.tree

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
enum class ParentModeEnum {

    @SerialName("regular")
    REGULAR,

    @SerialName("named_only")
    NAMED_ONLY,

    @SerialName("all")
    ALL,

}


data class ParentModeItem(
    val parentMode: ParentModeEnum,
    val title: String
)
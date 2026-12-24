package com.nea14.wikispeciestree

import kotlinx.serialization.Serializable

@Suppress("PropertyName")
@Serializable
data class TipOfTheDay(
    val id: Int,
    val tip_text: String,
    val species_id: Int?,
    val image_url: String?
)
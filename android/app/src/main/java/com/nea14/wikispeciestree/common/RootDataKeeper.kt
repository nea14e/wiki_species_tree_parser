package com.nea14.wikispeciestree.common

import android.annotation.SuppressLint
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.serialization.Serializable
import java.util.Locale

@SuppressLint("ConstantLocale")
object RootData {
    var languagesList = MutableStateFlow<List<LanguageListItem>>(listOf())

    var selectedLanguageKey1 = MutableStateFlow(Locale.getDefault().toLanguageTag())
    var selectedLanguageKey2 = MutableStateFlow("latin")

    var translationRoot = MutableStateFlow(TranslationRoot())
}

@Serializable
data class LanguageListItem(
    val lang_key: String,
    val comment: String,
    val is_main_for_admins: Boolean
)


@Serializable
data class TranslationRoot(
    var lang_key: String = Locale.getDefault().toLanguageTag(),
    var comment: String = "(Auto)",
    var translations: Translations? = null
)

@Serializable
data class Translations(
    val close: String,
    val try_again: String,
    val expand_and_pin: String,
    val expand_once: String,
    val collapse: String,
    val favorites: String,
    val favorites_is_empty: String,
    val next_fact: String,
    val rank_word: String,
    val site_title: String,
    val link_copied: String,
    val parent_word: String,
    val search_word: String,
    val plain_search_tooltip: String,
    val search_tooltip: String,
    val authors_word: String,
    val read_on_wiki: String,
    val show_in_tree: String,
    val to_tree_root: String,
    val to_tree: String,
    val tree_details_level: String,
    val parent_mode_regular: String,
    val parent_mode_named_only: String,
    val parent_mode_all: String,
    val parent_mode_changed_automatically: String,
    val go_back: String,
    val go_forward: String,
    val authors_content: String,
    val delete_favorite: String,
    val add_to_favorites: String,
    val search_in_yandex: String,
    val site_description: String,
    val copy_link_to_share: String,
    val search_result_empty: String,
    val search_query_too_short: String,
    val load_more: String,
    val loading_please_wait: String,
    val leaves_count: String,
    val expanded_tooltip: String,
    val selected_tooltip: String,
    val tip_of_the_day_word: String,
    val delete_favorite_question: String,
    val favorites_use_cookies_question: String,
    val network_error: String,
)
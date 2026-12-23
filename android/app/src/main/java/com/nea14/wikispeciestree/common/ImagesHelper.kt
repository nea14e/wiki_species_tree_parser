package com.nea14.wikispeciestree.common

object ImagesHelper {
    private val regexp = Regex("^(((?!\\?).)+)(\\?|$)", RegexOption.IGNORE_CASE)

    fun correctImageUrl(url: String): String? {
        var fixedUrl = regexp.find(url)?.groupValues[1] ?: return null
        fixedUrl = "https:$fixedUrl"
        return fixedUrl
    }
}
package com.nea14.wikispeciestree

import android.app.Application
import coil.ImageLoader
import coil.ImageLoaderFactory
import okhttp3.OkHttpClient


const val USER_AGENT =
    "SpeciesTreeParser/1.0 (https://gitverse.ru/nea14e/wiki_species_tree_parser; enozdrev@yandex.ru) Android"

class WikiSpeciesTreeApplication : Application(), ImageLoaderFactory {

    override fun newImageLoader(): ImageLoader {
        val client = OkHttpClient.Builder()
            .addInterceptor { chain ->
                chain.proceed(
                    chain.request().newBuilder()
                        .header("User-Agent", USER_AGENT)
                        .build()
                )
            }
            .build()

        return ImageLoader.Builder(this)
            .okHttpClient(client)
            .build()
    }

}
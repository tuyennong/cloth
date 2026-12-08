package com.aifashionstylist.core.di

import android.content.Context
import com.aifashionstylist.core.datastore.SessionStore
import com.aifashionstylist.core.network.ApiClient
import com.aifashionstylist.core.network.ApiExecutor
import com.aifashionstylist.data.repository.CatalogRepository
import com.aifashionstylist.data.repository.CollectionsRepository
import com.aifashionstylist.data.repository.MediaUploader
import com.aifashionstylist.data.repository.MetaRepository
import com.aifashionstylist.data.repository.ProfileRepository
import com.aifashionstylist.data.repository.SessionRepository
import com.aifashionstylist.data.repository.StylistRepository
import com.aifashionstylist.data.repository.TryOnRepository
import com.aifashionstylist.data.repository.WardrobeRepository
import com.aifashionstylist.data.repository.WeatherRepository
import com.aifashionstylist.util.SharedIntents

/**
 * Tiny manual service locator. A prototype does not need a DI framework yet;
 * keeping construction in one place makes a later Hilt migration mechanical.
 */
class AppContainer(context: Context) {

    private val appContext = context.applicationContext
    private val executor = ApiExecutor()

    val sessionStore = SessionStore(appContext)
    val intents = SharedIntents()

    private val api = ApiClient.create(sessionStore = sessionStore)

    private val uploader = MediaUploader(appContext, api, executor)
    val upload: MediaUploader get() = uploader

    val session = SessionRepository(api, sessionStore, executor)
    val profile = ProfileRepository(api, executor)
    val wardrobe = WardrobeRepository(api, executor, uploader)
    val catalog = CatalogRepository(api, executor)
    val stylist = StylistRepository(api, executor, intents)
    val tryOn = TryOnRepository(api, executor, uploader)
    val weather = WeatherRepository(api, executor)
    val collections = CollectionsRepository(api, executor, intents)
    val meta = MetaRepository(api, executor)
}

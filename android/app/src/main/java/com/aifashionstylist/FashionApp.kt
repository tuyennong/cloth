package com.aifashionstylist

import android.app.Application
import com.aifashionstylist.core.di.AppContainer

class FashionApp : Application() {

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}

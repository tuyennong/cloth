package com.aifashionstylist.core.ui

import androidx.compose.runtime.staticCompositionLocalOf
import com.aifashionstylist.core.di.AppContainer

val LocalAppContainer = staticCompositionLocalOf<AppContainer> {
    error("No AppContainer provided. Wrap the UI in FashionApp/MainActivity.")
}

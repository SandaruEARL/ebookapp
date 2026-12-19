package com.earlixlabs.ebookapp

import android.app.Application
import com.earlixlabs.ebookapp.di.AppContainer

class EbooksApp : Application() {
    val container: AppContainer by lazy { AppContainer(this) }
}

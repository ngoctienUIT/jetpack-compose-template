package com.ngoctientnt.template

import android.app.Application
import coil.ImageLoader
import coil.ImageLoaderFactory
import com.ngoctientnt.template.app.startup.ApplicationBootstrap
import com.ngoctientnt.template.app.startup.installLogSink
import com.ngoctientnt.template.core.database.security.SqlCipherInitializer
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

@HiltAndroidApp
class TemplateApplication : Application(), ImageLoaderFactory {

    @Inject
    lateinit var applicationBootstrap: ApplicationBootstrap

    @Inject
    lateinit var imageLoader: ImageLoader

    override fun newImageLoader(): ImageLoader = imageLoader

    override fun onCreate() {
        SqlCipherInitializer.loadIfNeeded(!BuildConfig.DEBUG)
        installLogSink(isDebug = BuildConfig.DEBUG)
        super.onCreate()
        applicationBootstrap.start()
    }
}

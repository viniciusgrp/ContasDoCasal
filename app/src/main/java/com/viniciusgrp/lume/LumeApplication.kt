package com.viniciusgrp.lume

import android.app.Application
import com.viniciusgrp.lume.data.startup.AppStartup
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

/**
 * Application class do Lume
 * Configurada com Hilt para injeção de dependências
 */
@HiltAndroidApp
class LumeApplication : Application() {

    @Inject lateinit var appStartup: AppStartup
    
    override fun onCreate() {
        super.onCreate()
        appStartup.start()
    }
}

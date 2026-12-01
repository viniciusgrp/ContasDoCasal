package com.viniciusgrp.lume

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

/**
 * Application class do Lume
 * Configurada com Hilt para injeção de dependências
 */
@HiltAndroidApp
class LumeApplication : Application() {
    
    override fun onCreate() {
        super.onCreate()
        
        // Inicializações futuras podem ser adicionadas aqui
        // Por exemplo: configuração de logging, crash reporting, etc.
    }
}

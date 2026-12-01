package com.viniciusgrp.lume

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.viniciusgrp.lume.ui.navigation.LumeNavHost
import com.viniciusgrp.lume.ui.theme.LumeTheme
import dagger.hilt.android.AndroidEntryPoint

/**
 * Activity principal do Lume
 * Gerencia a navegação e deep links para convites de grupo familiar
 */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        
        // Extrair código de convite de deep link, se presente
        val inviteCode = extractInviteCodeFromIntent(intent)
        
        setContent {
            LumeTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    LumeNavHost(inviteCode = inviteCode)
                }
            }
        }
    }
    
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        
        // Processar novos deep links quando o app já está aberto
        val inviteCode = extractInviteCodeFromIntent(intent)
        if (inviteCode != null) {
            // TODO: Navegar para tela de convite com o código
            // Será implementado quando a navegação estiver completa
        }
    }
    
    /**
     * Extrai o código de convite de um deep link no formato:
     * lume://convite/{codigo}
     */
    private fun extractInviteCodeFromIntent(intent: Intent?): String? {
        val data: Uri? = intent?.data
        if (data?.scheme == "lume" && data.host == "convite") {
            return data.pathSegments?.firstOrNull()
        }
        return null
    }
}

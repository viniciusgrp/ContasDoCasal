package com.viniciusgrp.lume

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.viniciusgrp.lume.data.preferences.AppPreferencesStore
import com.viniciusgrp.lume.ui.navigation.LumeNavHost
import com.viniciusgrp.lume.ui.theme.LumeTheme
import dagger.hilt.android.AndroidEntryPoint

/**
 * Activity principal do Lume
 * Gerencia a navegação e deep links para convites de grupo familiar
 */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private var inviteCode by mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        publishInvite(extractInviteCodeFromIntent(intent))

        setContent {
            LumeRoot(inviteCode = inviteCode)
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        publishInvite(extractInviteCodeFromIntent(intent))
    }

    @Composable
    private fun LumeRoot(inviteCode: String?) {
        val themeMode by AppPreferencesStore.themeMode.collectAsState()
        val accentColor by AppPreferencesStore.accentColor.collectAsState()
        val darkTheme = when (themeMode) {
            "dark" -> true
            "light" -> false
            else -> isSystemInDarkTheme()
        }

        LumeTheme(darkTheme = darkTheme, accentColor = accentColor) {
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = MaterialTheme.colorScheme.background
            ) {
                LumeNavHost(inviteCode = inviteCode)
            }
        }
    }

    private fun publishInvite(code: String?) {
        if (code.isNullOrBlank()) return
        inviteCode = code
        AppPreferencesStore.setPendingInvite(code)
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

package com.viniciusgrp.lume.notification

import android.content.Context
import android.content.Intent
import android.provider.Settings
import androidx.core.app.NotificationManagerCompat

/**
 * Helper para verificar e solicitar permissão de leitura de notificações
 * (Fase 2)
 */
object NotificationPermissionHelper {
    
    /**
     * Verifica se o app tem permissão para ler notificações
     */
    fun hasNotificationPermission(context: Context): Boolean {
        val enabledListeners = NotificationManagerCompat.getEnabledListenerPackages(context)
        return enabledListeners.contains(context.packageName)
    }
    
    /**
     * Abre as configurações do sistema para conceder permissão
     */
    fun openNotificationSettings(context: Context) {
        val intent = Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
    }
}

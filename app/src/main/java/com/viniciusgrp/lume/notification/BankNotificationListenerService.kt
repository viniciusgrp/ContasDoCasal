package com.viniciusgrp.lume.notification

import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import android.util.Log

/**
 * NotificationListenerService para captura de notificações bancárias
 * 
 * FASE 2: Este serviço será implementado completamente na Fase 2
 * para ler notificações de bancos e sugerir lançamentos automáticos
 * 
 * Estrutura preparatória:
 * - BankNotificationParser: interface para parsers bancários modulares
 * - NotificationPermissionHelper: helper para verificar/solicitar permissão
 * - Esta classe: escuta notificações e delega para parsers apropriados
 */
class BankNotificationListenerService : NotificationListenerService() {
    
    companion object {
        private const val TAG = "BankNotificationListener"
    }
    
    override fun onNotificationPosted(sbn: StatusBarNotification) {
        super.onNotificationPosted(sbn)
        
        // FASE 2: Implementar lógica de captura e parsing
        // Por enquanto, apenas log para debug
        Log.d(TAG, "Notification posted: ${sbn.packageName}")
    }
    
    override fun onNotificationRemoved(sbn: StatusBarNotification) {
        super.onNotificationRemoved(sbn)
        Log.d(TAG, "Notification removed: ${sbn.packageName}")
    }
}

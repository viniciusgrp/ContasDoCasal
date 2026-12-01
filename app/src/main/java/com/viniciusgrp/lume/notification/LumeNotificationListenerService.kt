package com.viniciusgrp.lume.notification

import android.app.Notification
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import dagger.hilt.android.EntryPointAccessors
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

/**
 * Lê só pacotes bancários autorizados. O texto bruto vive apenas
 * nesta chamada e não é gravado nem enviado para fora do aparelho.
 */
class LumeNotificationListenerService : NotificationListenerService() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onNotificationPosted(sbn: StatusBarNotification) {
        val packageName = sbn.packageName ?: return
        val extras = sbn.notification?.extras
        val title = extras?.getCharSequence(Notification.EXTRA_TITLE)?.toString().orEmpty()
        val text = extras?.getCharSequence(Notification.EXTRA_TEXT)?.toString().orEmpty()
        val bigText = extras?.getCharSequence(Notification.EXTRA_BIG_TEXT)?.toString().orEmpty()
        val combined = listOf(title, text, bigText).filter { it.isNotBlank() }.joinToString(" ")
        if (combined.isBlank()) return
        val repository = EntryPointAccessors.fromApplication(
            application,
            NotificationEntryPoint::class.java
        ).notificationRepository()
        scope.launch {
            repository.ingest(packageName, combined)
        }
    }

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }
}

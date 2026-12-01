package com.viniciusgrp.lume.notification

import android.service.notification.StatusBarNotification
import java.math.BigDecimal
import java.time.LocalDateTime

/**
 * Interface para parsers de notificações bancárias (Fase 2)
 * 
 * Arquitetura modular: cada banco terá seu próprio parser
 * que implementa esta interface
 */
interface BankNotificationParser {
    
    /**
     * Verifica se este parser pode processar a notificação
     */
    fun canParse(notification: StatusBarNotification): Boolean
    
    /**
     * Extrai dados da transação da notificação
     */
    fun parse(notification: StatusBarNotification): ParsedTransaction?
}

/**
 * Dados extraídos de uma notificação bancária
 */
data class ParsedTransaction(
    val bankName: String,
    val amount: BigDecimal,
    val description: String,
    val merchantName: String? = null,
    val transactionType: TransactionType,
    val timestamp: LocalDateTime,
    val accountLastDigits: String? = null,
    val category: String? = null
)

enum class TransactionType {
    DEBIT,
    CREDIT,
    PIX_SENT,
    PIX_RECEIVED,
    TRANSFER_SENT,
    TRANSFER_RECEIVED,
    BILL_PAYMENT,
    WITHDRAWAL,
    DEPOSIT
}

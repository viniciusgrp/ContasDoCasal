package com.viniciusgrp.lume.data.repository

import com.viniciusgrp.lume.data.local.entity.SplitType
import java.math.BigDecimal

object LocalUser {
    const val ID = "local-user"
    fun isRemoteUuid(id: String): Boolean =
        id.matches(Regex("^[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}$"))
}

data class ExpenseDraft(
    val amount: BigDecimal,
    val description: String,
    val accountName: String?,
    val categoryName: String?,
    val subcategoryName: String?,
    val splitType: SplitType?,
    val merchant: String? = null,
    val payerName: String = "Você"
)

data class CardSnapshot(
    val id: String,
    val name: String,
    val lastDigits: String,
    val currentBalance: Double,
    val limit: Double,
    val closingDay: Int
)

data class PiggySnapshot(
    val id: String,
    val name: String,
    val icon: String,
    val current: Double,
    val target: Double,
    val family: Boolean
)

data class BillSnapshot(
    val id: String,
    val name: String,
    val amount: Double,
    val dueDay: Int,
    val isPaid: Boolean
)

data class NotificationSnapshot(
    val id: String,
    val bankName: String,
    val merchant: String,
    val amount: Double
)

data class ExpenseSnapshot(
    val id: String,
    val description: String,
    val amount: Double,
    val category: String,
    val subcategory: String,
    val type: String,
    val automatic: Boolean,
    val payerName: String
)

data class FinanceSnapshot(
    val userId: String,
    val accountsBalance: Double,
    val currentInvoice: Double,
    val cards: List<CardSnapshot>,
    val piggies: List<PiggySnapshot>,
    val bills: List<BillSnapshot>,
    val notifications: List<NotificationSnapshot>,
    val expenses: List<ExpenseSnapshot>
)

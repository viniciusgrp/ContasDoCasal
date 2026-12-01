package com.viniciusgrp.lume.data.repository

import com.viniciusgrp.lume.data.local.entity.SplitType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import java.math.BigDecimal

class FakeFinanceRepository : FinanceRepository {
    val saved = mutableListOf<ExpenseDraft>()

    override fun observeSnapshot(): Flow<FinanceSnapshot> = emptyFlow()

    override suspend fun ensureSeed() = Unit

    override suspend fun saveExpense(draft: ExpenseDraft) {
        saved += draft
    }

    override suspend fun addToPiggy(id: String, amount: BigDecimal) = Unit

    override suspend fun markBillPaid(id: String) = Unit

    override suspend fun approveNotification(id: String, splitType: SplitType?) = Unit

    override suspend fun ignoreNotification(id: String) = Unit

    override suspend fun saveSettlement(payer: String, receiver: String, amount: BigDecimal) = Unit

    override suspend fun refreshFromRemote() = Unit

    override suspend fun touch() = Unit
}

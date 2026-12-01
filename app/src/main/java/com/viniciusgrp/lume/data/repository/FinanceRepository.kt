package com.viniciusgrp.lume.data.repository

import com.viniciusgrp.lume.data.local.LumeDatabase
import com.viniciusgrp.lume.data.local.entity.Account
import com.viniciusgrp.lume.data.local.entity.AccountType
import com.viniciusgrp.lume.data.local.entity.CapturedNotificationEntity
import com.viniciusgrp.lume.data.local.entity.Category
import com.viniciusgrp.lume.data.local.entity.CategoryType
import com.viniciusgrp.lume.data.local.entity.HouseBillEntity
import com.viniciusgrp.lume.data.local.entity.MonitoredBankEntity
import com.viniciusgrp.lume.data.local.entity.NotificationRuleEntity
import com.viniciusgrp.lume.data.local.entity.PiggyBankEntity
import com.viniciusgrp.lume.data.local.entity.SplitType
import com.viniciusgrp.lume.data.local.entity.Transaction
import com.viniciusgrp.lume.data.local.entity.TransactionSplit
import com.viniciusgrp.lume.data.local.entity.TransactionStatus
import com.viniciusgrp.lume.data.local.entity.TransactionType
import com.viniciusgrp.lume.data.local.entity.UserProfile
import com.viniciusgrp.lume.data.preferences.AppPreferencesStore
import com.viniciusgrp.lume.data.remote.SupabaseSync
import com.viniciusgrp.lume.domain.calculator.SettlementCalculator
import com.viniciusgrp.lume.domain.notification.BrazilianBanks
import com.viniciusgrp.lume.domain.notification.NotificationIntake
import com.viniciusgrp.lume.domain.notification.NotificationRule
import com.viniciusgrp.lume.domain.notification.NotificationRuleEngine
import io.github.jan.supabase.gotrue.Auth
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.flow
import java.math.BigDecimal
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

interface FinanceRepository {
    fun observeSnapshot(): Flow<FinanceSnapshot>
    suspend fun ensureSeed()
    suspend fun saveExpense(draft: ExpenseDraft)
    suspend fun addToPiggy(id: String, amount: BigDecimal)
    suspend fun markBillPaid(id: String)
    suspend fun approveNotification(id: String, splitType: SplitType?)
    suspend fun ignoreNotification(id: String)
    suspend fun saveSettlement(payer: String, receiver: String, amount: BigDecimal)
    suspend fun refreshFromRemote()
    suspend fun touch()
}

interface NotificationRepository {
    suspend fun ingest(packageName: String, text: String)
    suspend fun rules(): List<NotificationRuleEntity>
    suspend fun banks(): List<MonitoredBankEntity>
    suspend fun setBankEnabled(packageName: String, enabled: Boolean)
    suspend fun saveRule(rule: NotificationRuleEntity)
    suspend fun deleteRule(id: String)
}

@Singleton
class RoomFinanceRepository @Inject constructor(
    private val database: LumeDatabase,
    private val sync: SupabaseSync,
    private val auth: Auth
) : FinanceRepository {
    private val ticks = MutableSharedFlow<Unit>(extraBufferCapacity = 8)

    override fun observeSnapshot(): Flow<FinanceSnapshot> = flow {
        ensureSeed()
        emit(load())
        ticks.collect { emit(load()) }
    }

    override suspend fun ensureSeed() {
        if (database.monitoredBankDao().count() == 0) {
            BrazilianBanks.all.forEach {
                database.monitoredBankDao().insert(
                    MonitoredBankEntity(it.packages.first(), it.displayName, true)
                )
            }
        }
        val userId = currentUserId()
        if (database.accountDao().getAccounts(userId).isNotEmpty()) return
        database.userProfileDao().insertProfile(
            UserProfile(
                id = userId,
                displayName = "Vinícius",
                pixKey = "vinicius@exemplo.com",
                pixMerchantName = "VINICIUS",
                pixCity = "SAO PAULO"
            )
        )
        database.userPreferencesDao().insertPreferences(
            com.viniciusgrp.lume.data.local.entity.UserPreferences(
                userId = userId,
                familyModeEnabled = false,
                partnerPixKey = "ana@exemplo.com",
                partnerPixName = "ANA SOUZA",
                partnerPixCity = "SAO PAULO"
            )
        )
        val checking = Account(
            id = id(1), userId = userId, name = "Conta Nubank",
            accountType = AccountType.CHECKING, balance = BigDecimal("12480.32"), color = "#820AD1"
        )
        val nubank = Account(
            id = id(2), userId = userId, name = "Nubank Ultravioleta",
            accountType = AccountType.CREDIT_CARD, balance = BigDecimal("2318.90"),
            creditLimit = BigDecimal("14000"), closingDay = 8, color = "#820AD1"
        )
        val itau = Account(
            id = id(3), userId = userId, name = "Itaú Click",
            accountType = AccountType.CREDIT_CARD, balance = BigDecimal("640.00"),
            creditLimit = BigDecimal("8000"), closingDay = 12, color = "#EC7000"
        )
        listOf(checking, nubank, itau).forEach { database.accountDao().insertAccount(it) }
        val food = Category(
            id = id(11), userId = userId, name = "Alimentação",
            categoryType = CategoryType.EXPENSE, isSystem = false
        )
        val market = Category(
            id = id(12), userId = userId, parentId = food.id, name = "Mercado",
            categoryType = CategoryType.EXPENSE
        )
        val home = Category(
            id = id(13), userId = userId, name = "Moradia",
            categoryType = CategoryType.EXPENSE
        )
        listOf(food, market, home).forEach { database.categoryDao().insertCategory(it) }
        database.transactionDao().insertTransaction(
            transaction(userId, checking.id, market.id, "2840.00", "Mercado do mês", "payer:Ana")
        )
        database.transactionDao().insertTransaction(
            transaction(userId, nubank.id, market.id, "2160.00", "Contas da casa", "payer:Você")
        )
        database.piggyBankDao().insert(
            PiggyBankEntity(id(21), userId, "Reserva de Emergência", "🛟", BigDecimal("21000"), BigDecimal("30000"), false)
        )
        database.piggyBankDao().insert(
            PiggyBankEntity(id(22), userId, "Viagem de fim de ano", "🏖️", BigDecimal("4200"), BigDecimal("8000"), true)
        )
        database.houseBillDao().insert(HouseBillEntity(id(31), userId, "Aluguel", BigDecimal("2400"), 5, false))
        database.houseBillDao().insert(HouseBillEntity(id(32), userId, "Condomínio", BigDecimal("620"), 10, true))
        database.capturedNotificationDao().insert(
            CapturedNotificationEntity(id(41), userId, "Nubank", "Supermercado Zona Sul", BigDecimal("148.90"), "com.nu.production")
        )
        database.notificationRuleDao().insert(
            NotificationRuleEntity(
                id = id(51),
                userId = userId,
                merchantContains = "Zona Sul",
                categoryName = "Alimentação",
                subcategoryName = "Mercado",
                autoApprove = true,
                splitWithFamily = true,
                splitType = SplitType.EQUAL.name
            )
        )
    }

    override suspend fun saveExpense(draft: ExpenseDraft) {
        val userId = currentUserId()
        ensureSeed()
        val account = draft.accountName?.let { database.accountDao().findByName(userId, it) }
            ?: database.accountDao().list(userId).firstOrNull()
        val category = draft.subcategoryName?.let { database.categoryDao().findByName(userId, it) }
            ?: draft.categoryName?.let { database.categoryDao().findByName(userId, it) }
        val notes = buildString {
            append("payer:")
            append(draft.payerName)
            if (draft.merchant != null) append("|auto:1")
        }
        val tx = Transaction(
            id = UUID.randomUUID().toString(),
            userId = userId,
            accountId = account?.id,
            categoryId = category?.id,
            transactionType = TransactionType.EXPENSE,
            amount = draft.amount,
            description = draft.description.ifBlank { draft.merchant ?: "Gasto" },
            notes = notes,
            transactionDate = System.currentTimeMillis(),
            status = TransactionStatus.COMPLETED
        )
        database.transactionDao().insertTransaction(tx)
        if (draft.splitType != null) {
            val split = SettlementCalculator.calculateSplit(
                totalAmount = draft.amount,
                splitType = draft.splitType,
                member1Income = BigDecimal("6000"),
                member2Income = BigDecimal("4000")
            )
            database.transactionSplitDao().insertSplits(
                listOf(
                    TransactionSplit(UUID.randomUUID().toString(), tx.id, "voce", draft.splitType, split.member1Amount),
                    TransactionSplit(UUID.randomUUID().toString(), tx.id, "parceiro", draft.splitType, split.member2Amount)
                )
            )
        }
        if (account != null) {
            val updated = if (account.accountType == AccountType.CREDIT_CARD) {
                account.copy(balance = account.balance + draft.amount, updatedAt = System.currentTimeMillis())
            } else {
                account.copy(balance = account.balance - draft.amount, updatedAt = System.currentTimeMillis())
            }
            database.accountDao().updateAccount(updated)
        }
        sync.pushTransaction(tx)
        ticks.emit(Unit)
    }

    override suspend fun addToPiggy(id: String, amount: BigDecimal) {
        val piggy = database.piggyBankDao().get(id) ?: return
        val next = (piggy.currentAmount + amount).min(piggy.targetAmount)
        database.piggyBankDao().insert(piggy.copy(currentAmount = next))
        ticks.emit(Unit)
    }

    override suspend fun markBillPaid(id: String) {
        val bill = database.houseBillDao().get(id) ?: return
        database.houseBillDao().insert(bill.copy(isPaid = true))
        ticks.emit(Unit)
    }

    override suspend fun approveNotification(id: String, splitType: SplitType?) {
        val item = database.capturedNotificationDao().get(id) ?: return
        saveExpense(
            ExpenseDraft(
                amount = item.amount,
                description = item.merchant,
                accountName = null,
                categoryName = null,
                subcategoryName = null,
                splitType = splitType,
                merchant = item.merchant
            )
        )
        database.capturedNotificationDao().delete(id)
        ticks.emit(Unit)
    }

    override suspend fun ignoreNotification(id: String) {
        database.capturedNotificationDao().delete(id)
        ticks.emit(Unit)
    }

    override suspend fun saveSettlement(payer: String, receiver: String, amount: BigDecimal) {
        val userId = currentUserId()
        ensureSeed()
        val tx = Transaction(
            id = UUID.randomUUID().toString(),
            userId = userId,
            transactionType = TransactionType.TRANSFER,
            amount = amount,
            description = "Quitação $payer → $receiver",
            notes = "payer:$payer|settlement:1",
            transactionDate = System.currentTimeMillis(),
            status = TransactionStatus.COMPLETED
        )
        database.transactionDao().insertTransaction(tx)
        database.transactionDao().list(userId)
            .filter {
                val notes = it.notes
                it.transactionType == TransactionType.EXPENSE &&
                    notes != null &&
                    notes.contains("payer:") &&
                    !notes.contains("settled:1")
            }
            .forEach { expense ->
                database.transactionDao().updateTransaction(
                    expense.copy(notes = expense.notes + "|settled:1", updatedAt = System.currentTimeMillis())
                )
            }
        sync.pushTransaction(tx)
        ticks.emit(Unit)
    }

    override suspend fun touch() {
        ticks.emit(Unit)
    }

    override suspend fun refreshFromRemote() {
        val userId = currentUserId()
        val remote = sync.pullTransactions(userId)
        remote.forEach { row ->
            val type = runCatching { TransactionType.valueOf(row.transaction_type.uppercase()) }
                .getOrDefault(TransactionType.EXPENSE)
            val status = runCatching { TransactionStatus.valueOf(row.status.uppercase()) }
                .getOrDefault(TransactionStatus.COMPLETED)
            val date = runCatching {
                java.time.LocalDate.parse(row.transaction_date)
                    .atStartOfDay(java.time.ZoneId.of("America/Sao_Paulo"))
                    .toInstant().toEpochMilli()
            }.getOrDefault(System.currentTimeMillis())
            database.transactionDao().insertTransaction(
                Transaction(
                    id = row.id,
                    userId = row.user_id,
                    accountId = row.account_id,
                    categoryId = row.category_id,
                    transactionType = type,
                    amount = BigDecimal.valueOf(row.amount),
                    description = row.description,
                    notes = row.notes,
                    transactionDate = date,
                    status = status
                )
            )
        }
        if (remote.isNotEmpty()) ticks.emit(Unit)
    }

    private suspend fun load(): FinanceSnapshot {
        val userId = currentUserId()
        val accounts = database.accountDao().list(userId)
        val categories = database.categoryDao().listForUser(userId).associateBy { it.id }
        val checking = accounts.filter { it.accountType != AccountType.CREDIT_CARD }
        val cards = accounts.filter { it.accountType == AccountType.CREDIT_CARD }
        val txs = database.transactionDao().list(userId)
        return FinanceSnapshot(
            userId = userId,
            accountsBalance = checking.sumOf { it.balance.toDouble() },
            currentInvoice = cards.sumOf { it.balance.toDouble() },
            cards = cards.map {
                CardSnapshot(
                    id = it.id,
                    name = it.name,
                    lastDigits = it.id.takeLast(4),
                    currentBalance = it.balance.toDouble(),
                    limit = it.creditLimit?.toDouble() ?: 0.0,
                    closingDay = it.closingDay ?: 1
                )
            },
            piggies = database.piggyBankDao().list(userId).map {
                PiggySnapshot(it.id, it.name, it.icon, it.currentAmount.toDouble(), it.targetAmount.toDouble(), it.isFamily)
            },
            bills = database.houseBillDao().list(userId).map {
                BillSnapshot(it.id, it.name, it.amount.toDouble(), it.dueDay, it.isPaid)
            },
            notifications = database.capturedNotificationDao().pending(userId).map {
                NotificationSnapshot(it.id, it.bankName, it.merchant, it.amount.toDouble())
            },
                expenses = txs.map { tx ->
                val category = categories[tx.categoryId]
                val parent = category?.parentId?.let { categories[it] }
                val settled = tx.notes?.contains("settled:1") == true
                ExpenseSnapshot(
                    id = tx.id,
                    description = tx.description ?: "Lançamento",
                    amount = tx.amount.toDouble(),
                    category = parent?.name ?: category?.name ?: "Outros",
                    subcategory = if (parent != null) category.name else "",
                    type = when (tx.transactionType) {
                        TransactionType.INCOME -> "income"
                        TransactionType.TRANSFER -> "transfer"
                        else -> "expense"
                    },
                    automatic = tx.notes?.contains("auto:1") == true,
                    payerName = if (settled) "" else tx.notes?.substringAfter("payer:")?.substringBefore("|").orEmpty()
                )
            }
        )
    }

    private fun currentUserId(): String =
        runCatching { auth.currentUserOrNull()?.id }.getOrNull() ?: LocalUser.ID

    private fun transaction(
        userId: String,
        accountId: String,
        categoryId: String,
        amount: String,
        description: String,
        notes: String
    ) = Transaction(
        id = UUID.randomUUID().toString(),
        userId = userId,
        accountId = accountId,
        categoryId = categoryId,
        transactionType = TransactionType.EXPENSE,
        amount = BigDecimal(amount),
        description = description,
        notes = notes,
        transactionDate = System.currentTimeMillis()
    )

    private fun id(n: Int): String = "10000000-0000-4000-8000-%012d".format(n)
}

@Singleton
class RoomNotificationRepository @Inject constructor(
    private val database: LumeDatabase,
    private val financeRepository: FinanceRepository,
    private val sync: SupabaseSync,
    private val auth: Auth
) : NotificationRepository {
    override suspend fun ingest(packageName: String, text: String) {
        val enabled = database.monitoredBankDao().list().filter { it.enabled }.map { it.packageName }.toSet()
        val rules = database.notificationRuleDao().list(currentUserId()).map { it.toDomain() }
        when (val decision = NotificationRuleEngine.decide(packageName, text, enabled, rules)) {
            NotificationIntake.Drop -> Unit
            is NotificationIntake.Queue -> {
                database.capturedNotificationDao().insert(
                    CapturedNotificationEntity(
                        id = UUID.randomUUID().toString(),
                        userId = currentUserId(),
                        bankName = decision.spend.bankName,
                        merchant = decision.spend.merchant,
                        amount = decision.spend.amount,
                        packageName = packageName
                    )
                )
                financeRepository.touch()
            }
            is NotificationIntake.AutoApprove -> {
                val split = if (decision.rule.splitWithFamily) {
                    decision.rule.splitType ?: SplitType.EQUAL
                } else {
                    null
                }
                financeRepository.saveExpense(
                    ExpenseDraft(
                        amount = decision.spend.amount,
                        description = decision.spend.merchant,
                        accountName = null,
                        categoryName = decision.rule.categoryName,
                        subcategoryName = decision.rule.subcategoryName,
                        splitType = split,
                        merchant = decision.spend.merchant
                    )
                )
            }
        }
    }

    override suspend fun rules(): List<NotificationRuleEntity> =
        database.notificationRuleDao().list(currentUserId())

    override suspend fun banks(): List<MonitoredBankEntity> = database.monitoredBankDao().list()

    override suspend fun setBankEnabled(packageName: String, enabled: Boolean) {
        val current = database.monitoredBankDao().list().firstOrNull { it.packageName == packageName } ?: return
        database.monitoredBankDao().insert(current.copy(enabled = enabled))
    }

    override suspend fun saveRule(rule: NotificationRuleEntity) {
        database.notificationRuleDao().insert(rule)
        sync.pushRule(rule)
    }

    override suspend fun deleteRule(id: String) {
        database.notificationRuleDao().delete(id)
    }

    private fun currentUserId(): String =
        runCatching { auth.currentUserOrNull()?.id }.getOrNull() ?: LocalUser.ID
}

private fun NotificationRuleEntity.toDomain() = NotificationRule(
    id = id,
    merchantContains = merchantContains,
    categoryName = categoryName,
    subcategoryName = subcategoryName,
    autoApprove = autoApprove,
    splitWithFamily = splitWithFamily,
    splitType = splitType?.let { runCatching { SplitType.valueOf(it) }.getOrNull() },
    enabled = enabled
)

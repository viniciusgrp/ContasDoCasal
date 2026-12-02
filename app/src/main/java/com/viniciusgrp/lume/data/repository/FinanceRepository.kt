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
import com.viniciusgrp.lume.data.local.entity.PiggyDepositEntity
import com.viniciusgrp.lume.data.local.entity.SplitType
import com.viniciusgrp.lume.data.local.entity.SubscriptionEntity
import com.viniciusgrp.lume.data.local.entity.Transaction
import com.viniciusgrp.lume.data.local.entity.TransactionSplit
import com.viniciusgrp.lume.data.local.entity.TransactionStatus
import com.viniciusgrp.lume.data.local.entity.TransactionType
import com.viniciusgrp.lume.data.local.entity.UserProfile
import com.viniciusgrp.lume.data.remote.RemoteSubscription
import com.viniciusgrp.lume.data.remote.SupabaseSync
import com.viniciusgrp.lume.domain.calculator.SettlementCalculator
import com.viniciusgrp.lume.domain.format.BrazilZone
import com.viniciusgrp.lume.domain.installment.InstallmentLine
import com.viniciusgrp.lume.domain.installment.InstallmentPlanner
import com.viniciusgrp.lume.domain.installment.InstallmentProjection
import com.viniciusgrp.lume.domain.notification.BrazilianBanks
import com.viniciusgrp.lume.domain.notification.NotificationIntake
import com.viniciusgrp.lume.domain.notification.NotificationRule
import com.viniciusgrp.lume.domain.notification.NotificationRuleEngine
import com.viniciusgrp.lume.domain.subscription.ChargeObservation
import com.viniciusgrp.lume.domain.subscription.RecurringSuggestion
import com.viniciusgrp.lume.domain.subscription.SubscriptionRadar
import com.viniciusgrp.lume.domain.subscription.SubscriptionRadarEngine
import com.viniciusgrp.lume.domain.subscription.SubscriptionRecord
import com.viniciusgrp.lume.domain.subscription.SubscriptionScope
import com.viniciusgrp.lume.domain.subscription.SubscriptionScreenData
import com.viniciusgrp.lume.domain.subscription.SubscriptionStatus
import com.viniciusgrp.lume.domain.summary.MonthlySummary
import com.viniciusgrp.lume.domain.summary.MonthlySummaryCalculator
import com.viniciusgrp.lume.domain.summary.PiggyInput
import com.viniciusgrp.lume.domain.summary.SummaryEntry
import com.viniciusgrp.lume.domain.summary.SummaryScope
import io.github.jan.supabase.gotrue.Auth
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.flow
import java.math.BigDecimal
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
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
    suspend fun installmentProjection(cardId: String?, months: Int): InstallmentProjection =
        InstallmentProjection(emptyList(), emptyList())

    suspend fun subscriptionState(today: LocalDate = LocalDate.now(BrazilZone)): SubscriptionScreenData =
        SubscriptionScreenData(
            emptyList(),
            SubscriptionRadar(emptyList(), emptyList(), emptyList(), BigDecimal.ZERO, BigDecimal.ZERO)
        )

    suspend fun saveSubscription(draft: SubscriptionDraft) = Unit
    suspend fun setSubscriptionStatus(id: String, status: SubscriptionStatus) = Unit
    suspend fun applyPriceAdjustment(id: String, newAmount: BigDecimal) = Unit
    suspend fun acceptSuggestion(suggestion: RecurringSuggestion) = Unit
    suspend fun monthlySummary(month: YearMonth): MonthlySummary =
        MonthlySummaryCalculator.summarize(emptyList(), month)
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
        val group = id(61)
        val start = LocalDate.now(BrazilZone).minusMonths(2).withDayOfMonth(8)
        InstallmentPlanner.split(BigDecimal("3599.90"), 10).forEachIndexed { index, part ->
            val date = start.plusMonths(index.toLong())
            database.transactionDao().insertTransaction(
                Transaction(
                    id = id(70 + index),
                    userId = userId,
                    accountId = nubank.id,
                    categoryId = market.id,
                    transactionType = TransactionType.EXPENSE,
                    amount = part,
                    description = "Notebook",
                    transactionDate = date.atStartOfDay(BrazilZone).toInstant().toEpochMilli(),
                    status = if (date.isAfter(LocalDate.now(BrazilZone))) {
                        TransactionStatus.PENDING
                    } else {
                        TransactionStatus.COMPLETED
                    },
                    installmentNumber = index + 1,
                    installmentTotal = 10,
                    installmentsCount = 10,
                    installmentGroupId = group
                )
            )
        }
        database.subscriptionDao().insert(
            SubscriptionEntity(
                id = id(90),
                userId = userId,
                scope = SubscriptionScope.PERSONAL.name,
                name = "Spotify",
                merchant = "Spotify",
                billingDay = 5,
                currentAmount = BigDecimal("21.90"),
                categoryName = "Assinaturas",
                subcategoryName = "Streaming",
                status = SubscriptionStatus.ACTIVE.name
            )
        )
        listOf(2L, 1L).forEachIndexed { index, monthsAgo ->
            val date = LocalDate.now(BrazilZone).minusMonths(monthsAgo).withDayOfMonth(3)
            database.transactionDao().insertTransaction(
                Transaction(
                    id = id(91 + index),
                    userId = userId,
                    accountId = checking.id,
                    categoryId = home.id,
                    transactionType = TransactionType.EXPENSE,
                    amount = BigDecimal("9.90"),
                    description = "iCloud",
                    transactionDate = date.atStartOfDay(BrazilZone).toInstant().toEpochMilli()
                )
            )
        }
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
        val created = buildExpenses(userId, account?.id, category?.id, draft, notes)
        created.forEach { database.transactionDao().insertTransaction(it) }
        val anchor = created.first()
        if (draft.splitType != null) {
            val split = SettlementCalculator.calculateSplit(
                totalAmount = anchor.amount,
                splitType = draft.splitType,
                member1Income = BigDecimal("6000"),
                member2Income = BigDecimal("4000")
            )
            database.transactionSplitDao().insertSplits(
                listOf(
                    TransactionSplit(UUID.randomUUID().toString(), anchor.id, "voce", draft.splitType, split.member1Amount),
                    TransactionSplit(UUID.randomUUID().toString(), anchor.id, "parceiro", draft.splitType, split.member2Amount)
                )
            )
        }
        if (account != null) {
            val updated = if (account.accountType == AccountType.CREDIT_CARD) {
                account.copy(balance = account.balance + anchor.amount, updatedAt = System.currentTimeMillis())
            } else {
                account.copy(balance = account.balance - anchor.amount, updatedAt = System.currentTimeMillis())
            }
            database.accountDao().updateAccount(updated)
        }
        created.forEach { sync.pushTransaction(it) }
        ticks.emit(Unit)
    }

    override suspend fun addToPiggy(id: String, amount: BigDecimal) {
        val piggy = database.piggyBankDao().get(id) ?: return
        val next = (piggy.currentAmount + amount).min(piggy.targetAmount)
        val applied = next - piggy.currentAmount
        database.piggyBankDao().insert(piggy.copy(currentAmount = next))
        if (applied.signum() > 0) {
            database.piggyDepositDao().insert(
                PiggyDepositEntity(
                    id = UUID.randomUUID().toString(),
                    piggyId = piggy.id,
                    userId = piggy.userId,
                    amount = applied,
                    depositedAt = System.currentTimeMillis()
                )
            )
        }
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
                merchant = item.merchant,
                installmentsCount = item.installmentsCount ?: 1,
                installmentNumber = item.installmentNumber ?: 1,
                perInstallment = item.installmentPerParcel == true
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
                it.transactionDate <= System.currentTimeMillis() &&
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
                    status = status,
                    installmentNumber = row.installment_number,
                    installmentTotal = row.installment_total,
                    installmentsCount = row.installments_count,
                    installmentGroupId = row.installment_group_id
                )
            )
        }
        val remoteSubscriptions = sync.pullSubscriptions(userId)
        remoteSubscriptions.forEach { row ->
            database.subscriptionDao().insert(row.toEntity())
        }
        if (remote.isNotEmpty() || remoteSubscriptions.isNotEmpty()) ticks.emit(Unit)
    }

    private suspend fun load(): FinanceSnapshot {
        val userId = currentUserId()
        val accounts = database.accountDao().list(userId)
        val categories = database.categoryDao().listForUser(userId).associateBy { it.id }
        val checking = accounts.filter { it.accountType != AccountType.CREDIT_CARD }
        val cards = accounts.filter { it.accountType == AccountType.CREDIT_CARD }
        val txs = database.transactionDao().list(userId)
        val todayEnd = LocalDate.now(BrazilZone).plusDays(1).atStartOfDay(BrazilZone).toInstant().toEpochMilli()
        val visible = txs.filter { it.transactionDate < todayEnd }
        val subscriptions = database.subscriptionDao().list(userId).map { it.toRecord() }
        val radar = SubscriptionRadarEngine.evaluate(
            subscriptions,
            chargeObservations(txs, database.capturedNotificationDao().pending(userId)),
            LocalDate.now(BrazilZone)
        )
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
                val label = it.installmentsCount?.takeIf { count -> count > 1 }?.let { count ->
                    val number = it.installmentNumber ?: 1
                    if (it.installmentPerParcel == true) "parcela $number/$count" else "${count}x"
                }
                NotificationSnapshot(it.id, it.bankName, it.merchant, it.amount.toDouble(), label)
            },
                expenses = visible.map { tx ->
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
            },
            accounts = accounts.map {
                AccountChoice(it.id, it.name, it.accountType == AccountType.CREDIT_CARD)
            },
            subscriptionMonthly = radar.monthlyTotal.toDouble(),
            subscriptionAnnual = radar.annualTotal.toDouble(),
            subscriptionAlerts = radar.adjustments.size,
            subscriptionUpcoming = radar.upcoming.size
        )
    }

    override suspend fun installmentProjection(cardId: String?, months: Int): InstallmentProjection {
        val userId = currentUserId()
        ensureSeed()
        val accountsById = database.accountDao().list(userId).associateBy { it.id }
        val lines = database.transactionDao().list(userId).mapNotNull { tx ->
            val total = when {
                tx.installmentsCount > 1 -> tx.installmentsCount
                (tx.installmentTotal ?: 0) > 1 -> tx.installmentTotal ?: return@mapNotNull null
                else -> return@mapNotNull null
            }
            val account = tx.accountId?.let { accountsById[it] }
            InstallmentLine(
                id = tx.id,
                groupId = tx.installmentGroupId ?: tx.id,
                description = tx.description ?: "Compra",
                cardId = tx.accountId,
                cardName = account?.name ?: "Cartão",
                amount = tx.amount,
                number = tx.installmentNumber ?: 1,
                total = total,
                month = YearMonth.from(localDate(tx.transactionDate)),
                cancelled = tx.status == TransactionStatus.CANCELLED
            )
        }
        return InstallmentPlanner.project(lines, YearMonth.now(BrazilZone), months, cardId?.takeIf { it.isNotBlank() })
    }

    override suspend fun subscriptionState(today: LocalDate): SubscriptionScreenData {
        val userId = currentUserId()
        ensureSeed()
        val subscriptions = database.subscriptionDao().list(userId).map { it.toRecord() }
        val charges = chargeObservations(
            database.transactionDao().list(userId),
            database.capturedNotificationDao().pending(userId)
        )
        return SubscriptionScreenData(
            subscriptions,
            SubscriptionRadarEngine.evaluate(subscriptions, charges, today)
        )
    }

    override suspend fun saveSubscription(draft: SubscriptionDraft) {
        val userId = currentUserId()
        ensureSeed()
        val existing = draft.id?.let { database.subscriptionDao().get(it) }
        val now = System.currentTimeMillis()
        val amount = draft.amount.setScale(2, java.math.RoundingMode.HALF_UP)
        val previous = when {
            existing == null -> null
            existing.currentAmount.compareTo(amount) == 0 -> existing.previousAmount
            else -> existing.currentAmount
        }
        val entity = SubscriptionEntity(
            id = existing?.id ?: UUID.randomUUID().toString(),
            userId = userId,
            householdId = draft.householdId ?: existing?.householdId,
            scope = draft.scope.name,
            name = draft.name.trim(),
            merchant = draft.merchant.trim().ifBlank { draft.name.trim() },
            billingDay = draft.billingDay.coerceIn(1, 31),
            currentAmount = amount,
            previousAmount = previous,
            categoryName = draft.categoryName.ifBlank { "Assinaturas" },
            subcategoryName = draft.subcategoryName.ifBlank { "Recorrente" },
            status = existing?.status ?: SubscriptionStatus.ACTIVE.name,
            createdAt = existing?.createdAt ?: now,
            updatedAt = now
        )
        database.subscriptionDao().insert(entity)
        sync.pushSubscription(entity)
        ticks.emit(Unit)
    }

    override suspend fun setSubscriptionStatus(id: String, status: SubscriptionStatus) {
        val current = database.subscriptionDao().get(id) ?: return
        val updated = current.copy(status = status.name, updatedAt = System.currentTimeMillis())
        database.subscriptionDao().insert(updated)
        sync.pushSubscription(updated)
        ticks.emit(Unit)
    }

    override suspend fun applyPriceAdjustment(id: String, newAmount: BigDecimal) {
        val current = database.subscriptionDao().get(id) ?: return
        val updated = current.copy(
            previousAmount = current.currentAmount,
            currentAmount = newAmount.setScale(2, java.math.RoundingMode.HALF_UP),
            updatedAt = System.currentTimeMillis()
        )
        database.subscriptionDao().insert(updated)
        sync.pushSubscription(updated)
        ticks.emit(Unit)
    }

    override suspend fun acceptSuggestion(suggestion: RecurringSuggestion) {
        saveSubscription(
            SubscriptionDraft(
                name = suggestion.merchant,
                merchant = suggestion.merchant,
                billingDay = suggestion.billingDay,
                amount = suggestion.typicalAmount,
                categoryName = "Assinaturas",
                subcategoryName = "Recorrente",
                scope = SubscriptionScope.PERSONAL
            )
        )
    }

    override suspend fun monthlySummary(month: YearMonth): MonthlySummary {
        val userId = currentUserId()
        ensureSeed()
        val categories = database.categoryDao().listForUser(userId).associateBy { it.id }
        val entries = database.transactionDao().list(userId).mapNotNull { it.toSummaryEntry(categories) }
        val (start, end) = monthBounds(month)
        val savedByPiggy = database.piggyDepositDao().between(userId, start, end)
            .groupBy { it.piggyId }
            .mapValues { (_, items) -> items.fold(BigDecimal.ZERO) { acc, item -> acc + item.amount } }
        val piggies = database.piggyBankDao().list(userId).map {
            PiggyInput(
                name = it.name,
                family = it.isFamily,
                savedInMonth = savedByPiggy[it.id] ?: BigDecimal.ZERO,
                current = it.currentAmount,
                target = it.targetAmount
            )
        }
        return MonthlySummaryCalculator.summarize(entries, month, piggies)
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

    private fun buildExpenses(
        userId: String,
        accountId: String?,
        categoryId: String?,
        draft: ExpenseDraft,
        notes: String
    ): List<Transaction> {
        val description = draft.description.ifBlank { draft.merchant ?: "Gasto" }
        val count = draft.installmentsCount.coerceIn(1, InstallmentPlanner.MAX_COUNT)
        if (count <= 1) {
            return listOf(
                Transaction(
                    id = UUID.randomUUID().toString(),
                    userId = userId,
                    accountId = accountId,
                    categoryId = categoryId,
                    transactionType = TransactionType.EXPENSE,
                    amount = draft.amount,
                    description = description,
                    notes = notes,
                    transactionDate = System.currentTimeMillis(),
                    status = TransactionStatus.COMPLETED
                )
            )
        }
        val today = LocalDate.now(BrazilZone)
        val planned = InstallmentPlanner.plan(
            amount = draft.amount,
            count = count,
            startDate = today,
            groupId = UUID.randomUUID().toString(),
            startNumber = draft.installmentNumber.coerceIn(1, count),
            perInstallment = draft.perInstallment
        ).filter { it.amount.signum() > 0 }
        if (planned.isEmpty()) {
            return buildExpenses(userId, accountId, categoryId, draft.copy(installmentsCount = 1), notes)
        }
        val firstId = UUID.randomUUID().toString()
        return planned.mapIndexed { index, parcel ->
            Transaction(
                id = if (index == 0) firstId else UUID.randomUUID().toString(),
                userId = userId,
                accountId = accountId,
                categoryId = categoryId,
                transactionType = TransactionType.EXPENSE,
                amount = parcel.amount,
                description = description,
                notes = notes,
                transactionDate = parcel.date.atStartOfDay(BrazilZone).toInstant().toEpochMilli(),
                status = if (parcel.date.isAfter(today)) TransactionStatus.PENDING else TransactionStatus.COMPLETED,
                installmentNumber = parcel.number,
                installmentTotal = parcel.total,
                installmentsCount = parcel.total,
                installmentGroupId = parcel.groupId,
                parentTransactionId = if (index == 0) null else firstId
            )
        }
    }

    private fun chargeObservations(
        transactions: List<Transaction>,
        notifications: List<CapturedNotificationEntity>
    ): List<ChargeObservation> {
        val fromTransactions = transactions.mapNotNull { tx ->
            if (tx.transactionType != TransactionType.EXPENSE || tx.status == TransactionStatus.CANCELLED) {
                return@mapNotNull null
            }
            if (tx.installmentsCount > 1 || (tx.installmentTotal ?: 0) > 1 || tx.installmentGroupId != null) {
                return@mapNotNull null
            }
            val merchant = tx.description?.trim().orEmpty()
            if (merchant.isBlank()) return@mapNotNull null
            ChargeObservation(merchant, tx.amount, localDate(tx.transactionDate))
        }
        val fromNotifications = notifications.map {
            ChargeObservation(it.merchant, it.amount, localDate(it.createdAt))
        }
        return fromTransactions + fromNotifications
    }

    private fun Transaction.toSummaryEntry(categories: Map<String, Category>): SummaryEntry? {
        if (transactionType != TransactionType.EXPENSE || status == TransactionStatus.CANCELLED) return null
        val category = categoryId?.let { categories[it] }
        val parent = category?.parentId?.let { categories[it] }
        val scope = if (householdId != null || notes?.contains("payer:") == true) {
            SummaryScope.FAMILY
        } else {
            SummaryScope.PERSONAL
        }
        return SummaryEntry(
            scope = scope,
            yearMonth = YearMonth.from(localDate(transactionDate)),
            amount = amount,
            category = parent?.name ?: category?.name ?: "Outros",
            subcategory = if (parent != null) category?.name.orEmpty() else ""
        )
    }

    private fun localDate(epoch: Long): LocalDate =
        Instant.ofEpochMilli(epoch).atZone(BrazilZone).toLocalDate()

    private fun monthBounds(month: YearMonth): Pair<Long, Long> {
        val start = month.atDay(1).atStartOfDay(BrazilZone).toInstant().toEpochMilli()
        val end = month.plusMonths(1).atDay(1).atStartOfDay(BrazilZone).toInstant().toEpochMilli() - 1
        return start to end
    }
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
                        packageName = packageName,
                        installmentNumber = decision.spend.installment?.number,
                        installmentsCount = decision.spend.installment?.total,
                        installmentPerParcel = decision.spend.installment?.perInstallment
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
                        merchant = decision.spend.merchant,
                        installmentsCount = decision.spend.installment?.total ?: 1,
                        installmentNumber = decision.spend.installment?.number ?: 1,
                        perInstallment = decision.spend.installment?.perInstallment == true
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

private fun SubscriptionEntity.toRecord() = SubscriptionRecord(
    id = id,
    name = name,
    merchant = merchant,
    billingDay = billingDay,
    currentAmount = currentAmount,
    previousAmount = previousAmount,
    scope = runCatching { SubscriptionScope.valueOf(scope) }.getOrDefault(SubscriptionScope.PERSONAL),
    categoryName = categoryName,
    subcategoryName = subcategoryName,
    status = runCatching { SubscriptionStatus.valueOf(status) }.getOrDefault(SubscriptionStatus.ACTIVE)
)

private fun RemoteSubscription.toEntity() = SubscriptionEntity(
    id = id,
    userId = user_id,
    householdId = household_id,
    scope = scope.uppercase(),
    name = name,
    merchant = merchant,
    billingDay = billing_day,
    currentAmount = BigDecimal.valueOf(current_amount),
    previousAmount = previous_amount?.let { BigDecimal.valueOf(it) },
    categoryName = category_name,
    subcategoryName = subcategory_name,
    status = status.uppercase()
)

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

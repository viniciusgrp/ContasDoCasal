package com.viniciusgrp.lume.data.remote

import com.viniciusgrp.lume.data.local.entity.NotificationRuleEntity
import com.viniciusgrp.lume.data.local.entity.SubscriptionEntity
import com.viniciusgrp.lume.data.local.entity.Transaction
import com.viniciusgrp.lume.data.local.entity.UserProfile
import com.viniciusgrp.lume.data.repository.AuthRepository
import com.viniciusgrp.lume.data.repository.LocalUser
import io.github.jan.supabase.gotrue.Auth
import io.github.jan.supabase.postgrest.Postgrest
import kotlinx.serialization.Serializable
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Empurra e puxa tabelas lume_* quando existe sessão e chaves.
 * Qualquer falha de rede é ignorada para o app seguir offline.
 */
@Singleton
class SupabaseSync @Inject constructor(
    private val postgrest: Postgrest,
    private val auth: Auth,
    private val authRepository: AuthRepository
) {
    suspend fun pushTransaction(transaction: Transaction) {
        if (!canSync(transaction.userId)) return
        runCatching {
            postgrest.from("lume_transactions").upsert(
                RemoteTransaction(
                    id = transaction.id,
                    user_id = transaction.userId,
                    account_id = null,
                    category_id = null,
                    transaction_type = transaction.transactionType.name.lowercase(),
                    amount = transaction.amount.toDouble(),
                    description = transaction.description,
                    notes = transaction.notes,
                    transaction_date = java.time.Instant.ofEpochMilli(transaction.transactionDate)
                        .atZone(java.time.ZoneId.of("America/Sao_Paulo"))
                        .toLocalDate()
                        .toString(),
                    status = transaction.status.name.lowercase(),
                    installment_number = transaction.installmentNumber,
                    installment_total = transaction.installmentTotal,
                    installments_count = transaction.installmentsCount,
                    installment_group_id = transaction.installmentGroupId
                )
            )
        }
    }

    suspend fun pushSubscription(subscription: SubscriptionEntity) {
        if (!canSync(subscription.userId)) return
        runCatching {
            postgrest.from("lume_subscriptions").upsert(
                RemoteSubscription(
                    id = subscription.id,
                    user_id = subscription.userId,
                    household_id = subscription.householdId,
                    scope = subscription.scope.lowercase(),
                    name = subscription.name,
                    merchant = subscription.merchant,
                    billing_day = subscription.billingDay,
                    current_amount = subscription.currentAmount.toDouble(),
                    previous_amount = subscription.previousAmount?.toDouble(),
                    category_name = subscription.categoryName,
                    subcategory_name = subscription.subcategoryName,
                    status = subscription.status.lowercase()
                )
            )
        }
    }

    suspend fun pushProfilePix(profile: UserProfile) {
        if (!canSync(profile.id)) return
        runCatching {
            postgrest.from("lume_profiles").upsert(
                RemoteProfilePix(
                    id = profile.id,
                    display_name = profile.displayName,
                    pix_key = profile.pixKey,
                    pix_merchant_name = profile.pixMerchantName,
                    pix_city = profile.pixCity
                )
            )
        }
    }

    suspend fun pushRule(rule: NotificationRuleEntity) {
        if (!canSync(rule.userId)) return
        runCatching {
            postgrest.from("lume_notification_rules").upsert(
                RemoteRule(
                    id = rule.id,
                    user_id = rule.userId,
                    merchant_contains = rule.merchantContains,
                    category_name = rule.categoryName,
                    subcategory_name = rule.subcategoryName,
                    auto_approve = rule.autoApprove,
                    split_with_family = rule.splitWithFamily,
                    split_type = rule.splitType,
                    enabled = rule.enabled
                )
            )
        }
    }

    suspend fun pullTransactions(userId: String): List<RemoteTransaction> {
        if (!canSync(userId)) return emptyList()
        return runCatching {
            postgrest.from("lume_transactions").select {
                filter { eq("user_id", userId) }
            }.decodeList<RemoteTransaction>()
        }.getOrDefault(emptyList())
    }

    suspend fun pullSubscriptions(userId: String): List<RemoteSubscription> {
        if (!canSync(userId)) return emptyList()
        return runCatching {
            postgrest.from("lume_subscriptions").select {
                filter { eq("user_id", userId) }
            }.decodeList<RemoteSubscription>()
        }.getOrDefault(emptyList())
    }

    private fun canSync(userId: String): Boolean {
        if (!authRepository.isSupabaseConfigured()) return false
        if (!LocalUser.isRemoteUuid(userId)) return false
        return auth.currentUserOrNull()?.id == userId
    }
}

@Serializable
data class RemoteTransaction(
    val id: String,
    val user_id: String,
    val account_id: String? = null,
    val category_id: String? = null,
    val transaction_type: String,
    val amount: Double,
    val description: String? = null,
    val notes: String? = null,
    val transaction_date: String,
    val status: String,
    val installment_number: Int? = null,
    val installment_total: Int? = null,
    val installments_count: Int = 1,
    val installment_group_id: String? = null
)

@Serializable
data class RemoteSubscription(
    val id: String,
    val user_id: String,
    val household_id: String? = null,
    val scope: String,
    val name: String,
    val merchant: String,
    val billing_day: Int,
    val current_amount: Double,
    val previous_amount: Double? = null,
    val category_name: String = "",
    val subcategory_name: String = "",
    val status: String = "active"
)

@Serializable
data class RemoteProfilePix(
    val id: String,
    val display_name: String? = null,
    val pix_key: String? = null,
    val pix_merchant_name: String? = null,
    val pix_city: String? = null
)

@Serializable
data class RemoteRule(
    val id: String,
    val user_id: String,
    val merchant_contains: String,
    val category_name: String,
    val subcategory_name: String,
    val auto_approve: Boolean,
    val split_with_family: Boolean,
    val split_type: String? = null,
    val enabled: Boolean
)

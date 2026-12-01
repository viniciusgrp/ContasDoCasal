package com.viniciusgrp.lume.domain.notification

import com.viniciusgrp.lume.data.local.entity.SplitType

data class NotificationRule(
    val id: String,
    val merchantContains: String,
    val categoryName: String,
    val subcategoryName: String,
    val autoApprove: Boolean,
    val splitWithFamily: Boolean,
    val splitType: SplitType?,
    val enabled: Boolean = true
)

sealed class NotificationIntake {
    data object Drop : NotificationIntake()
    data class Queue(val spend: ParsedBankSpend) : NotificationIntake()
    data class AutoApprove(
        val spend: ParsedBankSpend,
        val rule: NotificationRule
    ) : NotificationIntake()
}

object NotificationRuleEngine {
    fun match(merchant: String, rules: List<NotificationRule>): NotificationRule? {
        val folded = merchant.lowercase()
        return rules.firstOrNull { rule ->
            rule.enabled && rule.merchantContains.isNotBlank() &&
                folded.contains(rule.merchantContains.lowercase())
        }
    }

    fun decide(
        packageName: String,
        text: String,
        enabledPackages: Set<String>,
        rules: List<NotificationRule>
    ): NotificationIntake {
        if (packageName !in enabledPackages) return NotificationIntake.Drop
        val spend = BankNotificationParsers.parse(packageName, text) ?: return NotificationIntake.Drop
        val rule = match(spend.merchant, rules)
        return if (rule != null && rule.autoApprove) {
            NotificationIntake.AutoApprove(spend, rule)
        } else {
            NotificationIntake.Queue(spend)
        }
    }
}

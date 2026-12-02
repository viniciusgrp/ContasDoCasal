package com.viniciusgrp.lume.domain.subscription

import com.viniciusgrp.lume.domain.format.BrMoney
import java.math.BigDecimal
import java.math.RoundingMode
import java.text.Normalizer
import java.time.LocalDate
import java.time.YearMonth
import java.time.temporal.ChronoUnit
import java.util.Locale

enum class SubscriptionScope { PERSONAL, FAMILY }

enum class SubscriptionStatus { ACTIVE, PAUSED }

data class SubscriptionRecord(
    val id: String,
    val name: String,
    val merchant: String,
    val billingDay: Int,
    val currentAmount: BigDecimal,
    val previousAmount: BigDecimal?,
    val scope: SubscriptionScope,
    val categoryName: String,
    val subcategoryName: String,
    val status: SubscriptionStatus
)

data class ChargeObservation(
    val merchant: String,
    val amount: BigDecimal,
    val date: LocalDate
)

data class RecurringSuggestion(
    val merchant: String,
    val typicalAmount: BigDecimal,
    val months: List<YearMonth>,
    val billingDay: Int
)

data class PriceAdjustment(
    val subscriptionId: String,
    val name: String,
    val previous: BigDecimal,
    val current: BigDecimal,
    val delta: BigDecimal,
    val percent: BigDecimal?,
    val message: String
)

data class UpcomingCharge(
    val subscriptionId: String,
    val name: String,
    val amount: BigDecimal,
    val date: LocalDate,
    val daysUntil: Int
)

data class SubscriptionRadar(
    val suggestions: List<RecurringSuggestion>,
    val adjustments: List<PriceAdjustment>,
    val upcoming: List<UpcomingCharge>,
    val monthlyTotal: BigDecimal,
    val annualTotal: BigDecimal
)

data class SubscriptionScreenData(
    val subscriptions: List<SubscriptionRecord>,
    val radar: SubscriptionRadar
)

object SubscriptionRadarEngine {
    private const val UPCOMING_WINDOW_DAYS = 7

    fun evaluate(
        subscriptions: List<SubscriptionRecord>,
        charges: List<ChargeObservation>,
        today: LocalDate
    ): SubscriptionRadar {
        val active = subscriptions.filter { it.status == SubscriptionStatus.ACTIVE }
        val monthly = active.fold(BigDecimal.ZERO) { acc, item -> acc + item.currentAmount }
            .setScale(2, RoundingMode.HALF_UP)
        return SubscriptionRadar(
            suggestions = detectRecurring(charges, subscriptions),
            adjustments = active.mapNotNull { adjustmentFor(it, charges) },
            upcoming = upcoming(active, today),
            monthlyTotal = monthly,
            annualTotal = monthly.multiply(BigDecimal(12)).setScale(2, RoundingMode.HALF_UP)
        )
    }

    fun detectRecurring(
        charges: List<ChargeObservation>,
        subscriptions: List<SubscriptionRecord>
    ): List<RecurringSuggestion> {
        return charges
            .filter { it.merchant.isNotBlank() && it.amount.signum() > 0 }
            .groupBy { normalize(it.merchant) }
            .mapNotNull { (key, items) ->
                if (key.isBlank()) return@mapNotNull null
                val months = items.map { YearMonth.from(it.date) }.distinct().sorted()
                if (months.size < 2) return@mapNotNull null
                if (subscriptions.any { matches(it.merchant, items.first().merchant) }) return@mapNotNull null
                val latest = items.maxBy { it.date }
                val day = billingDay(items)
                RecurringSuggestion(
                    merchant = latest.merchant.trim(),
                    typicalAmount = latest.amount.setScale(2, RoundingMode.HALF_UP),
                    months = months,
                    billingDay = day
                )
            }
            .sortedBy { it.merchant.lowercase(Locale.ROOT) }
    }

    fun adjustmentFor(
        subscription: SubscriptionRecord,
        charges: List<ChargeObservation>
    ): PriceAdjustment? {
        val latest = charges
            .filter { matches(subscription.merchant, it.merchant) }
            .maxByOrNull { it.date }
            ?: return null
        return priceAdjustment(subscription, latest.amount)
    }

    fun priceAdjustment(subscription: SubscriptionRecord, newAmount: BigDecimal): PriceAdjustment? {
        val registered = subscription.currentAmount.setScale(2, RoundingMode.HALF_UP)
        val next = newAmount.setScale(2, RoundingMode.HALF_UP)
        if (next.compareTo(registered) <= 0) return null
        val delta = next.subtract(registered).setScale(2, RoundingMode.HALF_UP)
        val percent = if (registered.compareTo(BigDecimal.ZERO) == 0) {
            null
        } else {
            delta.multiply(BigDecimal(100)).divide(registered, 1, RoundingMode.HALF_UP)
        }
        val message = if (percent == null) {
            "${subscription.name} passou a ${BrMoney.format(next)}"
        } else {
            "${subscription.name} subiu de ${BrMoney.format(registered)} para ${BrMoney.format(next)} (+${BrMoney.percent(percent)})"
        }
        return PriceAdjustment(
            subscriptionId = subscription.id,
            name = subscription.name,
            previous = registered,
            current = next,
            delta = delta,
            percent = percent,
            message = message
        )
    }

    fun upcoming(subscriptions: List<SubscriptionRecord>, today: LocalDate): List<UpcomingCharge> {
        return subscriptions
            .filter { it.status == SubscriptionStatus.ACTIVE }
            .mapNotNull { subscription ->
                val date = nextBillingDate(subscription.billingDay, today)
                val days = ChronoUnit.DAYS.between(today, date).toInt()
                if (days !in 0..UPCOMING_WINDOW_DAYS) return@mapNotNull null
                UpcomingCharge(
                    subscriptionId = subscription.id,
                    name = subscription.name,
                    amount = subscription.currentAmount.setScale(2, RoundingMode.HALF_UP),
                    date = date,
                    daysUntil = days
                )
            }
            .sortedBy { it.daysUntil }
    }

    fun nextBillingDate(billingDay: Int, today: LocalDate): LocalDate {
        val thisMonth = dateInMonth(today, billingDay)
        if (!thisMonth.isBefore(today)) return thisMonth
        return dateInMonth(today.plusMonths(1), billingDay)
    }

    fun normalize(raw: String): String {
        val decomposed = Normalizer.normalize(raw.trim(), Normalizer.Form.NFD)
        return decomposed
            .replace("\\p{Mn}+".toRegex(), "")
            .lowercase(Locale.ROOT)
            .replace(Regex("[^a-z0-9]+"), " ")
            .trim()
    }

    fun matches(subscriptionMerchant: String, chargeMerchant: String): Boolean {
        val left = normalize(subscriptionMerchant)
        val right = normalize(chargeMerchant)
        if (left.isBlank() || right.isBlank()) return false
        if (left == right) return true
        if (minOf(left.length, right.length) < 4) return false
        return right.contains(left) || left.contains(right)
    }

    private fun billingDay(items: List<ChargeObservation>): Int {
        val counted = items.groupingBy { it.date.dayOfMonth.coerceIn(1, 31) }.eachCount()
        val top = counted.maxOf { it.value }
        val candidates = counted.filterValues { it == top }.keys
        if (candidates.size == 1) return candidates.first()
        return items.maxBy { it.date }.date.dayOfMonth.coerceIn(1, 31)
    }

    private fun dateInMonth(monthAnchor: LocalDate, billingDay: Int): LocalDate {
        val day = billingDay.coerceIn(1, monthAnchor.lengthOfMonth())
        return monthAnchor.withDayOfMonth(day)
    }
}

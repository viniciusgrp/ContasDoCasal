package com.viniciusgrp.lume.domain.installment

import com.viniciusgrp.lume.domain.format.BrMonth
import java.math.BigDecimal
import java.math.RoundingMode
import java.time.LocalDate
import java.time.YearMonth

data class PlannedInstallment(
    val number: Int,
    val total: Int,
    val amount: BigDecimal,
    val date: LocalDate,
    val groupId: String
)

data class InstallmentLine(
    val id: String,
    val groupId: String,
    val description: String,
    val cardId: String?,
    val cardName: String,
    val amount: BigDecimal,
    val number: Int,
    val total: Int,
    val month: YearMonth,
    val cancelled: Boolean = false
)

data class CardMonthTotal(
    val cardId: String?,
    val cardName: String,
    val totalCents: Long
)

data class MonthProjection(
    val month: YearMonth,
    val totalCents: Long,
    val byCard: List<CardMonthTotal>
)

data class PurchaseProjection(
    val groupId: String,
    val description: String,
    val cardId: String?,
    val cardName: String,
    val currentNumber: Int,
    val total: Int,
    val committedCents: Long,
    val paidCents: Long,
    val remainingCents: Long,
    val endMonth: YearMonth,
    val label: String
)

data class InstallmentProjection(
    val months: List<MonthProjection>,
    val purchases: List<PurchaseProjection>
)

object InstallmentPlanner {
    const val MIN_COUNT = 1
    const val MAX_COUNT = 24

    fun split(total: BigDecimal, count: Int): List<BigDecimal> {
        require(count in MIN_COUNT..MAX_COUNT) { "Parcelas devem ficar entre $MIN_COUNT e $MAX_COUNT" }
        val cents = total.setScale(2, RoundingMode.HALF_UP).movePointRight(2).longValueExact()
        val base = cents / count
        val remainder = (cents % count).toInt()
        return List(count) { index ->
            val parcel = if (index < remainder) base + 1 else base
            BigDecimal.valueOf(parcel, 2)
        }
    }

    fun plan(
        amount: BigDecimal,
        count: Int,
        startDate: LocalDate,
        groupId: String,
        startNumber: Int = 1,
        perInstallment: Boolean = false
    ): List<PlannedInstallment> {
        val safeCount = count.coerceIn(MIN_COUNT, MAX_COUNT)
        val numbers = if (perInstallment) {
            (startNumber.coerceIn(1, safeCount)..safeCount).toList()
        } else {
            (1..safeCount).toList()
        }
        val amounts = if (perInstallment) {
            val parcel = amount.setScale(2, RoundingMode.HALF_UP)
            List(numbers.size) { parcel }
        } else {
            split(amount, safeCount)
        }
        return numbers.mapIndexed { index, number ->
            PlannedInstallment(
                number = number,
                total = safeCount,
                amount = amounts[index],
                date = startDate.plusMonths(index.toLong()),
                groupId = groupId
            )
        }
    }

    fun project(
        lines: List<InstallmentLine>,
        reference: YearMonth,
        months: Int,
        cardId: String?
    ): InstallmentProjection {
        val horizon = months.coerceIn(6, 12)
        val active = lines.filter { line ->
            !line.cancelled && (cardId == null || line.cardId == cardId)
        }
        val window = (0 until horizon).map { reference.plusMonths(it.toLong()) }
        val monthRows = window.map { month ->
            val inMonth = active.filter { it.month == month }
            val byCard = inMonth
                .groupBy { it.cardId to it.cardName }
                .map { (key, items) ->
                    CardMonthTotal(
                        cardId = key.first,
                        cardName = key.second,
                        totalCents = items.sumOf { it.amount.toCents() }
                    )
                }
                .sortedByDescending { it.totalCents }
            MonthProjection(
                month = month,
                totalCents = inMonth.sumOf { it.amount.toCents() },
                byCard = byCard
            )
        }
        val purchases = active
            .groupBy { it.groupId }
            .map { (group, items) -> toPurchase(group, items, reference) }
            .filter { it.endMonth >= reference }
            .sortedWith(compareBy({ it.endMonth }, { it.description }))
        return InstallmentProjection(monthRows, purchases)
    }

    private fun toPurchase(
        groupId: String,
        items: List<InstallmentLine>,
        reference: YearMonth
    ): PurchaseProjection {
        val ordered = items.sortedWith(compareBy({ it.month }, { it.number }))
        val head = ordered.first()
        val total = ordered.maxOf { it.total }
        val end = ordered.maxOf { it.month }
        val current = ordered.filter { it.month <= reference }.maxOfOrNull { it.number } ?: 0
        val committed = ordered.sumOf { it.amount.toCents() }
        val paid = ordered.filter { it.month < reference }.sumOf { it.amount.toCents() }
        return PurchaseProjection(
            groupId = groupId,
            description = head.description,
            cardId = head.cardId,
            cardName = head.cardName,
            currentNumber = current,
            total = total,
            committedCents = committed,
            paidCents = paid,
            remainingCents = committed - paid,
            endMonth = end,
            label = "$current/$total · termina em ${BrMonth.short(end)}"
        )
    }
}

fun BigDecimal.toCents(): Long =
    setScale(2, RoundingMode.HALF_UP).movePointRight(2).longValueExact()

fun Long.centsToDecimal(): BigDecimal = BigDecimal.valueOf(this, 2)

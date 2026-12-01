package com.viniciusgrp.lume.domain.summary

import java.math.BigDecimal
import java.math.RoundingMode
import java.time.YearMonth

enum class SummaryScope { PERSONAL, FAMILY, CONSOLIDATED }

data class SummaryEntry(
    val scope: SummaryScope,
    val yearMonth: YearMonth,
    val amount: BigDecimal,
    val category: String,
    val subcategory: String,
    val type: String = "expense"
)

data class PiggyInput(
    val name: String,
    val family: Boolean,
    val savedInMonth: BigDecimal,
    val current: BigDecimal,
    val target: BigDecimal
)

data class ScopeComparison(
    val scope: SummaryScope,
    val current: BigDecimal,
    val previous: BigDecimal,
    val delta: BigDecimal,
    val percent: BigDecimal?
)

data class CategoryDelta(
    val category: String,
    val subcategory: String,
    val label: String,
    val current: BigDecimal,
    val previous: BigDecimal,
    val delta: BigDecimal,
    val percent: BigDecimal?
)

data class PiggyEvolution(
    val name: String,
    val family: Boolean,
    val savedInMonth: BigDecimal,
    val current: BigDecimal,
    val target: BigDecimal,
    val progress: BigDecimal
)

data class MonthlySummary(
    val month: YearMonth,
    val previousMonth: YearMonth,
    val scopes: List<ScopeComparison>,
    val increased: List<CategoryDelta>,
    val saved: List<CategoryDelta>,
    val piggies: List<PiggyEvolution>
)

object MonthlySummaryCalculator {
    fun summarize(
        entries: List<SummaryEntry>,
        month: YearMonth,
        piggies: List<PiggyInput> = emptyList()
    ): MonthlySummary {
        val previous = month.minusMonths(1)
        val expenses = entries.filter { it.type == "expense" }
        val scopes = listOf(SummaryScope.PERSONAL, SummaryScope.FAMILY, SummaryScope.CONSOLIDATED).map { scope ->
            compare(scope, expenses, month, previous)
        }
        val deltas = categoryDeltas(expenses, month, previous)
        return MonthlySummary(
            month = month,
            previousMonth = previous,
            scopes = scopes,
            increased = deltas.filter { it.delta.signum() > 0 }.sortedByDescending { it.delta },
            saved = deltas.filter { it.delta.signum() < 0 }.sortedBy { it.delta },
            piggies = piggies.map { piggy ->
                val target = piggy.target.setScale(2, RoundingMode.HALF_UP)
                val current = piggy.current.setScale(2, RoundingMode.HALF_UP)
                val progress = if (target.signum() <= 0) {
                    BigDecimal.ZERO.setScale(4)
                } else {
                    current.divide(target, 4, RoundingMode.HALF_UP).min(BigDecimal.ONE.setScale(4))
                }
                PiggyEvolution(
                    name = piggy.name,
                    family = piggy.family,
                    savedInMonth = piggy.savedInMonth.setScale(2, RoundingMode.HALF_UP),
                    current = current,
                    target = target,
                    progress = progress
                )
            }
        )
    }

    fun percentChange(current: BigDecimal, previous: BigDecimal): BigDecimal? {
        val now = current.setScale(2, RoundingMode.HALF_UP)
        val before = previous.setScale(2, RoundingMode.HALF_UP)
        if (before.compareTo(BigDecimal.ZERO) == 0) {
            return if (now.compareTo(BigDecimal.ZERO) == 0) {
                BigDecimal.ZERO.setScale(1)
            } else {
                null
            }
        }
        return now.subtract(before)
            .multiply(BigDecimal(100))
            .divide(before, 1, RoundingMode.HALF_UP)
    }

    private fun compare(
        scope: SummaryScope,
        expenses: List<SummaryEntry>,
        month: YearMonth,
        previous: YearMonth
    ): ScopeComparison {
        val current = sum(expenses, scope, month)
        val before = sum(expenses, scope, previous)
        return ScopeComparison(
            scope = scope,
            current = current,
            previous = before,
            delta = current.subtract(before).setScale(2, RoundingMode.HALF_UP),
            percent = percentChange(current, before)
        )
    }

    private fun sum(expenses: List<SummaryEntry>, scope: SummaryScope, month: YearMonth): BigDecimal {
        return expenses
            .filter { it.yearMonth == month && matches(scope, it.scope) }
            .fold(BigDecimal.ZERO) { acc, entry -> acc + entry.amount }
            .setScale(2, RoundingMode.HALF_UP)
    }

    private fun matches(wanted: SummaryScope, actual: SummaryScope): Boolean {
        return wanted == SummaryScope.CONSOLIDATED || wanted == actual
    }

    private fun categoryDeltas(
        expenses: List<SummaryEntry>,
        month: YearMonth,
        previous: YearMonth
    ): List<CategoryDelta> {
        val keys = expenses
            .filter { it.yearMonth == month || it.yearMonth == previous }
            .map { it.category to it.subcategory }
            .distinct()
        return keys.map { (category, subcategory) ->
            val current = sumCategory(expenses, month, category, subcategory)
            val before = sumCategory(expenses, previous, category, subcategory)
            val label = if (subcategory.isBlank()) category else "$category › $subcategory"
            CategoryDelta(
                category = category,
                subcategory = subcategory,
                label = label,
                current = current,
                previous = before,
                delta = current.subtract(before).setScale(2, RoundingMode.HALF_UP),
                percent = percentChange(current, before)
            )
        }
    }

    private fun sumCategory(
        expenses: List<SummaryEntry>,
        month: YearMonth,
        category: String,
        subcategory: String
    ): BigDecimal {
        return expenses
            .filter {
                it.yearMonth == month && it.category == category && it.subcategory == subcategory
            }
            .fold(BigDecimal.ZERO) { acc, entry -> acc + entry.amount }
            .setScale(2, RoundingMode.HALF_UP)
    }
}

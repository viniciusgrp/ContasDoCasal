package com.viniciusgrp.lume.domain.summary

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.math.BigDecimal
import java.time.YearMonth

class MonthlySummaryCalculatorTest {

    private val month = YearMonth.of(2026, 12)

    @Test
    fun `compara pessoal familia e consolidado com o mes anterior`() {
        val summary = MonthlySummaryCalculator.summarize(sample(), month)
        val personal = summary.scopes.first { it.scope == SummaryScope.PERSONAL }
        val family = summary.scopes.first { it.scope == SummaryScope.FAMILY }
        val consolidated = summary.scopes.first { it.scope == SummaryScope.CONSOLIDATED }

        assertEquals(BigDecimal("130.00"), personal.current)
        assertEquals(BigDecimal("40.00"), personal.previous)
        assertEquals(BigDecimal("90.00"), personal.delta)
        assertEquals(BigDecimal("225.0"), personal.percent)

        assertEquals(BigDecimal("50.00"), family.current)
        assertEquals(BigDecimal("80.00"), family.previous)
        assertEquals(BigDecimal("-30.00"), family.delta)
        assertEquals(BigDecimal("-37.5"), family.percent)

        assertEquals(BigDecimal("180.00"), consolidated.current)
        assertEquals(BigDecimal("120.00"), consolidated.previous)
        assertEquals(BigDecimal("60.00"), consolidated.delta)
        assertEquals(BigDecimal("50.0"), consolidated.percent)
        assertEquals(month.minusMonths(1), summary.previousMonth)
    }

    @Test
    fun `lista o que subiu e o que economizou por categoria`() {
        val summary = MonthlySummaryCalculator.summarize(sample(), month)
        assertEquals(
            listOf("Alimentação › Mercado", "Saúde › Farmácia", "Lazer › Streaming"),
            summary.increased.map { it.label }
        )
        assertEquals(BigDecimal("60.00"), summary.increased.first().delta)
        assertEquals(listOf("Moradia › Aluguel"), summary.saved.map { it.label })
        assertEquals(BigDecimal("-30.00"), summary.saved.single().delta)
        assertNull(summary.increased.first { it.subcategory == "Farmácia" }.percent)
    }

    @Test
    fun `variacao percentual com mes anterior zerado`() {
        val onlyCurrent = listOf(
            entry(SummaryScope.PERSONAL, month, "10.00", "Saúde", "Farmácia")
        )
        val personal = MonthlySummaryCalculator.summarize(onlyCurrent, month)
            .scopes.first { it.scope == SummaryScope.PERSONAL }
        assertEquals(BigDecimal("10.00"), personal.current)
        assertEquals(BigDecimal("0.00"), personal.previous)
        assertNull(personal.percent)

        val empty = MonthlySummaryCalculator.summarize(emptyList(), month)
            .scopes.first { it.scope == SummaryScope.CONSOLIDATED }
        assertEquals(BigDecimal("0.00"), empty.current)
        assertEquals(BigDecimal("0.00"), empty.previous)
        assertEquals(BigDecimal("0.0"), empty.percent)
    }

    @Test
    fun `mostra quanto foi guardado no cofrinho e o progresso da meta`() {
        val summary = MonthlySummaryCalculator.summarize(
            entries = emptyList(),
            month = month,
            piggies = listOf(
                PiggyInput(
                    name = "Reserva",
                    family = false,
                    savedInMonth = BigDecimal("200"),
                    current = BigDecimal("21000"),
                    target = BigDecimal("30000")
                )
            )
        )
        val piggy = summary.piggies.single()
        assertEquals(BigDecimal("200.00"), piggy.savedInMonth)
        assertEquals(BigDecimal("0.7000"), piggy.progress)
    }

    private fun sample(): List<SummaryEntry> = listOf(
        entry(SummaryScope.PERSONAL, month, "100.00", "Alimentação", "Mercado"),
        entry(SummaryScope.PERSONAL, month.minusMonths(1), "40.00", "Alimentação", "Mercado"),
        entry(SummaryScope.FAMILY, month, "50.00", "Moradia", "Aluguel"),
        entry(SummaryScope.FAMILY, month.minusMonths(1), "80.00", "Moradia", "Aluguel"),
        entry(SummaryScope.PERSONAL, month, "10.00", "Lazer", "Streaming"),
        entry(SummaryScope.PERSONAL, month, "20.00", "Saúde", "Farmácia"),
        entry(SummaryScope.PERSONAL, month, "999.00", "Renda", "Salário", type = "income")
    )

    private fun entry(
        scope: SummaryScope,
        month: YearMonth,
        amount: String,
        category: String,
        subcategory: String,
        type: String = "expense"
    ) = SummaryEntry(scope, month, BigDecimal(amount), category, subcategory, type)
}

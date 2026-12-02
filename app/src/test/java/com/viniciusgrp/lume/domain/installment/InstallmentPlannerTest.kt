package com.viniciusgrp.lume.domain.installment

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.math.BigDecimal
import java.time.LocalDate
import java.time.YearMonth

class InstallmentPlannerTest {

    @Test
    fun `divide centavos sem erro de arredondamento`() {
        val three = InstallmentPlanner.split(BigDecimal("100.00"), 3)
        assertEquals(BigDecimal("33.34"), three[0])
        assertEquals(BigDecimal("33.33"), three[1])
        assertEquals(BigDecimal("33.33"), three[2])
        assertEquals(0, three.fold(BigDecimal.ZERO, BigDecimal::add).compareTo(BigDecimal("100.00")))

        val six = InstallmentPlanner.split(BigDecimal("10.00"), 6)
        assertEquals(0, six.fold(BigDecimal.ZERO, BigDecimal::add).compareTo(BigDecimal("10.00")))
        assertEquals(BigDecimal("1.67"), six[0])
        assertEquals(BigDecimal("1.66"), six[5])

        val cent = InstallmentPlanner.split(BigDecimal("0.01"), 3)
        assertEquals(0, cent.fold(BigDecimal.ZERO, BigDecimal::add).compareTo(BigDecimal("0.01")))
        assertEquals(BigDecimal("0.01"), cent[0])
        assertEquals(BigDecimal("0.00"), cent[2])
    }

    @Test
    fun `projeta mes a mes e filtra por cartao`() {
        val lines = listOf(
            line("g1", "Notebook", "card-a", "Nubank", 1, 3, YearMonth.of(2026, 12), "100.00"),
            line("g1", "Notebook", "card-a", "Nubank", 2, 3, YearMonth.of(2027, 1), "100.00"),
            line("g1", "Notebook", "card-a", "Nubank", 3, 3, YearMonth.of(2027, 2), "100.00"),
            line("g2", "Sofá", "card-b", "Itaú", 1, 2, YearMonth.of(2026, 12), "50.00"),
            line("g2", "Sofá", "card-b", "Itaú", 2, 2, YearMonth.of(2027, 1), "50.00")
        )
        val projection = InstallmentPlanner.project(
            lines = lines,
            reference = YearMonth.of(2026, 12),
            months = 6,
            cardId = null
        )
        assertEquals(6, projection.months.size)
        assertEquals(15_000L, projection.months[0].totalCents)
        assertEquals(15_000L, projection.months[1].totalCents)
        assertEquals(10_000L, projection.months[2].totalCents)
        assertEquals(0L, projection.months[3].totalCents)
        assertEquals(2, projection.months[0].byCard.size)

        val notebook = projection.purchases.first { it.groupId == "g1" }
        assertEquals("1/3 · termina em fev/2027", notebook.label)
        assertEquals(30_000L, notebook.committedCents)
        assertEquals(0L, notebook.paidCents)

        val filtered = InstallmentPlanner.project(lines, YearMonth.of(2026, 12), 6, "card-b")
        assertEquals(5_000L, filtered.months[0].totalCents)
        assertEquals(0L, filtered.months[2].totalCents)
        assertTrue(filtered.purchases.all { it.cardId == "card-b" })
        assertEquals(1, filtered.purchases.size)
    }

    @Test
    fun `mostra progresso da compra e o mes em que termina`() {
        val lines = (1..10).map { number ->
            line(
                groupId = "tv",
                description = "TV",
                cardId = "card-a",
                cardName = "Nubank",
                number = number,
                total = 10,
                month = YearMonth.of(2026, 10).plusMonths((number - 1).toLong()),
                amount = "200.00"
            )
        }
        val projection = InstallmentPlanner.project(
            lines = lines,
            reference = YearMonth.of(2026, 12),
            months = 12,
            cardId = "card-a"
        )
        val purchase = projection.purchases.single()
        assertEquals("3/10 · termina em jul/2027", purchase.label)
        assertEquals(2_000_00L, purchase.committedCents)
        assertEquals(400_00L, purchase.paidCents)
        assertEquals(1_600_00L, purchase.remainingCents)
        assertEquals(200_00L, projection.months.first().totalCents)
    }

    @Test
    fun `plano gera datas mensais a partir da compra`() {
        val planned = InstallmentPlanner.plan(
            amount = BigDecimal("90.00"),
            count = 3,
            startDate = LocalDate.of(2026, 12, 8),
            groupId = "grupo"
        )
        assertEquals(listOf(1, 2, 3), planned.map { it.number })
        assertEquals(LocalDate.of(2027, 2, 8), planned.last().date)
        assertEquals(0, planned.sumOf { it.amount }.compareTo(BigDecimal("90.00")))
    }

    private fun line(
        groupId: String,
        description: String,
        cardId: String,
        cardName: String,
        number: Int,
        total: Int,
        month: YearMonth,
        amount: String
    ) = InstallmentLine(
        id = "$groupId-$number",
        groupId = groupId,
        description = description,
        cardId = cardId,
        cardName = cardName,
        amount = BigDecimal(amount),
        number = number,
        total = total,
        month = month
    )
}

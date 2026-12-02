package com.viniciusgrp.lume.domain.subscription

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.math.BigDecimal
import java.time.LocalDate
import java.time.YearMonth

class SubscriptionRadarEngineTest {

    @Test
    fun `detecta comerciante recorrente em meses distintos`() {
        val charges = listOf(
            charge("Spotify", "21.90", LocalDate.of(2026, 10, 5)),
            charge("Spotify", "21.90", LocalDate.of(2026, 11, 5)),
            charge("Netflix", "39.90", LocalDate.of(2026, 11, 12))
        )
        val suggestions = SubscriptionRadarEngine.detectRecurring(charges, emptyList())
        assertEquals(1, suggestions.size)
        assertEquals("Spotify", suggestions.single().merchant)
        assertEquals(0, suggestions.single().typicalAmount.compareTo(BigDecimal("21.90")))
        assertEquals(5, suggestions.single().billingDay)
        assertEquals(listOf(YearMonth.of(2026, 10), YearMonth.of(2026, 11)), suggestions.single().months)
    }

    @Test
    fun `nao sugere servico que ja esta cadastrado`() {
        val charges = listOf(
            charge("Spotify", "21.90", LocalDate.of(2026, 10, 5)),
            charge("Spotify", "21.90", LocalDate.of(2026, 11, 5))
        )
        val suggestions = SubscriptionRadarEngine.detectRecurring(
            charges,
            listOf(subscription("Spotify", "21.90"))
        )
        assertTrue(suggestions.isEmpty())
    }

    @Test
    fun `calcula reajuste em reais e percentual`() {
        val adjustment = SubscriptionRadarEngine.priceAdjustment(
            subscription("Spotify", "21.90"),
            BigDecimal("24.90")
        )
        assertEquals(0, adjustment!!.delta.compareTo(BigDecimal("3.00")))
        assertEquals(0, adjustment.percent!!.compareTo(BigDecimal("13.7")))
        assertEquals(
            "Spotify subiu de R$ 21,90 para R$ 24,90 (+13,7%)",
            adjustment.message
        )
    }

    @Test
    fun `reajuste com valor anterior zerado nao divide por zero`() {
        val adjustment = SubscriptionRadarEngine.priceAdjustment(
            subscription("Spotify", "0.00"),
            BigDecimal("24.90")
        )
        assertNull(adjustment!!.percent)
        assertEquals("Spotify passou a R$ 24,90", adjustment.message)
        assertNull(
            SubscriptionRadarEngine.priceAdjustment(
                subscription("Spotify", "24.90"),
                BigDecimal("21.90")
            )
        )
    }

    @Test
    fun `destaca cobrancas dos proximos 7 dias e totaliza so as ativas`() {
        val today = LocalDate.of(2026, 12, 1)
        val spotify = subscription("Spotify", "21.90", day = 5)
        val academia = subscription("Academia", "120.00", day = 20)
        val nuvem = subscription("Nuvem", "30.00", day = 1, status = SubscriptionStatus.PAUSED)
        val upcoming = SubscriptionRadarEngine.upcoming(listOf(spotify, academia, nuvem), today)
        assertEquals(listOf("Spotify"), upcoming.map { it.name })
        assertEquals(4, upcoming.single().daysUntil)

        val radar = SubscriptionRadarEngine.evaluate(
            subscriptions = listOf(spotify, academia, nuvem),
            charges = emptyList(),
            today = today
        )
        assertEquals(0, radar.monthlyTotal.compareTo(BigDecimal("141.90")))
        assertEquals(0, radar.annualTotal.compareTo(BigDecimal("1702.80")))
        assertEquals(1, radar.upcoming.size)
    }

    @Test
    fun `cobranca de hoje entra na janela e a de 8 dias fica de fora`() {
        val today = LocalDate.of(2026, 12, 10)
        val todayCharge = subscription("Hoje", "10.00", day = 10)
        val later = subscription("Depois", "10.00", day = 18)
        val names = SubscriptionRadarEngine.upcoming(listOf(todayCharge, later), today).map { it.name }
        assertEquals(listOf("Hoje"), names)
        assertEquals(0, SubscriptionRadarEngine.upcoming(listOf(todayCharge), today).single().daysUntil)
    }

    private fun charge(merchant: String, amount: String, date: LocalDate) =
        ChargeObservation(merchant, BigDecimal(amount), date)

    private fun subscription(
        name: String,
        amount: String,
        day: Int = 5,
        status: SubscriptionStatus = SubscriptionStatus.ACTIVE
    ) = SubscriptionRecord(
        id = name.lowercase(),
        name = name,
        merchant = name,
        billingDay = day,
        currentAmount = BigDecimal(amount),
        previousAmount = null,
        scope = SubscriptionScope.PERSONAL,
        categoryName = "Assinaturas",
        subcategoryName = "Streaming",
        status = status
    )
}

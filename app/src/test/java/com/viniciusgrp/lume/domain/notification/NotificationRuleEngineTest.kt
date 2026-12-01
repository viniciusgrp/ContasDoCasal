package com.viniciusgrp.lume.domain.notification

import com.viniciusgrp.lume.data.local.entity.SplitType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class NotificationRuleEngineTest {

    private val zonaSul = NotificationRule(
        id = "1",
        merchantContains = "Zona Sul",
        categoryName = "Alimentação",
        subcategoryName = "Mercado",
        autoApprove = true,
        splitWithFamily = true,
        splitType = SplitType.EQUAL
    )

    private val nubank = setOf("com.nu.production")

    @Test
    fun `estabelecimento conhecido aprova e divide com a familia`() {
        val decision = NotificationRuleEngine.decide(
            packageName = "com.nu.production",
            text = "Compra de R$ 148,90 aprovada em Supermercado Zona Sul",
            enabledPackages = nubank,
            rules = listOf(zonaSul)
        )
        assertTrue(decision is NotificationIntake.AutoApprove)
        val approved = decision as NotificationIntake.AutoApprove
        assertEquals("Alimentação", approved.rule.categoryName)
        assertEquals("Mercado", approved.rule.subcategoryName)
        assertEquals(SplitType.EQUAL, approved.rule.splitType)
        assertTrue(approved.rule.autoApprove)
        assertTrue(approved.rule.splitWithFamily)
        assertEquals("Supermercado Zona Sul", approved.spend.merchant)
    }

    @Test
    fun `sem regra o gasto entra na fila`() {
        val decision = NotificationRuleEngine.decide(
            packageName = "com.nu.production",
            text = "Compra aprovada de R$ 32,40 em Uber",
            enabledPackages = nubank,
            rules = listOf(zonaSul)
        )
        assertTrue(decision is NotificationIntake.Queue)
    }

    @Test
    fun `promo e banco desligado sao descartados`() {
        val promo = NotificationRuleEngine.decide(
            packageName = "com.nu.production",
            text = "Aproveite cashback de R$ 10,00",
            enabledPackages = nubank,
            rules = listOf(zonaSul)
        )
        val disabled = NotificationRuleEngine.decide(
            packageName = "com.itau",
            text = "Compra de R$ 10,00 em Zona Sul",
            enabledPackages = nubank,
            rules = listOf(zonaSul)
        )
        assertTrue(promo is NotificationIntake.Drop)
        assertTrue(disabled is NotificationIntake.Drop)
    }
}

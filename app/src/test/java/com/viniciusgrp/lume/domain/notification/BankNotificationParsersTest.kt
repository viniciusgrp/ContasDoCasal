package com.viniciusgrp.lume.domain.notification

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.math.BigDecimal

class BankNotificationParsersTest {

    @Test
    fun `le compras e pix dos principais bancos`() {
        assertSpend(
            "com.nu.production",
            "Compra de R$ 148,90 aprovada em Supermercado Zona Sul",
            "Nubank",
            "Supermercado Zona Sul",
            "148.90",
            BankSpendKind.CREDIT
        )
        assertSpend(
            "com.itau",
            "Compra aprovada de R$ 32,40 em Uber",
            "Itaú",
            "Uber",
            "32.40",
            BankSpendKind.CREDIT
        )
        assertSpend(
            "br.com.intermedium",
            "Compra no débito de R$ 20,00 em Padaria",
            "Banco Inter",
            "Padaria",
            "20.00",
            BankSpendKind.DEBIT
        )
        assertSpend(
            "com.bradesco",
            "Compra realizada no cartão final 1234 de R$ 10,00 em ESTABELECIMENTO",
            "Bradesco",
            "ESTABELECIMENTO",
            "10.00",
            BankSpendKind.CREDIT
        )
        assertSpend(
            "com.santander.app",
            "Compra de R$ 20,00 em LOJA",
            "Santander",
            "LOJA",
            "20.00",
            BankSpendKind.CREDIT
        )
        assertSpend(
            "com.c6bank.app",
            "Compra de R$ 15,00 aprovada em Farmácia",
            "C6 Bank",
            "Farmácia",
            "15.00",
            BankSpendKind.CREDIT
        )
        assertSpend(
            "com.mercadopago.wallet",
            "Você pagou R$ 25,00 para Loja X",
            "Mercado Pago",
            "Loja X",
            "25.00",
            BankSpendKind.CREDIT
        )
        assertSpend(
            "com.picpay",
            "Pagamento de R$ 10,00 para Fulano",
            "PicPay",
            "Fulano",
            "10.00",
            BankSpendKind.CREDIT
        )
        assertSpend(
            "br.com.bb.android",
            "Compra de R$ 99,90 em POSTO",
            "Banco do Brasil",
            "POSTO",
            "99.90",
            BankSpendKind.CREDIT
        )
        assertSpend(
            "com.nu.production",
            "Pix enviado de R$ 42,00 para Maria",
            "Nubank",
            "Maria",
            "42.00",
            BankSpendKind.PIX_SENT
        )
    }

    @Test
    fun `rejeita promocao otp pix recebido e texto sem valor`() {
        assertNull(BankNotificationParsers.parse("com.nu.production", "Seu código de verificação é 123456"))
        assertNull(BankNotificationParsers.parse("com.itau", "Aproveite 20% de desconto no app"))
        assertNull(BankNotificationParsers.parse("com.picpay", "Você recebeu um Pix de R$ 50,00"))
        assertNull(BankNotificationParsers.parse("com.bradesco", "Compra aprovada em Loja sem valor"))
        assertNull(BankNotificationParsers.parse("com.whatsapp", "Compra de R$ 10,00 em Loja"))
    }

    private fun assertSpend(
        packageName: String,
        text: String,
        bank: String,
        merchant: String,
        amount: String,
        kind: BankSpendKind
    ) {
        val parsed = BankNotificationParsers.parse(packageName, text)
        assertEquals(bank, parsed?.bankName)
        assertEquals(merchant, parsed?.merchant)
        assertEquals(BigDecimal(amount), parsed?.amount)
        assertEquals(kind, parsed?.kind)
    }
}

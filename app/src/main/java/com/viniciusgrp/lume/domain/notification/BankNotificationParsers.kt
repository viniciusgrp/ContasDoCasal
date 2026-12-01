package com.viniciusgrp.lume.domain.notification

import java.math.BigDecimal
import java.text.Normalizer
import java.util.Locale

enum class BankSpendKind {
    CREDIT,
    DEBIT,
    PIX_SENT
}

data class ParsedBankSpend(
    val bankName: String,
    val merchant: String,
    val amount: BigDecimal,
    val kind: BankSpendKind
)

data class BrazilianBank(
    val displayName: String,
    val packages: Set<String>
)

object BrazilianBanks {
    val all: List<BrazilianBank> = listOf(
        BrazilianBank("Nubank", setOf("com.nu.production")),
        BrazilianBank("Itaú", setOf("com.itau")),
        BrazilianBank("Banco Inter", setOf("br.com.intermedium")),
        BrazilianBank("Bradesco", setOf("com.bradesco")),
        BrazilianBank("Santander", setOf("com.santander.app")),
        BrazilianBank("C6 Bank", setOf("com.c6bank.app")),
        BrazilianBank("Mercado Pago", setOf("com.mercadopago.wallet")),
        BrazilianBank("PicPay", setOf("com.picpay")),
        BrazilianBank("Banco do Brasil", setOf("br.com.bb.android"))
    )

    fun byPackage(packageName: String): BrazilianBank? =
        all.firstOrNull { packageName in it.packages }
}

object BankNotificationParsers {
    private val amountRegex = Regex(
        """R\$\s*([0-9]{1,3}(?:\.[0-9]{3})*,[0-9]{2}|[0-9]+,[0-9]{2})""",
        RegexOption.IGNORE_CASE
    )

    fun parse(packageName: String, text: String): ParsedBankSpend? {
        val bank = BrazilianBanks.byPackage(packageName) ?: return null
        if (shouldIgnore(text)) return null
        val amount = extractAmount(text) ?: return null
        val normalized = fold(text)
        if (!isSpend(normalized)) return null
        val kind = when {
            normalized.contains("pix enviado") || normalized.contains("pix de") && normalized.contains("enviado") ->
                BankSpendKind.PIX_SENT
            normalized.contains("debito") -> BankSpendKind.DEBIT
            else -> BankSpendKind.CREDIT
        }
        val merchant = extractMerchant(bank.displayName, text) ?: return null
        return ParsedBankSpend(bank.displayName, merchant, amount, kind)
    }

    fun shouldIgnore(text: String): Boolean {
        val n = fold(text)
        val blocked = listOf(
            "codigo de verificacao",
            "codigo de seguranca",
            "nao compartilhe",
            "token de acesso",
            "2fa",
            "promocao",
            "aproveite",
            "oferta",
            "desconto",
            "cashback",
            "pix recebido",
            "voce recebeu",
            "recebeu um pix"
        )
        return blocked.any { n.contains(it) }
    }

    fun extractAmount(text: String): BigDecimal? {
        val raw = amountRegex.find(text)?.groupValues?.getOrNull(1) ?: return null
        return raw.replace(".", "").replace(",", ".").toBigDecimalOrNull()
    }

    private fun isSpend(normalized: String): Boolean {
        val hints = listOf("compra", "pagou", "pagamento", "aprovada", "debito", "pix enviado")
        return hints.any { normalized.contains(it) }
    }

    private fun extractMerchant(bank: String, text: String): String? {
        val patterns = listOf(
            Regex("""aprovada em ([^.\n]+)""", RegexOption.IGNORE_CASE),
            Regex("""compra aprovada de R\$\s*[0-9.,]+\s+em ([^.\n]+)""", RegexOption.IGNORE_CASE),
            Regex("""em ([^.\n]+?)(?: no cart[aã]o|$)""", RegexOption.IGNORE_CASE),
            Regex("""para ([^.\n]+)""", RegexOption.IGNORE_CASE)
        )
        val found = patterns.firstNotNullOfOrNull { pattern ->
            pattern.find(text)?.groupValues?.getOrNull(1)?.trim()?.trimEnd('.', ',', ' ')
        } ?: return null
        if (found.length < 2) return null
        if (fold(found) == fold(bank)) return null
        return found
    }

    private fun fold(text: String): String {
        val decomposed = Normalizer.normalize(text, Normalizer.Form.NFD)
        return decomposed
            .replace("\\p{Mn}+".toRegex(), "")
            .lowercase(Locale.ROOT)
    }
}

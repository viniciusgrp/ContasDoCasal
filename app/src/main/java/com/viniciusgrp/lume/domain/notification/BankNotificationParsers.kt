package com.viniciusgrp.lume.domain.notification

import java.math.BigDecimal
import java.text.Normalizer
import java.util.Locale

enum class BankSpendKind {
    CREDIT,
    DEBIT,
    PIX_SENT
}

data class InstallmentHint(
    val number: Int,
    val total: Int,
    val perInstallment: Boolean
)

data class ParsedBankSpend(
    val bankName: String,
    val merchant: String,
    val amount: BigDecimal,
    val kind: BankSpendKind,
    val installment: InstallmentHint? = null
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
        val merchant = extractMerchant(bank.displayName, text)?.let(::stripInstallment) ?: return null
        if (merchant.length < 2) return null
        return ParsedBankSpend(bank.displayName, merchant, amount, kind, extractInstallment(text))
    }

    fun extractInstallment(text: String): InstallmentHint? {
        val parcela = Regex(
            """parcela\s*(\d{1,2})\s*(?:/|de)\s*(\d{1,2})""",
            RegexOption.IGNORE_CASE
        ).find(text)
        if (parcela != null) {
            val number = parcela.groupValues[1].toInt()
            val total = parcela.groupValues[2].toInt()
            if (total in 2..24 && number in 1..total) {
                return InstallmentHint(number, total, perInstallment = true)
            }
        }
        val times = Regex(
            """\bem\s*(\d{1,2})\s*(?:x|vezes)\b""",
            RegexOption.IGNORE_CASE
        ).find(text)
        if (times != null) {
            val total = times.groupValues[1].toInt()
            if (total in 2..24) {
                return InstallmentHint(number = 1, total = total, perInstallment = false)
            }
        }
        return null
    }

    private fun stripInstallment(merchant: String): String {
        return merchant
            .replace(Regex("""\s+em\s+\d{1,2}\s*(?:x|vezes)\b""", RegexOption.IGNORE_CASE), "")
            .replace(Regex("""\s+parcela\s+\d{1,2}\s*(?:/|de)\s*\d{1,2}""", RegexOption.IGNORE_CASE), "")
            .trim()
            .trimEnd('.', ',', ' ')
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

package com.viniciusgrp.lume.domain.format

import java.math.BigDecimal
import java.math.RoundingMode
import java.time.YearMonth
import java.time.ZoneId

val BrazilZone: ZoneId = ZoneId.of("America/Sao_Paulo")

object BrMoney {
    fun format(value: BigDecimal): String {
        val scaled = value.setScale(2, RoundingMode.HALF_UP)
        val negative = scaled.signum() < 0
        val plain = scaled.abs().toPlainString()
        val parts = plain.split(".")
        val grouped = parts[0].reversed().chunked(3).joinToString(".").reversed()
        val text = "R$ $grouped,${parts[1]}"
        return if (negative) "-$text" else text
    }

    fun percent(value: BigDecimal, scale: Int = 1): String {
        val scaled = value.setScale(scale, RoundingMode.HALF_UP)
        val negative = scaled.signum() < 0
        val body = scaled.abs().toPlainString().replace('.', ',')
        return if (negative) "-$body%" else "$body%"
    }
}

object BrMonth {
    private val short = listOf(
        "jan", "fev", "mar", "abr", "mai", "jun",
        "jul", "ago", "set", "out", "nov", "dez"
    )
    private val full = listOf(
        "janeiro", "fevereiro", "março", "abril", "maio", "junho",
        "julho", "agosto", "setembro", "outubro", "novembro", "dezembro"
    )

    fun short(month: YearMonth): String = "${short[month.monthValue - 1]}/${month.year}"

    fun tick(month: YearMonth): String = short[month.monthValue - 1]

    fun full(month: YearMonth): String = "${full[month.monthValue - 1]} de ${month.year}"
}

package com.viniciusgrp.lume.domain.pix

import java.math.BigDecimal
import java.math.RoundingMode
import java.text.Normalizer
import java.util.Locale

/**
 * BR Code estático (EMV QRCPS-MPM) do Banco Central.
 * O valor do acerto entra no campo 54 e o CRC16-CCITT fecha o campo 63.
 */
object PixBrCodeGenerator {
    const val GUI = "br.gov.bcb.pix"

    data class Request(
        val pixKey: String,
        val merchantName: String,
        val merchantCity: String,
        val amount: BigDecimal,
        val description: String = "Acerto Lume"
    )

    fun generate(request: Request): String {
        require(request.pixKey.isNotBlank()) { "Chave Pix obrigatória" }
        val amount = request.amount.setScale(2, RoundingMode.HALF_UP).toPlainString()
        val name = normalize(request.merchantName, 25).ifBlank { "LUME" }
        val city = normalize(request.merchantCity, 15).ifBlank { "BRASIL" }
        val txid = normalize(request.description, 25).replace(" ", "").ifBlank { "ACERTOLUME" }
        val merchantAccount = tlv(
            "26",
            tlv("00", GUI) + tlv("01", request.pixKey.trim())
        )
        val additional = tlv("62", tlv("05", txid))
        val withoutCrc = buildString {
            append(tlv("00", "01"))
            append(tlv("01", "11"))
            append(merchantAccount)
            append(tlv("52", "0000"))
            append(tlv("53", "986"))
            append(tlv("54", amount))
            append(tlv("58", "BR"))
            append(tlv("59", name))
            append(tlv("60", city))
            append(additional)
            append("6304")
        }
        return withoutCrc + crc16Ccitt(withoutCrc)
    }

    fun tlv(id: String, value: String): String {
        require(id.length == 2)
        require(value.length <= 99) { "Campo $id excede 99 caracteres" }
        return id + value.length.toString().padStart(2, '0') + value
    }

    /**
     * CRC-16/CCITT-FALSE: polinômio 0x1021, inicial 0xFFFF, sem reflexão.
     */
    fun crc16Ccitt(payload: String): String {
        var crc = 0xFFFF
        for (byte in payload.toByteArray(Charsets.UTF_8)) {
            crc = crc xor ((byte.toInt() and 0xFF) shl 8)
            repeat(8) {
                crc = if (crc and 0x8000 != 0) {
                    (crc shl 1) xor 0x1021
                } else {
                    crc shl 1
                }
                crc = crc and 0xFFFF
            }
        }
        return crc.toString(16).uppercase(Locale.ROOT).padStart(4, '0')
    }

    fun normalize(input: String, max: Int): String {
        val decomposed = Normalizer.normalize(input, Normalizer.Form.NFD)
        val withoutMarks = decomposed.replace("\\p{Mn}+".toRegex(), "")
        return withoutMarks
            .uppercase(Locale.ROOT)
            .replace("[^A-Z0-9 ]".toRegex(), "")
            .trim()
            .replace("\\s+".toRegex(), " ")
            .take(max)
    }
}

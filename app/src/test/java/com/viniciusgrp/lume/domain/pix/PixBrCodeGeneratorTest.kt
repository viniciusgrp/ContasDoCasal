package com.viniciusgrp.lume.domain.pix

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.math.BigDecimal

class PixBrCodeGeneratorTest {

    @Test
    fun `crc16 ccitt do vetor 123456789 e 29B1`() {
        assertEquals("29B1", PixBrCodeGenerator.crc16Ccitt("123456789"))
    }

    @Test
    fun `br code carrega valor exato chave e crc`() {
        val code = PixBrCodeGenerator.generate(
            PixBrCodeGenerator.Request(
                pixKey = "ana@exemplo.com",
                merchantName = "Ana Souza",
                merchantCity = "São Paulo",
                amount = BigDecimal("340.00"),
                description = "Acerto Lume"
            )
        )

        assertTrue(code.startsWith("000201"))
        assertTrue(code.contains("010211"))
        assertTrue(code.contains("br.gov.bcb.pix"))
        assertTrue(code.contains("ana@exemplo.com"))
        assertFalse(code.contains("ANA@EXEMPLO.COM"))
        assertTrue(code.contains("5406340.00"))
        assertTrue(code.contains("5802BR"))
        assertTrue(code.contains("ACERTOLUME"))
        assertEquals(PixBrCodeGenerator.crc16Ccitt(code.dropLast(4)), code.takeLast(4))
        assertTrue(code.endsWith(code.takeLast(4)))
        assertEquals(4, code.takeLast(4).length)
    }

    @Test
    fun `normaliza acentos e limita nome e cidade`() {
        assertEquals("SAO PAULO", PixBrCodeGenerator.normalize("São Paulo", 15))
        assertEquals("JOSE ACUCAR", PixBrCodeGenerator.normalize("José Açúcar", 25))
        val longName = PixBrCodeGenerator.normalize("A".repeat(40), 25)
        assertEquals(25, longName.length)

        val code = PixBrCodeGenerator.generate(
            PixBrCodeGenerator.Request(
                pixKey = "12345678901",
                merchantName = "José Açúcar da Padaria Central",
                merchantCity = "São Paulo",
                amount = BigDecimal("10.5"),
                description = "Acerto Lume"
            )
        )
        assertTrue(code.contains("JOSE ACUCAR DA PADARIA"))
        assertFalse(code.contains("Ç"))
        assertFalse(code.contains("Ã"))
        assertTrue(code.contains("540510.50"))
        assertTrue(code.contains("6009SAO PAULO"))
    }
}

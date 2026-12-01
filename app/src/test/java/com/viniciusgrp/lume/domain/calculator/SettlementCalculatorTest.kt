package com.viniciusgrp.lume.domain.calculator

import com.viniciusgrp.lume.data.local.entity.SplitType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.math.BigDecimal

/**
 * Testes unitários para o motor de cálculo de acerto do casal
 */
class SettlementCalculatorTest {
    
    @Test
    fun `calculateSettlement quando member1 pagou mais deve retornar que member2 deve pagar`() {
        // Arrange
        val member1Expenses = BigDecimal("1000.00")
        val member2Expenses = BigDecimal("400.00")
        val member1Share = BigDecimal("700.00")
        val member2Share = BigDecimal("700.00")
        
        // Act
        val result = SettlementCalculator.calculateSettlement(
            member1Expenses, member2Expenses, member1Share, member2Share
        )
        
        // Assert
        assertTrue(result.hasSettlement)
        assertEquals("member2", result.payerId)
        assertEquals("member1", result.receiverId)
        assertEquals(BigDecimal("300.00"), result.amount)
    }
    
    @Test
    fun `calculateSettlement quando member2 pagou mais deve retornar que member1 deve pagar`() {
        // Arrange
        val member1Expenses = BigDecimal("400.00")
        val member2Expenses = BigDecimal("1200.00")
        val member1Share = BigDecimal("800.00")
        val member2Share = BigDecimal("800.00")
        
        // Act
        val result = SettlementCalculator.calculateSettlement(
            member1Expenses, member2Expenses, member1Share, member2Share
        )
        
        // Assert
        assertTrue(result.hasSettlement)
        assertEquals("member1", result.payerId)
        assertEquals("member2", result.receiverId)
        assertEquals(BigDecimal("400.00"), result.amount)
    }
    
    @Test
    fun `calculateSettlement quando balanço está zerado não deve ter acerto`() {
        // Arrange
        val member1Expenses = BigDecimal("700.00")
        val member2Expenses = BigDecimal("700.00")
        val member1Share = BigDecimal("700.00")
        val member2Share = BigDecimal("700.00")
        
        // Act
        val result = SettlementCalculator.calculateSettlement(
            member1Expenses, member2Expenses, member1Share, member2Share
        )
        
        // Assert
        assertFalse(result.hasSettlement)
        assertEquals(BigDecimal.ZERO, result.amount)
    }
    
    @Test
    fun `calculateSplit EQUAL deve dividir 50-50`() {
        // Arrange
        val totalAmount = BigDecimal("1000.00")
        
        // Act
        val result = SettlementCalculator.calculateSplit(
            totalAmount, SplitType.EQUAL
        )
        
        // Assert
        assertEquals(BigDecimal("500.00"), result.member1Amount)
        assertEquals(BigDecimal("500.00"), result.member2Amount)
    }
    
    @Test
    fun `calculateSplit PROPORTIONAL deve dividir proporcional à renda`() {
        // Arrange
        val totalAmount = BigDecimal("1000.00")
        val member1Income = BigDecimal("6000.00")
        val member2Income = BigDecimal("4000.00")
        
        // Act
        val result = SettlementCalculator.calculateSplit(
            totalAmount,
            SplitType.PROPORTIONAL,
            member1Income = member1Income,
            member2Income = member2Income
        )
        
        // Assert
        assertEquals(BigDecimal("600.00"), result.member1Amount)
        assertEquals(BigDecimal("400.00"), result.member2Amount)
    }
    
    @Test
    fun `calculateSplit PERCENTAGE deve dividir por percentual customizado`() {
        // Arrange
        val totalAmount = BigDecimal("1000.00")
        val customPercentage = BigDecimal("30") // 30%
        
        // Act
        val result = SettlementCalculator.calculateSplit(
            totalAmount,
            SplitType.PERCENTAGE,
            customPercentage = customPercentage
        )
        
        // Assert
        assertEquals(BigDecimal("300.00"), result.member1Amount)
        assertEquals(BigDecimal("700.00"), result.member2Amount)
    }
    
    @Test
    fun `calculateSplit FIXED_AMOUNT deve dividir por valor fixo`() {
        // Arrange
        val totalAmount = BigDecimal("1000.00")
        val customAmount = BigDecimal("250.00")
        
        // Act
        val result = SettlementCalculator.calculateSplit(
            totalAmount,
            SplitType.FIXED_AMOUNT,
            customAmount = customAmount
        )
        
        // Assert
        assertEquals(BigDecimal("250.00"), result.member1Amount)
        assertEquals(BigDecimal("750.00"), result.member2Amount)
    }
    
    @Test
    fun `calculateSplit FULL deve atribuir 100% a member1`() {
        // Arrange
        val totalAmount = BigDecimal("1000.00")
        
        // Act
        val result = SettlementCalculator.calculateSplit(
            totalAmount, SplitType.FULL
        )
        
        // Assert
        assertEquals(BigDecimal("1000.00"), result.member1Amount)
        assertEquals(BigDecimal.ZERO, result.member2Amount)
    }
}

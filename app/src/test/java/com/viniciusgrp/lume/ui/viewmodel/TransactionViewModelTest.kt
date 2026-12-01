package com.viniciusgrp.lume.ui.viewmodel

import com.viniciusgrp.lume.data.local.entity.SplitType
import com.viniciusgrp.lume.data.preferences.AppPreferencesStore
import com.viniciusgrp.lume.data.repository.FakeFinanceRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.math.BigDecimal

@OptIn(ExperimentalCoroutinesApi::class)
class TransactionViewModelTest {
    
    private lateinit var viewModel: TransactionViewModel
    private lateinit var repository: FakeFinanceRepository
    
    @Before
    fun setup() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        AppPreferencesStore.reset()
        AppPreferencesStore.setFamilyMode(true)
        repository = FakeFinanceRepository()
        viewModel = TransactionViewModel(repository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }
    
    @Test
    fun `setAmount deve atualizar o valor`() {
        // Act
        viewModel.setAmount("100.50")
        
        // Assert
        assertEquals("100.50", viewModel.amount.value)
    }
    
    @Test
    fun `setDescription deve atualizar a descrição`() {
        // Act
        viewModel.setDescription("Almoço")
        
        // Assert
        assertEquals("Almoço", viewModel.description.value)
    }
    
    @Test
    fun `setDivideWithFamily false deve limpar preview`() = runTest {
        // Arrange
        viewModel.setAmount("100")
        viewModel.setDivideWithFamily(true)
        
        // Act
        viewModel.setDivideWithFamily(false)
        
        // Assert
        assertFalse(viewModel.divideWithFamily.value)
        assertNull(viewModel.splitPreview.value)
    }
    
    @Test
    fun `setSplitType EQUAL deve dividir 50-50`() = runTest {
        // Arrange
        viewModel.setAmount("100")
        viewModel.setDivideWithFamily(true)
        
        // Act
        viewModel.setSplitType(SplitType.EQUAL)
        
        // Wait for calculation
        kotlinx.coroutines.delay(100)
        
        // Assert
        val preview = viewModel.splitPreview.value
        assertNotNull(preview)
        assertEquals(50.0, preview!!.member1Amount, 0.01)
        assertEquals(50.0, preview.member2Amount, 0.01)
    }
    
    @Test
    fun `setSplitType PROPORTIONAL deve dividir proporcionalmente`() = runTest {
        // Arrange
        viewModel.setAmount("100")
        viewModel.setDivideWithFamily(true)
        
        // Act
        viewModel.setSplitType(SplitType.PROPORTIONAL)
        
        // Wait for calculation
        kotlinx.coroutines.delay(100)
        
        // Assert
        val preview = viewModel.splitPreview.value
        assertNotNull(preview)
        // Com renda 6000 e 4000, deve ser 60/40
        assertEquals(60.0, preview!!.member1Amount, 0.01)
        assertEquals(40.0, preview.member2Amount, 0.01)
    }

    @Test
    fun `saveTransaction grava o gasto e a divisao no repositorio`() = runTest {
        viewModel.setAmount("80,00")
        viewModel.setDescription("Padaria")
        viewModel.setDivideWithFamily(true)
        viewModel.setSplitType(SplitType.EQUAL)

        viewModel.saveTransaction()

        assertEquals(1, repository.saved.size)
        assertEquals(BigDecimal("80.00"), repository.saved.first().amount)
        assertEquals("Padaria", repository.saved.first().description)
        assertEquals(SplitType.EQUAL, repository.saved.first().splitType)
        assertFalse(viewModel.isLoading.value)
    }

    @Test
    fun `cartao parcelado mostra a primeira parcela e grava a quantidade`() = runTest {
        viewModel.setCreditCardPayment(true)
        viewModel.setAmount("100")
        viewModel.setInstallmentCount(3)

        assertEquals(BigDecimal("33.34"), viewModel.installmentAmount.value)
        viewModel.saveTransaction()

        assertEquals(3, repository.saved.single().installmentsCount)
    }
}

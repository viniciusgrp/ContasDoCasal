package com.viniciusgrp.lume.ui.viewmodel

import com.viniciusgrp.lume.data.local.entity.SplitType
import com.viniciusgrp.lume.data.preferences.AppPreferencesStore
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class TransactionViewModelTest {
    
    private lateinit var viewModel: TransactionViewModel
    
    @Before
    fun setup() {
        AppPreferencesStore.reset()
        AppPreferencesStore.setFamilyMode(true)
        viewModel = TransactionViewModel()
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
}

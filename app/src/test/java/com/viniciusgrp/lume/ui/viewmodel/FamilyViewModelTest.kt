package com.viniciusgrp.lume.ui.viewmodel

import com.viniciusgrp.lume.data.preferences.AppPreferencesStore
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class FamilyViewModelTest {
    
    private lateinit var viewModel: FamilyViewModel
    
    @Before
    fun setup() {
        AppPreferencesStore.reset()
        viewModel = FamilyViewModel()
    }
    
    @Test
    fun `toggleFamilyMode deve ativar modo família`() = runTest {
        // Act
        viewModel.toggleFamilyMode(true)
        
        // Wait for coroutine
        kotlinx.coroutines.delay(100)
        
        // Assert
        assertTrue(viewModel.familyModeEnabled.value)
    }
    
    @Test
    fun `generateNewCode deve gerar código de 6 caracteres`() = runTest {
        // Arrange
        val oldCode = viewModel.inviteCode.value
        
        // Act
        viewModel.generateNewCode()
        
        // Wait for coroutine
        kotlinx.coroutines.delay(100)
        
        // Assert
        val newCode = viewModel.inviteCode.value
        assertEquals(6, newCode.length)
        assertTrue(newCode != oldCode)
    }
    
    @Test
    fun `inviteLink deve conter o código`() {
        // Arrange
        val code = viewModel.inviteCode.value
        
        // Assert
        assertTrue(viewModel.inviteLink.value.contains(code))
        assertTrue(viewModel.inviteLink.value.startsWith("lume://convite/"))
    }
    
    @Test
    fun `setJoinCode deve atualizar código de entrada`() {
        // Act
        viewModel.setJoinCode("ABC123")
        
        // Assert
        assertEquals("ABC123", viewModel.joinCode.value)
    }
    
    @Test
    fun `showMessage deve definir mensagem de snackbar`() {
        // Act
        viewModel.showMessage("Teste")
        
        // Assert
        assertEquals("Teste", viewModel.snackbarMessage.value)
    }
    
    @Test
    fun `clearSnackbarMessage deve limpar mensagem`() {
        // Arrange
        viewModel.showMessage("Teste")
        
        // Act
        viewModel.clearSnackbarMessage()
        
        // Assert
        assertEquals(null, viewModel.snackbarMessage.value)
    }
}

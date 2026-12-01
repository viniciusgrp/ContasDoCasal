package com.viniciusgrp.lume.ui.viewmodel

import com.viniciusgrp.lume.data.preferences.AppPreferencesStore
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class CustomizationViewModelTest {
    
    private lateinit var viewModel: CustomizationViewModel
    
    @Before
    fun setup() {
        AppPreferencesStore.reset()
        viewModel = CustomizationViewModel()
    }
    
    @Test
    fun `setThemeMode deve atualizar o tema`() = runTest {
        // Act
        viewModel.setThemeMode("dark")
        
        // Assert
        assertEquals("dark", viewModel.themeMode.value)
    }
    
    @Test
    fun `setAccentColor deve atualizar a cor de destaque`() = runTest {
        // Act
        viewModel.setAccentColor("indigo")
        
        // Assert
        assertEquals("indigo", viewModel.accentColor.value)
    }
    
    @Test
    fun `toggleModule deve adicionar módulo quando não existe`() = runTest {
        // Arrange
        val initialModules = viewModel.visibleModules.value
        val newModule = "test_module"
        
        // Act
        viewModel.toggleModule(newModule)
        
        // Assert
        assertTrue(viewModel.visibleModules.value.contains(newModule))
    }
    
    @Test
    fun `toggleModule deve remover módulo quando já existe`() = runTest {
        // Arrange
        val existingModule = "cards"
        
        // Act
        viewModel.toggleModule(existingModule)
        
        // Assert
        assertFalse(viewModel.visibleModules.value.contains(existingModule))
    }
    
    @Test
    fun `setCompactCorners deve atualizar o estado`() = runTest {
        // Act
        viewModel.setCompactCorners(true)
        
        // Assert
        assertTrue(viewModel.compactCorners.value)
    }
    
    @Test
    fun `setHideValues deve atualizar o estado`() = runTest {
        // Act
        viewModel.setHideValues(true)
        
        // Assert
        assertTrue(viewModel.hideValues.value)
    }
}

package com.viniciusgrp.lume.data.local.entity

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Testes para UserPreferences
 */
class UserPreferencesTest {
    
    @Test
    fun `getVisibleModulesList deve retornar lista de módulos`() {
        // Arrange
        val prefs = UserPreferences(
            userId = "test-user",
            visibleHomeModules = "summary,couple_settlement,cards"
        )
        
        // Act
        val modules = prefs.getVisibleModulesList()
        
        // Assert
        assertEquals(3, modules.size)
        assertTrue(modules.contains("summary"))
        assertTrue(modules.contains("couple_settlement"))
        assertTrue(modules.contains("cards"))
    }
    
    @Test
    fun `withUpdatedModules deve atualizar módulos visíveis`() {
        // Arrange
        val prefs = UserPreferences(
            userId = "test-user",
            visibleHomeModules = "summary,cards"
        )
        val newModules = listOf("summary", "cards", "piggy_banks")
        
        // Act
        val updated = prefs.withUpdatedModules(newModules)
        
        // Assert
        assertEquals("summary,cards,piggy_banks", updated.visibleHomeModules)
        assertTrue(updated.updatedAt > prefs.updatedAt)
    }
}

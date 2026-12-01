package com.viniciusgrp.lume.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.viniciusgrp.lume.ui.screens.family.FamilyMember
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.random.Random

@HiltViewModel
class FamilyViewModel @Inject constructor(
    // TODO: Inject repositories
) : ViewModel() {
    
    private val _familyModeEnabled = MutableStateFlow(false)
    val familyModeEnabled: StateFlow<Boolean> = _familyModeEnabled.asStateFlow()
    
    private val _inviteCode = MutableStateFlow(generateInviteCode())
    val inviteCode: StateFlow<String> = _inviteCode.asStateFlow()
    
    private val _inviteLink = MutableStateFlow("lume://convite/${_inviteCode.value}")
    val inviteLink: StateFlow<String> = _inviteLink.asStateFlow()
    
    private val _expiresAt = MutableStateFlow("7 dias")
    val expiresAt: StateFlow<String> = _expiresAt.asStateFlow()
    
    private val _members = MutableStateFlow<List<FamilyMember>>(emptyList())
    val members: StateFlow<List<FamilyMember>> = _members.asStateFlow()
    
    private val _joinCode = MutableStateFlow("")
    val joinCode: StateFlow<String> = _joinCode.asStateFlow()
    
    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()
    
    init {
        loadFamilyData()
    }
    
    private fun loadFamilyData() {
        viewModelScope.launch {
            // TODO: Load from database/Supabase
            _familyModeEnabled.value = false
            _members.value = listOf(
                FamilyMember("1", "Vinícius", "vinicius@exemplo.com", "owner"),
                FamilyMember("2", "Ana", "ana@exemplo.com", "member")
            )
        }
    }
    
    fun toggleFamilyMode(enabled: Boolean) {
        viewModelScope.launch {
            _familyModeEnabled.value = enabled
            
            // TODO: Update in database/Supabase
            // If enabling for first time, create household
            
            if (enabled) {
                showMessage("Modo Família ativado!")
            } else {
                showMessage("Modo Família desativado. Agora o app é 100% pessoal.")
            }
        }
    }
    
    fun generateNewCode() {
        viewModelScope.launch {
            val newCode = generateInviteCode()
            _inviteCode.value = newCode
            _inviteLink.value = "lume://convite/$newCode"
            
            // TODO: Save new invite to database
            
            showMessage("Novo código gerado!")
        }
    }
    
    fun setJoinCode(code: String) {
        _joinCode.value = code
    }
    
    fun joinFamily() {
        viewModelScope.launch {
            // TODO: Call lume_join_household_via_invite() on Supabase
            
            showMessage("Entrando na família...")
            
            kotlinx.coroutines.delay(1000) // Simulate API call
            
            _familyModeEnabled.value = true
            showMessage("Você entrou na família!")
            _joinCode.value = ""
        }
    }
    
    fun showMessage(message: String) {
        _snackbarMessage.value = message
    }
    
    fun clearSnackbarMessage() {
        _snackbarMessage.value = null
    }
    
    private fun generateInviteCode(): String {
        val chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
        return buildString {
            repeat(6) {
                append(chars[Random.nextInt(chars.length)])
            }
        }
    }
}

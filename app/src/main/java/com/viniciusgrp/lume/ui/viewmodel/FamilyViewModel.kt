package com.viniciusgrp.lume.ui.viewmodel

import androidx.lifecycle.ViewModel
import com.viniciusgrp.lume.data.preferences.AppPreferencesStore
import com.viniciusgrp.lume.ui.screens.family.FamilyMember
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import kotlin.random.Random

@HiltViewModel
class FamilyViewModel @Inject constructor() : ViewModel() {

    val familyModeEnabled = AppPreferencesStore.familyModeEnabled

    private val _inviteCode = MutableStateFlow(generateInviteCode())
    val inviteCode: StateFlow<String> = _inviteCode.asStateFlow()

    private val _inviteLink = MutableStateFlow("lume://convite/${_inviteCode.value}")
    val inviteLink: StateFlow<String> = _inviteLink.asStateFlow()

    private val _expiresAt = MutableStateFlow("7 dias")
    val expiresAt: StateFlow<String> = _expiresAt.asStateFlow()

    private val _members = MutableStateFlow(
        listOf(
            FamilyMember("1", "Vinícius", "vinicius@exemplo.com", "owner"),
            FamilyMember("2", "Ana Souza", "ana@exemplo.com", "member")
        )
    )
    val members: StateFlow<List<FamilyMember>> = _members.asStateFlow()

    private val _joinCode = MutableStateFlow(AppPreferencesStore.pendingInviteCode.value.orEmpty())
    val joinCode: StateFlow<String> = _joinCode.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    fun toggleFamilyMode(enabled: Boolean) {
        AppPreferencesStore.setFamilyMode(enabled)
        _snackbarMessage.value = if (enabled) {
            "Modo Família ativado"
        } else {
            "Modo Família desativado. O app ficou 100% pessoal."
        }
    }

    fun generateNewCode() {
        val newCode = generateInviteCode()
        _inviteCode.value = newCode
        _inviteLink.value = "lume://convite/$newCode"
        _snackbarMessage.value = "Novo código gerado"
    }

    fun setJoinCode(code: String) {
        _joinCode.value = code
    }

    fun joinFamily() {
        val code = _joinCode.value.trim()
        if (code.length < 6) {
            _snackbarMessage.value = "Código inválido"
            return
        }
        AppPreferencesStore.setFamilyMode(true)
        AppPreferencesStore.setPendingInvite(null)
        _joinCode.value = ""
        _snackbarMessage.value = "Você entrou na família"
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
            repeat(6) { append(chars[Random.nextInt(chars.length)]) }
        }
    }
}

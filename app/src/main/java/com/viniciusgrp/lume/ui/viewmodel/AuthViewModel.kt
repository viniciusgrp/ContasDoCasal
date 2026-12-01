package com.viniciusgrp.lume.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.viniciusgrp.lume.data.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel para gerenciar autenticação
 */
@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {
    
    private val _isAuthenticated = MutableStateFlow(false)
    val isAuthenticated: StateFlow<Boolean> = _isAuthenticated.asStateFlow()
    
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()
    
    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()
    
    private val _isSupabaseConfigured = MutableStateFlow(true)
    val isSupabaseConfigured: StateFlow<Boolean> = _isSupabaseConfigured.asStateFlow()
    
    init {
        checkAuthStatus()
    }
    
    private fun checkAuthStatus() {
        viewModelScope.launch {
            _isSupabaseConfigured.value = authRepository.isSupabaseConfigured()
            _isAuthenticated.value = authRepository.getCurrentUser() != null
            
            if (_isSupabaseConfigured.value) {
                authRepository.sessionStateFlow().collect { authenticated ->
                    _isAuthenticated.value = authenticated
                }
            }
        }
    }
    
    fun signIn(email: String, password: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            
            val result = authRepository.signInWithEmail(email, password)
            result.fold(
                onSuccess = {
                    _isAuthenticated.value = true
                    _errorMessage.value = null
                },
                onFailure = { error ->
                    _errorMessage.value = error.message ?: "Erro ao fazer login"
                }
            )
            
            _isLoading.value = false
        }
    }
    
    fun signUp(email: String, password: String, displayName: String? = null) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            
            val result = authRepository.signUpWithEmail(email, password, displayName)
            result.fold(
                onSuccess = {
                    _isAuthenticated.value = true
                    _errorMessage.value = null
                },
                onFailure = { error ->
                    _errorMessage.value = error.message ?: "Erro ao criar conta"
                }
            )
            
            _isLoading.value = false
        }
    }
    
    fun signOut() {
        viewModelScope.launch {
            authRepository.signOut()
            _isAuthenticated.value = false
        }
    }
    
    fun clearError() {
        _errorMessage.value = null
    }
}

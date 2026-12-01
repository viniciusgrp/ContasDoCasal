package com.viniciusgrp.lume.data.repository

import com.viniciusgrp.lume.BuildConfig
import io.github.jan.supabase.gotrue.Auth
import io.github.jan.supabase.gotrue.providers.builtin.Email
import io.github.jan.supabase.gotrue.user.UserInfo
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Repository para autenticação com Supabase
 * Usa apenas e-mail e senha (alinhado com o Tá Feito)
 * com persistência automática de sessão
 */
@Singleton
class AuthRepository @Inject constructor(
    private val auth: Auth
) {
    /**
     * Verifica se as credenciais do Supabase estão configuradas
     */
    fun isSupabaseConfigured(): Boolean {
        return BuildConfig.SUPABASE_URL.isNotBlank() && 
               BuildConfig.SUPABASE_PUBLISHABLE_KEY.isNotBlank() &&
               BuildConfig.SUPABASE_URL != "https://mock.supabase.co"
    }
    
    /**
     * Retorna o usuário atualmente autenticado
     */
    fun getCurrentUser(): UserInfo? {
        return auth.currentUserOrNull()
    }
    
    /**
     * Flow do estado de sessão
     */
    fun sessionStateFlow(): Flow<Boolean> = flow {
        auth.sessionStatus.collect { status ->
            emit(status is io.github.jan.supabase.gotrue.SessionStatus.Authenticated)
        }
    }
    
    /**
     * Login com e-mail e senha
     * Sessão é persistida automaticamente pelo Supabase-kt
     */
    suspend fun signInWithEmail(email: String, password: String): Result<UserInfo> {
        return try {
            if (!isSupabaseConfigured()) {
                return Result.failure(Exception("Supabase não configurado. Configure as credenciais em local.properties"))
            }
            
            auth.signInWith(Email) {
                this.email = email
                this.password = password
            }
            
            val user = auth.currentUserOrNull()
            if (user != null) {
                Result.success(user)
            } else {
                Result.failure(Exception("Erro ao obter informações do usuário"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Cadastro com e-mail e senha
     * Sessão é persistida automaticamente após o cadastro
     */
    suspend fun signUpWithEmail(
        email: String,
        password: String,
        displayName: String? = null
    ): Result<UserInfo> {
        return try {
            if (!isSupabaseConfigured()) {
                return Result.failure(Exception("Supabase não configurado. Configure as credenciais em local.properties"))
            }
            
            auth.signUpWith(Email) {
                this.email = email
                this.password = password
                if (displayName != null) {
                    data = buildJsonObject {
                        put("display_name", displayName)
                    }
                }
            }
            
            val user = auth.currentUserOrNull()
            if (user != null) {
                Result.success(user)
            } else {
                Result.failure(Exception("Erro ao criar conta"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Logout
     */
    suspend fun signOut(): Result<Unit> {
        return try {
            if (!isSupabaseConfigured()) {
                return Result.success(Unit)
            }
            auth.signOut()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Recuperação de senha
     */
    suspend fun resetPassword(email: String): Result<Unit> {
        return try {
            if (!isSupabaseConfigured()) {
                return Result.failure(Exception("Supabase não configurado"))
            }
            
            auth.resetPasswordForEmail(email)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

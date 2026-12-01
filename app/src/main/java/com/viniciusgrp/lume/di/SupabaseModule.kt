package com.viniciusgrp.lume.di

import android.content.Context
import com.viniciusgrp.lume.BuildConfig
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.gotrue.Auth
import io.github.jan.supabase.gotrue.FlowType
import io.github.jan.supabase.gotrue.auth
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.realtime.Realtime
import io.github.jan.supabase.realtime.realtime
import javax.inject.Singleton

/**
 * Módulo Hilt para prover o cliente Supabase
 * Configurado para o projeto compartilhado com o Tá Feito
 * 
 * Autenticação: e-mail e senha com persistência de sessão e auto-refresh
 * Project ref: icfiececcfqkvmdntfop (região sa-east-1)
 */
@Module
@InstallIn(SingletonComponent::class)
object SupabaseModule {
    
    @Provides
    @Singleton
    fun provideSupabaseClient(
        @ApplicationContext context: Context
    ): SupabaseClient {
        // Verificar se as credenciais estão configuradas
        val supabaseUrl = BuildConfig.SUPABASE_URL
        val supabaseKey = BuildConfig.SUPABASE_PUBLISHABLE_KEY
        
        if (supabaseUrl.isBlank() || supabaseKey.isBlank()) {
            // Modo offline: retorna cliente mock ou lança exceção controlada
            // Permitir uso local do app mesmo sem configuração do Supabase
            return createMockSupabaseClient()
        }
        
        return createSupabaseClient(
            supabaseUrl = supabaseUrl,
            supabaseKey = supabaseKey
        ) {
            install(Auth) {
                flowType = FlowType.PKCE
                scheme = "lume"
                host = "login"
            }
            install(Postgrest)
            install(Realtime)
        }
    }
    
    @Provides
    fun provideSupabaseAuth(client: SupabaseClient): Auth {
        return client.auth
    }
    
    @Provides
    fun provideSupabasePostgrest(client: SupabaseClient): Postgrest {
        return client.postgrest
    }
    
    @Provides
    fun provideSupabaseRealtime(client: SupabaseClient): Realtime {
        return client.realtime
    }
    
    /**
     * Cliente mock para permitir uso offline do app
     * quando as credenciais do Supabase não estão configuradas
     */
    private fun createMockSupabaseClient(): SupabaseClient {
        // Retorna um cliente com URL e key vazias
        // O app funcionará apenas com Room (modo local)
        return createSupabaseClient(
            supabaseUrl = "https://mock.supabase.co",
            supabaseKey = "mock-key"
        ) {
            install(Auth) {
                flowType = FlowType.PKCE
                scheme = "lume"
                host = "login"
            }
            install(Postgrest)
            install(Realtime)
        }
    }
}

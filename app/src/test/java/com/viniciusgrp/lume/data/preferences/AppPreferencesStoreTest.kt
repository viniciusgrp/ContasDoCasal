package com.viniciusgrp.lume.data.preferences

import com.viniciusgrp.lume.domain.security.BiometricGate
import com.viniciusgrp.lume.domain.security.BiometricGatePolicy
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class AppPreferencesStoreTest {

    @Before
    fun setup() {
        AppPreferencesStore.reset()
    }

    @Test
    fun `bloqueio por biometria fica desligado e pode ser ativado`() {
        assertFalse(AppPreferencesStore.biometricLock.value)
        AppPreferencesStore.setBiometricLock(true)
        assertTrue(AppPreferencesStore.biometricLock.value)
        AppPreferencesStore.setBiometricLock(false)
        assertFalse(AppPreferencesStore.biometricLock.value)
    }

    @Test
    fun `atalho de modo discreto alterna os valores na hora`() {
        assertFalse(AppPreferencesStore.hideValues.value)
        AppPreferencesStore.toggleHideValues()
        assertTrue(AppPreferencesStore.hideValues.value)
        AppPreferencesStore.toggleHideValues()
        assertFalse(AppPreferencesStore.hideValues.value)
    }

    @Test
    fun `aparelho sem biometria nao trava o acesso`() {
        assertEquals(BiometricGate.PROMPT, BiometricGatePolicy.decide(BiometricGatePolicy.SUCCESS))
        assertEquals(BiometricGate.ALLOW, BiometricGatePolicy.decide(BiometricGatePolicy.ERROR_NO_HARDWARE))
        assertEquals(BiometricGate.ALLOW, BiometricGatePolicy.decide(BiometricGatePolicy.ERROR_NONE_ENROLLED))
        assertEquals(BiometricGate.ALLOW, BiometricGatePolicy.decide(BiometricGatePolicy.ERROR_HW_UNAVAILABLE))
        assertEquals(BiometricGate.ALLOW, BiometricGatePolicy.decide(BiometricGatePolicy.ERROR_UNSUPPORTED))
        assertEquals(BiometricGate.ALLOW, BiometricGatePolicy.decide(BiometricGatePolicy.STATUS_UNKNOWN))
    }

    @Test
    fun `modulos novos entram quando a home ainda esta no padrao anterior`() {
        val legacy = listOf(
            "couple_settlement",
            "cards",
            "piggy_banks",
            "reminders",
            "notification_capture"
        )
        val merged = AppPreferencesStore.mergeNewHomeModules(legacy)
        assertTrue(merged.contains("subscription_radar"))
        assertTrue(merged.contains("monthly_summary"))
        assertTrue(merged.contains("installment_projection"))
        val custom = legacy - "cards"
        assertEquals(custom, AppPreferencesStore.mergeNewHomeModules(custom))
    }
}

package com.viniciusgrp.lume.ui.security

import android.os.Build
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import com.viniciusgrp.lume.domain.security.BiometricGate
import com.viniciusgrp.lume.domain.security.BiometricGatePolicy

object AppBiometricPrompt {
    fun authenticators(): Int {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            BiometricManager.Authenticators.BIOMETRIC_WEAK or
                BiometricManager.Authenticators.DEVICE_CREDENTIAL
        } else {
            BiometricManager.Authenticators.BIOMETRIC_WEAK
        }
    }

    fun gate(activity: FragmentActivity): BiometricGate {
        val code = runCatching {
            BiometricManager.from(activity).canAuthenticate(authenticators())
        }.getOrDefault(BiometricGatePolicy.ERROR_NO_HARDWARE)
        return BiometricGatePolicy.decide(code)
    }

    fun authenticate(
        activity: FragmentActivity,
        onSuccess: () -> Unit,
        onError: () -> Unit
    ) {
        if (gate(activity) != BiometricGate.PROMPT) {
            onError()
            return
        }
        val executor = ContextCompat.getMainExecutor(activity)
        val prompt = BiometricPrompt(
            activity,
            executor,
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    onSuccess()
                }

                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                    onError()
                }
            }
        )
        val builder = BiometricPrompt.PromptInfo.Builder()
            .setTitle("Desbloquear o Lume")
            .setSubtitle("Use sua biometria ou a senha do aparelho")
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            builder.setAllowedAuthenticators(authenticators())
        } else {
            builder.setNegativeButtonText("Agora não")
        }
        runCatching { prompt.authenticate(builder.build()) }.onFailure { onError() }
    }
}

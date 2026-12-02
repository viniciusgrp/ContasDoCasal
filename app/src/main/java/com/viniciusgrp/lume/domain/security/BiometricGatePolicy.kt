package com.viniciusgrp.lume.domain.security

enum class BiometricGate {
    PROMPT,
    ALLOW
}

/**
 * Só pede biometria quando o aparelho confirma que consegue autenticar.
 * Qualquer outro código (sem hardware, sem cadastro, hardware ocupado)
 * libera a entrada para não prender a pessoa fora do app.
 */
object BiometricGatePolicy {
    const val SUCCESS = 0
    const val ERROR_HW_UNAVAILABLE = 1
    const val ERROR_NONE_ENROLLED = 11
    const val ERROR_NO_HARDWARE = 12
    const val ERROR_SECURITY_UPDATE_REQUIRED = 15
    const val ERROR_UNSUPPORTED = -2
    const val STATUS_UNKNOWN = -1

    fun decide(statusCode: Int): BiometricGate {
        return if (statusCode == SUCCESS) BiometricGate.PROMPT else BiometricGate.ALLOW
    }
}

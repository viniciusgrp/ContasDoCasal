package com.viniciusgrp.lume.domain.calculator

import com.viniciusgrp.lume.data.local.entity.SplitType
import java.math.BigDecimal
import java.math.RoundingMode

/**
 * Motor de cálculo para acerto entre o casal
 * Calcula quem deve transferir quanto para o outro
 */
object SettlementCalculator {
    
    /**
     * Calcula o acerto entre dois membros do casal
     * 
     * @param member1Expenses Total de despesas pagas por membro 1
     * @param member2Expenses Total de despesas pagas por membro 2
     * @param member1Share Quanto o membro 1 deveria ter pago (já calculado)
     * @param member2Share Quanto o membro 2 deveria ter pago (já calculado)
     * @return Par de (quem paga, quanto paga). Null se não há acerto pendente
     */
    fun calculateSettlement(
        member1Expenses: BigDecimal,
        member2Expenses: BigDecimal,
        member1Share: BigDecimal,
        member2Share: BigDecimal
    ): SettlementResult {
        // Calcular balanço de cada membro (quanto pagou - quanto deveria pagar)
        val member1Balance = member1Expenses - member1Share
        val member2Balance = member2Expenses - member2Share
        
        // Se um membro tem balanço positivo, ele pagou mais do que deveria
        // O outro deve transferir a diferença
        return when {
            member1Balance > BigDecimal.ZERO -> {
                // Membro 1 pagou mais, membro 2 deve transferir
                SettlementResult(
                    payerId = "member2",
                    receiverId = "member1",
                    amount = member1Balance.setScale(2, RoundingMode.HALF_UP)
                )
            }
            member2Balance > BigDecimal.ZERO -> {
                // Membro 2 pagou mais, membro 1 deve transferir
                SettlementResult(
                    payerId = "member1",
                    receiverId = "member2",
                    amount = member2Balance.setScale(2, RoundingMode.HALF_UP)
                )
            }
            else -> {
                // Balanço zerado, não há acerto pendente
                SettlementResult(
                    payerId = null,
                    receiverId = null,
                    amount = BigDecimal.ZERO
                )
            }
        }
    }
    
    /**
     * Calcula a divisão de uma despesa com base no tipo de split
     */
    fun calculateSplit(
        totalAmount: BigDecimal,
        splitType: SplitType,
        member1Income: BigDecimal? = null,
        member2Income: BigDecimal? = null,
        customPercentage: BigDecimal? = null,
        customAmount: BigDecimal? = null
    ): SplitResult {
        return when (splitType) {
            SplitType.EQUAL -> {
                val half = totalAmount.divide(BigDecimal(2), 2, RoundingMode.HALF_UP)
                SplitResult(member1Amount = half, member2Amount = half)
            }
            
            SplitType.PROPORTIONAL -> {
                require(member1Income != null && member2Income != null) {
                    "Rendas são obrigatórias para divisão proporcional"
                }
                val totalIncome = member1Income + member2Income
                val member1Percentage = member1Income.divide(totalIncome, 4, RoundingMode.HALF_UP)
                val member1Amount = totalAmount.multiply(member1Percentage).setScale(2, RoundingMode.HALF_UP)
                val member2Amount = totalAmount - member1Amount
                
                SplitResult(member1Amount = member1Amount, member2Amount = member2Amount)
            }
            
            SplitType.PERCENTAGE -> {
                require(customPercentage != null) {
                    "Percentual é obrigatório para divisão percentual"
                }
                val member1Amount = totalAmount.multiply(customPercentage.divide(BigDecimal(100)))
                    .setScale(2, RoundingMode.HALF_UP)
                val member2Amount = totalAmount - member1Amount
                
                SplitResult(member1Amount = member1Amount, member2Amount = member2Amount)
            }
            
            SplitType.FIXED_AMOUNT -> {
                require(customAmount != null) {
                    "Valor fixo é obrigatório para divisão por valor fixo"
                }
                val member2Amount = totalAmount - customAmount
                
                SplitResult(member1Amount = customAmount, member2Amount = member2Amount)
            }
            
            SplitType.FULL -> {
                // 100% de um membro (por padrão member1)
                SplitResult(member1Amount = totalAmount, member2Amount = BigDecimal.ZERO)
            }
        }
    }
}

data class SettlementResult(
    val payerId: String?, // Quem deve pagar
    val receiverId: String?, // Quem deve receber
    val amount: BigDecimal // Quanto deve ser transferido
) {
    val hasSettlement: Boolean
        get() = payerId != null && receiverId != null && amount > BigDecimal.ZERO
}

data class SplitResult(
    val member1Amount: BigDecimal,
    val member2Amount: BigDecimal
)

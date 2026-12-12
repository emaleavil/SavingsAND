package com.eeema.android.domain.model

import kotlin.math.max

private const val PERCENTAGE_FACTOR = 100.0

data class Transactions(val entries: List<Transaction>) {

    private val transactionsByType: Map<TransactionType, List<Transaction>>
        get() = entries.groupBy { transaction -> transaction.type }

    val incomes: List<Transaction>
        get() = transactionsByType[TransactionType.INCOME].orEmpty()

    val expenses: List<Transaction>
        get() = transactionsByType[TransactionType.EXPENSE].orEmpty()

    val currency: String?
        get() = entries.firstOrNull()?.amount?.currency

    val spentPercentage: Float
        get() {
            val incomeTotal = incomes.totalMinor()
            if (incomeTotal <= 0L) return 0f
            val spent = expenses.totalMinor()
            return max(
                0f,
                (spent.toDouble() * PERCENTAGE_FACTOR / incomeTotal.toDouble()).toFloat()
            )
        }

    val remainingAmountMinor: Long
        get() = max(0L, incomes.totalMinor() - expenses.totalMinor())

    val spentAmountMinor: Long
        get() = max(0L, expenses.totalMinor())

    private fun List<Transaction>.totalMinor(): Long = sumOf { it.amount.valueMinor }
}

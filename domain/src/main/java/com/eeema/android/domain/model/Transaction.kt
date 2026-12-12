package com.eeema.android.domain.model

data class Transaction(
    val id: String,
    val description: String,
    val date: TransactionDate,
    val amount: MoneyAmount,
    val type: TransactionType = TransactionType.EXPENSE,
)

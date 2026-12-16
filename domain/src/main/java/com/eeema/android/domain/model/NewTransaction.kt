package com.eeema.android.domain.model

/**
 * Input for creating a transaction. Identity and audit timestamps are assigned by the
 * persistence layer (id generated client-side, timestamps via server value).
 */
data class NewTransaction(
    val description: String,
    val date: TransactionDate,
    val amount: MoneyAmount,
    val type: TransactionType,
)

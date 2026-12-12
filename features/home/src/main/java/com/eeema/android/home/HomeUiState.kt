package com.eeema.android.home

data class HomeUiState(
    val isLoading: Boolean,
    val currentTab: Tab,
    val summary: SummaryUiState = SummaryUiState(percentage = 0f, spent = "", remaining = ""),
    val transactions: TransactionsUiState = TransactionsUiState(listOf()),
)

data class SummaryUiState(
    val percentage: Float,
    val spent: String,
    val remaining: String,
)

data class TransactionsUiState(
    val transactions: List<TransactionUiModel>,
)

data class TransactionUiModel(
    val id: String,
    val description: String,
    val quantity: String,
    val date: String,
    val isIncome: Boolean,
)

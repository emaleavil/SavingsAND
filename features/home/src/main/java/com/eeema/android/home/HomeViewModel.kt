package com.eeema.android.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.eeema.android.domain.model.MoneyAmount
import com.eeema.android.domain.model.TransactionDate
import com.eeema.android.domain.model.TransactionType
import com.eeema.android.domain.model.Transactions
import com.eeema.android.domain.usecases.GetTransactionsUseCase
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Currency
import java.util.Locale
import kotlin.math.roundToLong
import kotlin.time.Duration.Companion.seconds

class HomeViewModel(
    private val getTransactionsUseCase: GetTransactionsUseCase,
) : ViewModel() {

    private var _state: MutableStateFlow<HomeUiState> = MutableStateFlow(
        HomeUiState(currentTab = Tab.SUMMARY, isLoading = false),
    )
    val state: StateFlow<HomeUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }
            delay(2.seconds)
            val transactions: Result<Transactions> = getTransactionsUseCase()
            when {
                transactions.isSuccess -> {
                    _state.update {
                        it.copy(
                            isLoading = false,
                            summary = mapToSummary(transactions),
                            transactions = mapToTransactions(transactions),
                        )
                    }
                }

                transactions.isFailure -> {
                    _state.update {
                        it.copy(
                            isLoading = false,
                            summary = SummaryUiState(percentage = 0f, spent = "", remaining = ""),
                            transactions = TransactionsUiState(emptyList()),
                        )
                    }
                }
            }
        }
    }

    fun onEvent(event: HomeUiEvent) {
        when (event) {
            is HomeUiEvent.OnTabChanged -> _state.update { it.copy(currentTab = event.tab) }
        }
    }

    private fun mapToSummary(transactions: Result<Transactions>): SummaryUiState {
        val result = transactions.getOrNull() ?: return SummaryUiState(
            percentage = 0f,
            spent = "",
            remaining = ""
        )
        val currency = result.currency ?: DEFAULT_CURRENCY
        return SummaryUiState(
            percentage = result.spentPercentage,
            spent = formatAmount(result.spentAmountMinor, currency),
            remaining = formatAmount(result.remainingAmountMinor, currency),
        )
    }

    private fun mapToTransactions(transactions: Result<Transactions>): TransactionsUiState = TransactionsUiState(
        transactions.getOrNull()?.entries?.map { transaction ->
            TransactionUiModel(
                id = transaction.id,
                description = transaction.description,
                quantity = formatAmount(transaction.amount),
                date = formatDate(transaction.date),
                isIncome = transaction.type == TransactionType.INCOME,
            )
        } ?: emptyList(),
    )

    private fun formatAmount(amount: MoneyAmount): String =
        formatAmount(amount.valueMinor, amount.currency)

    private fun formatAmount(valueMinor: Long, currencyCode: String): String {
        val locale = Locale.getDefault()
        val currency = runCatching { Currency.getInstance(currencyCode) }.getOrNull()
        val format = NumberFormat.getCurrencyInstance(locale)
        if (currency != null) {
            format.currency = currency
            format.minimumFractionDigits = currency.defaultFractionDigits.coerceAtLeast(0)
            format.maximumFractionDigits = currency.defaultFractionDigits.coerceAtLeast(0)
        }
        val fractionDigits = currency?.defaultFractionDigits?.coerceAtLeast(0) ?: 2
        val divisor = Math.pow(10.0, fractionDigits.toDouble())
        val major = valueMinor.toDouble() / divisor
        // Round to avoid binary floating artifacts when dividing.
        val scaled = (major * divisor).roundToLong() / divisor
        return format.format(scaled)
    }

    private fun formatDate(date: TransactionDate): String =
        String.format(Locale.getDefault(), "%d/%d/%04d", date.day, date.month, date.year)

    private companion object {
        const val DEFAULT_CURRENCY = "EUR"
    }
}

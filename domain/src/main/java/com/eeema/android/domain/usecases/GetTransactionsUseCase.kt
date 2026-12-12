package com.eeema.android.domain.usecases

import com.eeema.android.domain.model.MoneyAmount
import com.eeema.android.domain.model.Transaction
import com.eeema.android.domain.model.TransactionDate
import com.eeema.android.domain.model.TransactionType
import com.eeema.android.domain.model.Transactions

class GetTransactionsUseCase {

    @Suppress("LongMethod")
    suspend operator fun invoke(): Result<Transactions> = Result.success(
        Transactions(
            entries = listOf(
                Transaction(
                    id = "txn-001",
                    description = "Salario",
                    date = TransactionDate(day = 1, month = 10, year = 2026),
                    amount = MoneyAmount(valueMinor = 250000, currency = "EUR"),
                    type = TransactionType.INCOME,
                ),
                Transaction(
                    id = "txn-002",
                    description = "Compra en Mercadona",
                    date = TransactionDate(day = 3, month = 10, year = 2026),
                    amount = MoneyAmount(valueMinor = 4875, currency = "EUR"),
                ),
                Transaction(
                    id = "txn-003",
                    description = "Gasolina",
                    date = TransactionDate(day = 5, month = 10, year = 2026),
                    amount = MoneyAmount(valueMinor = 5200, currency = "EUR"),
                ),
                Transaction(
                    id = "txn-004",
                    description = "Suscripción de música",
                    date = TransactionDate(day = 8, month = 10, year = 2026),
                    amount = MoneyAmount(valueMinor = 1299, currency = "EUR"),
                ),
                Transaction(
                    id = "txn-005",
                    description = "Alquiler",
                    date = TransactionDate(day = 10, month = 10, year = 2026),
                    amount = MoneyAmount(valueMinor = 85000, currency = "EUR"),
                ),
                Transaction(
                    id = "txn-006",
                    description = "Cena",
                    date = TransactionDate(day = 12, month = 10, year = 2026),
                    amount = MoneyAmount(valueMinor = 3540, currency = "EUR"),
                ),
                Transaction(
                    id = "txn-007",
                    description = "Suscripción Netflix",
                    date = TransactionDate(day = 18, month = 10, year = 2026),
                    amount = MoneyAmount(valueMinor = 1599, currency = "EUR"),
                ),
                Transaction(
                    id = "txn-008",
                    description = "Arreglo coche",
                    date = TransactionDate(day = 20, month = 10, year = 2026),
                    amount = MoneyAmount(valueMinor = 25459, currency = "EUR"),
                ),
                Transaction(
                    id = "txn-009",
                    description = "Compra de Ropa",
                    date = TransactionDate(day = 22, month = 10, year = 2026),
                    amount = MoneyAmount(valueMinor = 15140, currency = "EUR"),
                ),
            ),
        ),
    )
}

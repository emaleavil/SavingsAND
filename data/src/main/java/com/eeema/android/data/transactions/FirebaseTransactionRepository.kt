package com.eeema.android.data.transactions

import com.eeema.android.data.transactions.datasource.FirebaseTransactionDataSource
import com.eeema.android.domain.model.NewTransaction
import com.eeema.android.domain.model.SaveTransactionError
import com.eeema.android.domain.model.SaveTransactionException
import com.eeema.android.domain.model.TransactionDate
import com.eeema.android.domain.model.TransactionType
import com.eeema.android.domain.repository.TransactionRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.ServerValue
import java.util.Locale
import java.util.UUID

internal class FirebaseTransactionRepository(
    private val dataSource: FirebaseTransactionDataSource,
    private val auth: FirebaseAuth,
    private val idGenerator: () -> String = { UUID.randomUUID().toString() },
) : TransactionRepository {

    override suspend fun save(transaction: NewTransaction): Result<Unit> {
        val uid = auth.currentUser?.uid
            ?: return Result.failure(SaveTransactionException(SaveTransactionError.Unauthenticated))

        return try {
            val transactionId = idGenerator()
            dataSource.saveTransaction(
                uid = uid,
                monthKey = transaction.date.toMonthKey(),
                transactionId = transactionId,
                payload = transaction.toPayload(transactionId),
            )
            Result.success(Unit)
        } catch (throwable: Throwable) {
            if (throwable is kotlinx.coroutines.CancellationException) throw throwable
            Result.failure(SaveTransactionException(throwable.toSaveTransactionError()))
        }
    }
}

private fun NewTransaction.toPayload(transactionId: String): Map<String, Any?> = mapOf(
    "id" to transactionId,
    "description" to description,
    "date" to mapOf(
        "day" to date.day,
        "month" to date.month,
        "year" to date.year,
    ),
    "amount" to mapOf(
        "valueMinor" to amount.valueMinor,
        "currency" to amount.currency,
    ),
    "type" to type.toWireValue(),
    "createdAt" to ServerValue.TIMESTAMP,
    "updatedAt" to ServerValue.TIMESTAMP,
)

private fun TransactionType.toWireValue(): String = when (this) {
    TransactionType.INCOME -> "income"
    TransactionType.EXPENSE -> "expense"
}

private fun TransactionDate.toMonthKey(): String =
    String.format(Locale.US, "%04d-%02d", year, month)

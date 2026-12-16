package com.eeema.android.domain.model

class SaveTransactionException(val error: SaveTransactionError) : Exception(error.toString())

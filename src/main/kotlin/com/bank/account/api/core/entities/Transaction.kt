package com.bank.account.api.core.entities

import kotlin.time.Clock
import kotlin.time.Instant

data class Transaction(
    val type: TransactionType,
    val operation: OperationType,
    val amount: Double,
    val targetAccountId: String,
    val accountId: String,
    val createdAt: Instant = Clock.System.now(),
)
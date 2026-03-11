package com.bank.account.api.core.service

import com.bank.account.api.core.entities.OperationType
import com.bank.account.api.core.entities.Transaction
import com.bank.account.api.core.entities.TransactionType
import org.springframework.stereotype.Service

@Service
class LedgerService {
    private val ledger = mutableListOf<Transaction>()

    fun register(type: TransactionType, operationType: OperationType, amount: Double, targetId: String, accountId: String) : Transaction {

        val transaction = Transaction(type, operationType, amount, targetId, accountId)

        ledger.add(transaction)

        return transaction
    }

    fun getTransactions(accountId: String): List<Transaction> {
        return ledger.filter { it.accountId == accountId }
    }
}
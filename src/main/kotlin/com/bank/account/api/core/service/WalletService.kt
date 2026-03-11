package com.bank.account.api.core.service

import com.bank.account.api.core.entities.Account
import com.bank.account.api.core.entities.OperationType
import com.bank.account.api.core.entities.TransactionType
import org.springframework.stereotype.Service

@Service
class WalletService(
    private val ledgerService: LedgerService,
) {

    private val accounts = mutableMapOf<String, Account>()

    fun createAccount(id: String) {
        accounts[id] = Account(id, 0.0)
    }

    fun deposit(accountId: String, amount: Double) {

        verifyTransactionAmount(amount)

        val account = accounts[accountId]
            ?: throw IllegalArgumentException("Account not found")

        if (amount <= 0) {
            throw IllegalArgumentException("Invalid amount")
        }

        account.balance += amount

        ledgerService.register(TransactionType.DEPOSIT, OperationType.CASH_IN, amount, "DEPOSIT", accountId)
    }

    fun getBalance(accountId: String): Double {
        val account = accounts[accountId]
            ?: throw IllegalArgumentException("Account not found")

        return account.balance
    }

    fun transfer(fromId: String, toId: String, amount: Double) {

        verifyTransactionAmount(amount)

        val fromAccount = accounts[fromId]
            ?: throw IllegalArgumentException("Source account not found")

        val toAccount = accounts[toId]
            ?: throw IllegalArgumentException("Destination account not found")

        if (fromAccount.balance < amount) {
            throw IllegalArgumentException("Insufficient balance")
        }

        fromAccount.balance -= amount
        toAccount.balance += amount

        ledgerService.register(TransactionType.TRANSFER, OperationType.CASH_IN,amount, fromId, toId)
        ledgerService.register(TransactionType.TRANSFER, OperationType.CASH_OUT,amount, toId, fromId)
    }

    fun getTransactions(accountId: String) = ledgerService.getTransactions(accountId)

    private fun verifyTransactionAmount(amount : Double) {
        require(amount > 0) { "Invalid amount" }
    }
}
package com.bank.account.api.core.service

import com.bank.account.api.core.entities.OperationType
import com.bank.account.api.core.entities.TransactionType
import org.junit.jupiter.api.Assertions
import org.junit.jupiter.api.Test
import java.util.UUID

class WalletServiceTest {

    val service: WalletService = WalletService(LedgerService())

    @Test
    fun should_transfer_balance_between_accounts() {

        val fromId = UUID.randomUUID().toString()
        val toId = UUID.randomUUID().toString()

        service.createAccount(fromId)
        service.createAccount(toId)

        service.deposit(fromId, 1000.00)

        service.transfer(fromId, toId, 100.00)
        service.transfer(fromId, toId, 200.00)

        Assertions.assertEquals(700.00, service.getBalance(fromId))
        Assertions.assertEquals(300.00, service.getBalance(toId))
    }

    @Test
    fun should_not_transfer_because_not_sufficient_balance() {

        val fromId = UUID.randomUUID().toString()
        val toId = UUID.randomUUID().toString()

        service.createAccount(fromId)
        service.createAccount(toId)

        service.deposit(fromId, 100.00)

        Assertions.assertThrows(IllegalArgumentException::class.java) {
            service.transfer(fromId, toId, 100.10)
        }
    }

    @Test
    fun should_register_deposit_transaction() {
        val fromId = UUID.randomUUID().toString()
        val toId = UUID.randomUUID().toString()

        service.createAccount(fromId)
        service.createAccount(toId)

        service.deposit(fromId, 1000.00)

        service.transfer(fromId, toId, 100.00)
        service.transfer(fromId, toId, 200.00)

        val transactionsFromId = service.getTransactions(fromId)

        Assertions.assertEquals(3, transactionsFromId.size)
        Assertions.assertEquals(transactionsFromId[0].type, TransactionType.DEPOSIT)
        Assertions.assertEquals(transactionsFromId[0].operation, OperationType.CASH_IN)
        Assertions.assertEquals(transactionsFromId[1].type, TransactionType.TRANSFER)
        Assertions.assertEquals(transactionsFromId[1].operation, OperationType.CASH_OUT)
        Assertions.assertEquals(transactionsFromId[2].type, TransactionType.TRANSFER)
        Assertions.assertEquals(transactionsFromId[2].operation, OperationType.CASH_OUT)


        val transactionsToId = service.getTransactions(toId)

        Assertions.assertEquals(2, transactionsToId.size)
        Assertions.assertEquals(transactionsToId[0].type, TransactionType.TRANSFER)
        Assertions.assertEquals(transactionsToId[0].operation, OperationType.CASH_IN)
        Assertions.assertEquals(transactionsToId[1].type, TransactionType.TRANSFER)
        Assertions.assertEquals(transactionsToId[1].operation, OperationType.CASH_IN)
    }

    @Test
    fun should_return_empty_transaction_list(){
        val transactions = service.getTransactions("EMPTY")

       Assertions.assertTrue {  transactions.isEmpty() }
    }
}

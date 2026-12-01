package com.alfonsonavio.nexbank.core.network.mapper

import com.alfonsonavio.nexbank.core.model.AccountId
import com.alfonsonavio.nexbank.core.model.Iban
import com.alfonsonavio.nexbank.core.model.Money
import com.alfonsonavio.nexbank.core.model.TransactionCategory
import com.alfonsonavio.nexbank.core.model.TransactionDirection
import com.alfonsonavio.nexbank.core.model.TransactionId
import com.alfonsonavio.nexbank.core.model.TransactionStatus
import com.alfonsonavio.nexbank.core.model.TransferId
import com.alfonsonavio.nexbank.core.network.model.TransactionDto
import com.alfonsonavio.nexbank.core.network.networkJson
import java.time.Instant
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Test

class TransactionMapperTest {
    @Test
    fun `transaction from the API contract is mapped to the domain`() {
        val transaction = parse(transactionJson()).toDomain()

        assertEquals(TransactionId("tx-1"), transaction.id)
        assertEquals(AccountId("acc-1"), transaction.accountId)
        assertEquals(TransactionDirection.DEBIT, transaction.direction)
        assertEquals(TransactionCategory.TRANSFER_OUT, transaction.category)
        assertEquals(TransactionStatus.BOOKED, transaction.status)
        assertEquals(Money.of("250.00", "EUR"), transaction.amount)
        assertEquals(Money.of("930.00", "EUR"), transaction.balanceAfter)
        assertEquals("Alquiler noviembre", transaction.description)
        assertEquals("María López", transaction.counterpartyName)
        assertEquals(Iban.of("ES7921000813610123456789"), transaction.counterpartyIban)
        assertEquals(TransferId("tr-1"), transaction.transferId)
        assertEquals(Instant.parse("2026-11-13T09:00:05Z"), transaction.bookedAt)
        assertEquals(LocalDate.parse("2026-11-13"), transaction.valueDate)
    }

    @Test
    fun `every direction in the contract is mapped`() {
        assertEquals(TransactionDirection.DEBIT, parse(transactionJson(direction = "DEBIT")).toDomain().direction)
        assertEquals(TransactionDirection.CREDIT, parse(transactionJson(direction = "CREDIT")).toDomain().direction)
    }

    @Test
    fun `every category in the contract is mapped`() {
        val expected =
            mapOf(
                "TRANSFER_IN" to TransactionCategory.TRANSFER_IN,
                "TRANSFER_OUT" to TransactionCategory.TRANSFER_OUT,
                "CARD_PAYMENT" to TransactionCategory.CARD_PAYMENT,
                "DIRECT_DEBIT" to TransactionCategory.DIRECT_DEBIT,
                "DEPOSIT" to TransactionCategory.DEPOSIT,
                "WITHDRAWAL" to TransactionCategory.WITHDRAWAL,
                "FEE" to TransactionCategory.FEE,
                "INTEREST" to TransactionCategory.INTEREST,
            )

        expected.forEach { (wire, category) ->
            assertEquals(wire, category, parse(transactionJson(category = wire)).toDomain().category)
        }
    }

    @Test
    fun `every status in the contract is mapped`() {
        assertEquals(TransactionStatus.BOOKED, parse(transactionJson(status = "BOOKED")).toDomain().status)
        assertEquals(TransactionStatus.PENDING, parse(transactionJson(status = "PENDING")).toDomain().status)
    }

    @Test
    fun `unknown category is mapped to other`() {
        assertEquals(TransactionCategory.OTHER, parse(transactionJson(category = "CASHBACK")).toDomain().category)
    }

    @Test
    fun `unknown status is shown as pending`() {
        assertEquals(TransactionStatus.PENDING, parse(transactionJson(status = "REVERSED")).toDomain().status)
    }

    @Test
    fun `unknown direction fails the mapping`() {
        assertThrows(IllegalArgumentException::class.java) {
            parse(transactionJson(direction = "NEUTRAL")).toDomain()
        }
    }

    @Test
    fun `invalid counterparty IBAN is dropped`() {
        assertNull(parse(transactionJson(counterpartyIban = "NOT-AN-IBAN")).toDomain().counterpartyIban)
    }

    @Test
    fun `pending transaction without optional fields is mapped`() {
        val json =
            """
            {
              "id": "tx-2",
              "accountId": "acc-1",
              "direction": "DEBIT",
              "category": "CARD_PAYMENT",
              "status": "PENDING",
              "amount": { "amount": "45.90", "currency": "EUR" },
              "description": "Supermercado",
              "bookedAt": "2026-11-13T18:42:00Z",
              "valueDate": "2026-11-13"
            }
            """.trimIndent()

        val transaction = parse(json).toDomain()

        assertNull(transaction.balanceAfter)
        assertNull(transaction.counterpartyName)
        assertNull(transaction.counterpartyIban)
        assertNull(transaction.transferId)
    }

    private fun parse(json: String): TransactionDto = networkJson.decodeFromString(TransactionDto.serializer(), json)

    private fun transactionJson(
        direction: String = "DEBIT",
        category: String = "TRANSFER_OUT",
        status: String = "BOOKED",
        counterpartyIban: String = "ES7921000813610123456789",
    ): String =
        """
        {
          "id": "tx-1",
          "accountId": "acc-1",
          "direction": "$direction",
          "category": "$category",
          "status": "$status",
          "amount": { "amount": "250.00", "currency": "EUR" },
          "balanceAfter": { "amount": "930.00", "currency": "EUR" },
          "description": "Alquiler noviembre",
          "counterpartyName": "María López",
          "counterpartyIban": "$counterpartyIban",
          "transferId": "tr-1",
          "bookedAt": "2026-11-13T09:00:05Z",
          "valueDate": "2026-11-13"
        }
        """.trimIndent()
}

package com.alfonsonavio.nexbank.core.domain.usecase

import com.alfonsonavio.nexbank.core.model.Account
import com.alfonsonavio.nexbank.core.model.AccountId
import com.alfonsonavio.nexbank.core.model.AccountStatus
import com.alfonsonavio.nexbank.core.model.AccountType
import com.alfonsonavio.nexbank.core.model.Iban
import com.alfonsonavio.nexbank.core.model.Money
import com.alfonsonavio.nexbank.core.model.NewTransfer
import java.time.Instant
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class ValidateTransferUseCaseTest {
    private val validate = ValidateTransferUseCase()

    @Test
    fun `valid transfer has no errors`() {
        assertTrue(validate(account(), transfer()).isEmpty())
    }

    @Test
    fun `transfer of exactly the available balance is valid`() {
        val source = account(available = "250")

        assertTrue(validate(source, transfer(amount = Money.of("250", "EUR"))).isEmpty())
    }

    @Test
    fun `amount above the available balance is insufficient funds`() {
        val source = account(available = "100")

        val errors = validate(source, transfer(amount = Money.of("100.01", "EUR")))

        assertEquals(setOf(TransferValidationError.INSUFFICIENT_FUNDS), errors)
    }

    @Test
    fun `blocked source account is not operational`() {
        val errors = validate(account(status = AccountStatus.BLOCKED), transfer())

        assertEquals(setOf(TransferValidationError.SOURCE_ACCOUNT_NOT_OPERATIONAL), errors)
    }

    @Test
    fun `destination equal to the source is rejected even with different formatting`() {
        val errors = validate(account(), transfer(destination = "es91 2100 0418 4502 0005 1332"))

        assertEquals(setOf(TransferValidationError.SAME_ACCOUNT), errors)
    }

    @Test
    fun `different currency is reported without checking the balance`() {
        val errors = validate(account(available = "10"), transfer(amount = Money.of("5000", "USD")))

        assertEquals(setOf(TransferValidationError.CURRENCY_MISMATCH), errors)
    }

    @Test
    fun `all problems are reported at once`() {
        val source = account(status = AccountStatus.CLOSED, available = "10")

        val errors = validate(source, transfer(amount = Money.of("50", "EUR"), destination = SOURCE_IBAN))

        assertEquals(
            setOf(
                TransferValidationError.SOURCE_ACCOUNT_NOT_OPERATIONAL,
                TransferValidationError.SAME_ACCOUNT,
                TransferValidationError.INSUFFICIENT_FUNDS,
            ),
            errors,
        )
    }

    @Test
    fun `transfer for another account is a programming error`() {
        val otherAccountTransfer = transfer().copy(sourceAccountId = AccountId("other"))

        assertThrows(IllegalArgumentException::class.java) {
            validate(account(), otherAccountTransfer)
        }
    }

    private fun account(available: String = "1000", status: AccountStatus = AccountStatus.ACTIVE) = Account(
        id = AccountId(SOURCE_ID),
        iban = Iban.of(SOURCE_IBAN),
        alias = null,
        type = AccountType.CHECKING,
        status = status,
        balance = Money.of(available, "EUR"),
        availableBalance = Money.of(available, "EUR"),
        createdAt = Instant.parse("2026-01-15T10:00:00Z"),
    )

    private fun transfer(amount: Money = Money.of("250", "EUR"), destination: String = "ES7921000813610123456789") =
        NewTransfer(
            sourceAccountId = AccountId(SOURCE_ID),
            destinationIban = Iban.of(destination),
            beneficiaryName = "María López",
            amount = amount,
            concept = null,
        )

    private companion object {
        const val SOURCE_ID = "acc-1"
        const val SOURCE_IBAN = "ES9121000418450200051332"
    }
}

package com.alfonsonavio.nexbank.core.domain.usecase

import com.alfonsonavio.nexbank.core.domain.FakeAccountRepository
import com.alfonsonavio.nexbank.core.model.Account
import com.alfonsonavio.nexbank.core.model.AccountId
import com.alfonsonavio.nexbank.core.model.AccountStatus
import com.alfonsonavio.nexbank.core.model.AccountType
import com.alfonsonavio.nexbank.core.model.Iban
import com.alfonsonavio.nexbank.core.model.Money
import java.time.Instant
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class ObserveTransferSourceAccountsUseCaseTest {
    private val repository = FakeAccountRepository()
    private val useCase = ObserveTransferSourceAccountsUseCase(repository)

    @Test
    fun `only active accounts with money available are offered`() = runTest {
        repository.setAccounts(
            listOf(
                account("active", available = "100"),
                account("blocked", available = "500", status = AccountStatus.BLOCKED),
                account("closed", available = "50", status = AccountStatus.CLOSED),
                account("empty", available = "0"),
                account("overdrawn", available = "-20"),
            ),
        )

        val result = useCase().first()

        assertEquals(listOf("active"), result.map { it.id.value })
    }

    @Test
    fun `accounts are ordered by available balance, highest first`() = runTest {
        repository.setAccounts(
            listOf(
                account("low", available = "10"),
                account("high", available = "900"),
                account("mid", available = "250"),
            ),
        )

        val result = useCase().first()

        assertEquals(listOf("high", "mid", "low"), result.map { it.id.value })
    }

    @Test
    fun `accounts in different currencies are grouped without failing`() = runTest {
        repository.setAccounts(
            listOf(
                account("usd", available = "1000", currency = "USD"),
                account("eur-low", available = "20"),
                account("eur-high", available = "300"),
            ),
        )

        val result = useCase().first()

        assertEquals(listOf("eur-high", "eur-low", "usd"), result.map { it.id.value })
    }

    @Test
    fun `changes in the repository are reflected`() = runTest {
        repository.setAccounts(listOf(account("first", available = "100")))
        assertEquals(listOf("first"), useCase().first().map { it.id.value })

        repository.setAccounts(listOf(account("second", available = "100")))
        assertEquals(listOf("second"), useCase().first().map { it.id.value })
    }

    private fun account(
        id: String,
        available: String,
        currency: String = "EUR",
        status: AccountStatus = AccountStatus.ACTIVE,
    ) = Account(
        id = AccountId(id),
        iban = Iban.of("ES9121000418450200051332"),
        alias = null,
        type = AccountType.CHECKING,
        status = status,
        balance = Money.of(available, currency),
        availableBalance = Money.of(available, currency),
        createdAt = Instant.parse("2026-01-15T10:00:00Z"),
    )
}

package com.alfonsonavio.nexbank.core.network.mapper

import com.alfonsonavio.nexbank.core.model.AccountId
import com.alfonsonavio.nexbank.core.model.AccountStatus
import com.alfonsonavio.nexbank.core.model.AccountType
import com.alfonsonavio.nexbank.core.model.Iban
import com.alfonsonavio.nexbank.core.model.Money
import com.alfonsonavio.nexbank.core.network.model.AccountDto
import com.alfonsonavio.nexbank.core.network.networkJson
import java.time.Instant
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Test

class AccountMapperTest {
    @Test
    fun `account from the API contract is mapped to the domain`() {
        val account = parse(accountJson()).toDomain()

        assertEquals(AccountId("3f6c1d2e-9b8a-4c7d-8e1f-0a2b3c4d5e6f"), account.id)
        assertEquals(Iban.of("ES9121000418450200051332"), account.iban)
        assertEquals("Nómina", account.alias)
        assertEquals(AccountType.CHECKING, account.type)
        assertEquals(AccountStatus.ACTIVE, account.status)
        assertEquals(Money.of("1250.40", "EUR"), account.balance)
        assertEquals(Money.of("1180.00", "EUR"), account.availableBalance)
        assertEquals(Instant.parse("2026-01-15T10:00:00Z"), account.createdAt)
    }

    @Test
    fun `every account type in the contract is mapped`() {
        assertEquals(AccountType.CHECKING, parse(accountJson(type = "CHECKING")).toDomain().type)
        assertEquals(AccountType.SAVINGS, parse(accountJson(type = "SAVINGS")).toDomain().type)
    }

    @Test
    fun `every account status in the contract is mapped`() {
        assertEquals(AccountStatus.ACTIVE, parse(accountJson(status = "ACTIVE")).toDomain().status)
        assertEquals(AccountStatus.BLOCKED, parse(accountJson(status = "BLOCKED")).toDomain().status)
        assertEquals(AccountStatus.CLOSED, parse(accountJson(status = "CLOSED")).toDomain().status)
    }

    @Test
    fun `unknown account type is mapped to other`() {
        assertEquals(AccountType.OTHER, parse(accountJson(type = "INVESTMENT")).toDomain().type)
    }

    @Test
    fun `unknown account status is treated as blocked`() {
        val account = parse(accountJson(status = "FROZEN")).toDomain()

        assertEquals(AccountStatus.BLOCKED, account.status)
    }

    @Test
    fun `missing alias is mapped to null`() {
        assertNull(parse(accountJson(alias = null)).toDomain().alias)
    }

    @Test
    fun `blank alias is mapped to null`() {
        assertNull(parse(accountJson(alias = "  ")).toDomain().alias)
    }

    @Test
    fun `fields the app does not know are ignored`() {
        val json = accountJson(extraField = "\"interestRate\": \"0.50\",")

        assertEquals(AccountType.CHECKING, parse(json).toDomain().type)
    }

    @Test
    fun `invalid IBAN from the backend fails`() {
        assertThrows(IllegalArgumentException::class.java) {
            parse(accountJson(iban = "ES0000000000000000000000")).toDomain()
        }
    }

    private fun parse(json: String): AccountDto = networkJson.decodeFromString(AccountDto.serializer(), json)

    private fun accountJson(
        type: String = "CHECKING",
        status: String = "ACTIVE",
        alias: String? = "Nómina",
        iban: String = "ES9121000418450200051332",
        extraField: String = "",
    ): String {
        val aliasField = if (alias == null) "" else "\"alias\": \"$alias\","
        return """
            {
              "id": "3f6c1d2e-9b8a-4c7d-8e1f-0a2b3c4d5e6f",
              "iban": "$iban",
              $aliasField
              $extraField
              "type": "$type",
              "status": "$status",
              "balance": { "amount": "1250.40", "currency": "EUR" },
              "availableBalance": { "amount": "1180.00", "currency": "EUR" },
              "createdAt": "2026-01-15T10:00:00Z"
            }
        """.trimIndent()
    }
}

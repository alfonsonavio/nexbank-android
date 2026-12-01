package com.alfonsonavio.nexbank.core.network

import com.alfonsonavio.nexbank.core.model.AccountStatus
import com.alfonsonavio.nexbank.core.model.Money
import com.alfonsonavio.nexbank.core.model.NexBankError
import com.alfonsonavio.nexbank.core.network.api.AccountApi
import kotlinx.coroutines.test.runTest
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import okhttp3.OkHttpClient
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class RetrofitAccountNetworkDataSourceTest {
    private val server = MockWebServer()
    private lateinit var dataSource: AccountNetworkDataSource

    @Before
    fun setUp() {
        server.start()
        val retrofit = createNexBankRetrofit(server.url("/api/v1/"), OkHttpClient())
        dataSource = RetrofitAccountNetworkDataSource(retrofit.create(AccountApi::class.java))
    }

    @After
    fun tearDown() {
        server.close()
    }

    @Test
    fun `accounts are fetched with GET from the versioned path`() = runTest {
        server.enqueue(jsonResponse("[]"))

        dataSource.getAccounts()

        val request = server.takeRequest()
        assertEquals("GET", request.method)
        assertEquals("/api/v1/accounts", request.url.encodedPath)
    }

    @Test
    fun `accounts in the response are mapped to the domain`() = runTest {
        server.enqueue(jsonResponse(ACCOUNTS_JSON))

        val accounts = dataSource.getAccounts()

        assertEquals(2, accounts.size)
        assertEquals(Money.of("1250.40", "EUR"), accounts.first().balance)
        assertEquals(AccountStatus.BLOCKED, accounts.last().status)
    }

    @Test
    fun `empty list is returned when the user has no accounts`() = runTest {
        server.enqueue(jsonResponse("[]"))

        assertTrue(dataSource.getAccounts().isEmpty())
    }

    @Test
    fun `server error is reported as an unexpected error`() {
        server.enqueue(MockResponse.Builder().code(500).build())

        assertThrows(NexBankError.Unexpected::class.java) {
            kotlinx.coroutines.test.runTest { dataSource.getAccounts() }
        }
    }

    private fun jsonResponse(body: String): MockResponse = MockResponse
        .Builder()
        .code(200)
        .addHeader("Content-Type", "application/json")
        .body(body)
        .build()

    private companion object {
        val ACCOUNTS_JSON =
            """
            [
              {
                "id": "acc-1",
                "iban": "ES9121000418450200051332",
                "alias": "Nómina",
                "type": "CHECKING",
                "status": "ACTIVE",
                "balance": { "amount": "1250.40", "currency": "EUR" },
                "availableBalance": { "amount": "1180.00", "currency": "EUR" },
                "createdAt": "2026-01-15T10:00:00Z"
              },
              {
                "id": "acc-2",
                "iban": "ES7921000813610123456789",
                "type": "SAVINGS",
                "status": "BLOCKED",
                "balance": { "amount": "5000.00", "currency": "EUR" },
                "availableBalance": { "amount": "0.00", "currency": "EUR" },
                "createdAt": "2026-03-01T09:30:00Z"
              }
            ]
            """.trimIndent()
    }
}

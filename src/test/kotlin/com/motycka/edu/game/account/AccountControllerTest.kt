package com.motycka.edu.game.account

import com.fasterxml.jackson.databind.ObjectMapper
import com.motycka.edu.game.account.AccountFixtures.DEVELOPER
import com.motycka.edu.game.account.domain.Account
import com.motycka.edu.game.account.dto.AccountRegistrationRequest
import com.motycka.edu.game.account.dto.AccountResponse
import com.motycka.edu.game.config.TestSecurityConfiguration
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.mockk.clearAllMocks
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest
import org.springframework.boot.test.context.TestConfiguration
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Import
import org.springframework.http.MediaType
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic
import org.springframework.test.context.ActiveProfiles
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status

@WebMvcTest(controllers = [AccountController::class])
@Import(AccountControllerTest.AccountControllerTestConfig::class, TestSecurityConfiguration::class)
@ActiveProfiles("test-security")
class AccountControllerTest : FunSpec() {

    @Autowired
    private lateinit var mockMvc: MockMvc

    @Autowired
    private lateinit var objectMapper: ObjectMapper

    @Autowired
    private lateinit var accountService: AccountService

    @TestConfiguration
    class AccountControllerTestConfig {
        @Bean
        fun accountService(): AccountService = mockk(relaxed = false)
    }

    init {
        beforeEach {
            clearAllMocks()
        }

        context("GET /api/accounts") {

            test("Should return account when authenticated") {
                every { accountService.getAccount() } returns DEVELOPER

                val response = mockMvc.perform(
                    get("/api/accounts")
                        .with(httpBasic("developer", "password"))
                )

                response.andExpect(status().isOk)

                val responseBody = objectMapper.readValue(
                    response.andReturn().response.contentAsString,
                    AccountResponse::class.java
                )

                responseBody.shouldBe(
                    AccountResponse(
                        id = DEVELOPER.id!!,
                        name = DEVELOPER.name,
                        username = DEVELOPER.username,
                        password = "***" // Passwords are masked in responses
                    )
                )

                verify(exactly = 1) {
                    accountService.getAccount()
                }
            }

            test("Should return 401 when not authenticated") {
                val response = mockMvc.perform(
                    get("/api/accounts")
                )

                response.andExpect(status().isUnauthorized)

                verify(exactly = 0) {
                    accountService.getAccount()
                }
            }

            test("Should return 401 with invalid credentials") {
                val response = mockMvc.perform(
                    get("/api/accounts")
                        .with(httpBasic("developer", "wrongpassword"))
                )

                response.andExpect(status().isUnauthorized)

                verify(exactly = 0) {
                    accountService.getAccount()
                }
            }

            test("Should include all account fields in response") {
                every { accountService.getAccount() } returns DEVELOPER

                val response = mockMvc.perform(
                    get("/api/accounts")
                        .with(httpBasic("developer", "password"))
                )

                response.andExpect(status().isOk)

                val responseBody = objectMapper.readValue(
                    response.andReturn().response.contentAsString,
                    AccountResponse::class.java
                )

                responseBody.shouldBe(
                    AccountResponse(
                        id = DEVELOPER.id!!,
                        name = DEVELOPER.name,
                        username = DEVELOPER.username,
                        password = "***"
                    )
                )
            }
        }

        context("POST /api/accounts") {

            test("Should create account without authentication") {
                val request = AccountRegistrationRequest(
                    name = "New User",
                    username = "newuser",
                    password = "password123"
                )

                val createdAccount = Account(
                    id = 99L,
                    name = request.name,
                    username = request.username,
                    password = request.password
                )

                every { accountService.createAccount(any()) } returns createdAccount

                val response = mockMvc.perform(
                    post("/api/accounts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request))
                )

                response.andExpect(status().isCreated)

                val responseBody = objectMapper.readValue(
                    response.andReturn().response.contentAsString,
                    AccountResponse::class.java
                )

                responseBody.shouldBe(
                    AccountResponse(
                        id = 99L,
                        name = "New User",
                        username = "newuser",
                        password = "***" // Passwords are masked in responses
                    )
                )

                verify(exactly = 1) {
                    accountService.createAccount(
                        match { account ->
                            account.name == "New User" &&
                                    account.username == "newuser" &&
                                    account.password == "password123"
                        }
                    )
                }
            }

            test("Should include all fields in created account response") {
                val request = AccountRegistrationRequest(
                    name = "Test User",
                    username = "testuser",
                    password = "testpass"
                )

                val createdAccount = Account(
                    id = 100L,
                    name = request.name,
                    username = request.username,
                    password = request.password
                )

                every { accountService.createAccount(any()) } returns createdAccount

                val response = mockMvc.perform(
                    post("/api/accounts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request))
                )

                response.andExpect(status().isCreated)

                val responseBody = objectMapper.readValue(
                    response.andReturn().response.contentAsString,
                    AccountResponse::class.java
                )

                responseBody.shouldBe(
                    AccountResponse(
                        id = 100L,
                        name = "Test User",
                        username = "testuser",
                        password = "***"
                    )
                )
            }

            test("Should accept POST request without authentication") {
                val request = AccountRegistrationRequest(
                    name = "Public User",
                    username = "publicuser",
                    password = "publicpass"
                )

                val createdAccount = Account(
                    id = 101L,
                    name = request.name,
                    username = request.username,
                    password = request.password
                )

                every { accountService.createAccount(any()) } returns createdAccount

                // No authentication provided
                val response = mockMvc.perform(
                    post("/api/accounts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request))
                )

                response.andExpect(status().isCreated)

                verify(exactly = 1) {
                    accountService.createAccount(any())
                }
            }
        }
    }
}

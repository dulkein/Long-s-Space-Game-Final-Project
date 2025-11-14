package com.motycka.edu.game.account

import com.motycka.edu.game.account.domain.Account
import com.motycka.edu.game.account.domain.toAccount
import com.motycka.edu.game.account.domain.toAccountResponse
import com.motycka.edu.game.account.dto.AccountRegistrationRequest
import com.motycka.edu.game.account.dto.AccountResponse
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class AccountDomainMapperTest : FunSpec({

    context("toAccount() - Mapping AccountRegistrationRequest to Account") {

        test("Should map AccountRegistrationRequest to Account") {
            val request = AccountRegistrationRequest(
                name = "John Doe",
                username = "johndoe",
                password = "password123"
            )

            val account = request.toAccount()

            account shouldBe Account(
                id = null,
                name = request.name,
                username = request.username,
                password = request.password
            )
        }

        test("Should set id to null when mapping from request") {
            val request = AccountRegistrationRequest(
                name = "Jane Smith",
                username = "janesmith",
                password = "securepass"
            )

            val account = request.toAccount()

            account.id shouldBe null
        }

        test("Should preserve all fields during mapping") {
            val request = AccountRegistrationRequest(
                name = "Test User",
                username = "testuser",
                password = "testpass123"
            )

            val account = request.toAccount()

            account.name shouldBe "Test User"
            account.username shouldBe "testuser"
            account.password shouldBe "testpass123"
        }
    }

    context("toAccountResponse() - Mapping Account to AccountResponse") {

        test("Should map Account to AccountResponse with masked password") {
            val account = Account(
                id = 1L,
                name = "John Doe",
                username = "johndoe",
                password = "realpassword"
            )

            val response = account.toAccountResponse()

            response shouldBe AccountResponse(
                id = account.id!!,
                name = account.name,
                username = account.username,
                password = "***" // Password is always masked in response
            )
        }

        test("Should include id in response") {
            val account = Account(
                id = 42L,
                name = "Alice",
                username = "alice",
                password = "alicepass"
            )

            val response = account.toAccountResponse()

            response.id shouldBe 42L
        }

        test("Should preserve all account fields in response") {
            val account = Account(
                id = 100L,
                name = "Bob Builder",
                username = "bobbuilder",
                password = "bobpass"
            )

            val response = account.toAccountResponse()

            response.id shouldBe 100L
            response.name shouldBe "Bob Builder"
            response.username shouldBe "bobbuilder"
            response.password shouldBe "***" // Password is masked
        }
    }
})

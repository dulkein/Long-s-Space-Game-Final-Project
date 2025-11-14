package com.motycka.edu.game.account

import com.motycka.edu.game.account.AccountFixtures.DEVELOPER
import com.motycka.edu.game.account.AccountFixtures.TESTER
import com.motycka.edu.game.account.AccountFixtures.UNKNOWN
import com.motycka.edu.game.account.domain.toEntity
import com.motycka.edu.game.config.SecurityContextHolderHelper
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.nulls.shouldBeNull
import io.mockk.clearAllMocks
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import java.util.Optional

class AccountServiceTest : FunSpec() {

    private val accountRepository: AccountRepository = mockk()
    private val accountService = AccountService(
        accountRepository = accountRepository
    )

    init {
        beforeEach {
            clearAllMocks()
            SecurityContextHolderHelper.setSecurityContext(DEVELOPER)
            every { accountRepository.findByUsername(DEVELOPER.username) } returns DEVELOPER.toEntity()
            every { accountRepository.findByUsername(TESTER.username) } returns TESTER.toEntity()
            every { accountRepository.findByUsername(UNKNOWN) } returns null
        }

        context("getByUsername()") {

            test("Should return account when found") {
                accountService.getByUsername(DEVELOPER.username)
                    .shouldBe(DEVELOPER)

                verify(exactly = 1) {
                    accountRepository.findByUsername(DEVELOPER.username)
                }
            }

            test("Should return null when not found") {
                accountService.getByUsername(UNKNOWN)
                    .shouldBeNull()

                verify(exactly = 1) {
                    accountRepository.findByUsername(UNKNOWN)
                }
            }
        }

        context("createAccount()") {

            test("Should return created account") {
                val entity = DEVELOPER.toEntity()
                every { accountRepository.save(any()) } returns entity

                accountService.createAccount(DEVELOPER).shouldBe(DEVELOPER)

                verify(exactly = 1) {
                    accountRepository.save(entity)
                }
            }

            test("Should save account with correct data") {
                val entity = DEVELOPER.toEntity()
                every { accountRepository.save(any()) } returns entity

                val result = accountService.createAccount(DEVELOPER)

                result.name shouldBe DEVELOPER.name
                result.username shouldBe DEVELOPER.username
                result.password shouldBe DEVELOPER.password

                verify(exactly = 1) {
                    accountRepository.save(
                        match { entity ->
                            entity.name == DEVELOPER.name &&
                                    entity.username == DEVELOPER.username &&
                                    entity.password == DEVELOPER.password
                        }
                    )
                }
            }
        }

        context("getCurrentAccountId()") {

            test("Should return account id for authenticated user") {
                val entity = DEVELOPER.toEntity()
                every { accountRepository.findByUsername(DEVELOPER.username) } returns entity

                accountService.getCurrentAccountId().shouldBe(DEVELOPER.id)

                verify(exactly = 1) {
                    accountRepository.findByUsername(DEVELOPER.username)
                }
            }
        }

        context("getAccount()") {

            test("Should return current authenticated user account") {
                val entity = DEVELOPER.toEntity()
                every { accountRepository.findByUsername(DEVELOPER.username) } returns entity
                every { accountRepository.findById(DEVELOPER.id!!) } returns Optional.of(entity)

                accountService.getAccount().shouldBe(DEVELOPER)

                verify(exactly = 1) {
                    accountRepository.findByUsername(DEVELOPER.username)
                    accountRepository.findById(DEVELOPER.id!!)
                }
            }
        }
    }
}

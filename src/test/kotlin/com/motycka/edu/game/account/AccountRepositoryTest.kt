package com.motycka.edu.game.account

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager

@DataJpaTest
class AccountRepositoryTest : FunSpec() {

    @Autowired
    private lateinit var entityManager: TestEntityManager

    @Autowired
    private lateinit var accountRepository: AccountRepository

    init {

        context("save() - Creating new accounts") {

            test("Should save new account and generate ID") {
                val newAccount = AccountEntity(
                    name = "Test User",
                    username = "testuser",
                    password = "password123"
                )

                val savedAccount = accountRepository.save(newAccount)

                savedAccount.id.shouldNotBe(null)
                savedAccount.name.shouldBe("Test User")
                savedAccount.username.shouldBe("testuser")
                savedAccount.password.shouldBe("password123")
            }

            test("Should save account with all fields correctly") {
                val newAccount = AccountEntity(
                    name = "Important User",
                    username = "importantuser",
                    password = "securepass"
                )

                val savedAccount = accountRepository.save(newAccount)
                entityManager.flush()
                entityManager.clear()

                val foundAccount = entityManager.find(AccountEntity::class.java, savedAccount.id)

                foundAccount.shouldNotBe(null)
                foundAccount.id.shouldBe(savedAccount.id)
                foundAccount.name.shouldBe("Important User")
                foundAccount.username.shouldBe("importantuser")
                foundAccount.password.shouldBe("securepass")
            }
        }

        context("findByUsername()") {

            test("Should find existing account by username") {
                val account = AccountEntity(
                    name = "Find Me",
                    username = "findme",
                    password = "password123"
                )
                val persistedAccount = entityManager.persist(account)
                entityManager.flush()

                val foundAccount = accountRepository.findByUsername("findme")

                foundAccount.shouldNotBe(null)
                with(foundAccount!!) {
                    id.shouldBe(persistedAccount.id)
                    name.shouldBe("Find Me")
                    username.shouldBe("findme")
                    password.shouldBe("password123")
                }
            }

            test("Should return null when account doesn't exist") {
                val foundAccount = accountRepository.findByUsername("nonexistent")

                foundAccount.shouldBe(null)
            }
        }

        context("findById()") {

            test("Should find existing account by ID") {
                val account = AccountEntity(
                    name = "ID Test",
                    username = "idtest",
                    password = "password123"
                )
                val persistedAccount = entityManager.persist(account)
                entityManager.flush()

                val foundAccount = accountRepository.findById(persistedAccount.id!!)

                foundAccount.isPresent.shouldBe(true)
                with(foundAccount.get()) {
                    id.shouldBe(persistedAccount.id)
                    name.shouldBe("ID Test")
                    username.shouldBe("idtest")
                }
            }

            test("Should return empty Optional when account doesn't exist") {
                val foundAccount = accountRepository.findById(999L)

                foundAccount.isPresent.shouldBe(false)
            }
        }

        context("findAll()") {

            test("Should return all accounts") {
                entityManager.persist(AccountEntity(name = "User 1", username = "user1", password = "pass1"))
                entityManager.persist(AccountEntity(name = "User 2", username = "user2", password = "pass2"))
                entityManager.persist(AccountEntity(name = "User 3", username = "user3", password = "pass3"))
                entityManager.flush()

                val accounts = accountRepository.findAll()

                accounts.size.shouldBe(3)
                accounts.map { it.name }.shouldBe(listOf("User 1", "User 2", "User 3"))
                accounts.map { it.username }.shouldBe(listOf("user1", "user2", "user3"))
            }

            test("Should return empty list when no accounts exist") {
                val accounts = accountRepository.findAll()

                accounts.size.shouldBe(0)
                accounts.shouldBe(emptyList())
            }
        }

        context("save() - Updating existing accounts") {

            test("Should update existing account fields") {
                val account = AccountEntity(
                    name = "Original Name",
                    username = "originaluser",
                    password = "oldpass"
                )
                val persistedAccount = entityManager.persist(account)
                entityManager.flush()
                entityManager.clear()

                val accountToUpdate = accountRepository.findById(persistedAccount.id!!).get()
                val updatedAccount = accountToUpdate.copy(
                    name = "Updated Name",
                    password = "newpass"
                )

                accountRepository.save(updatedAccount)
                entityManager.flush()
                entityManager.clear()

                val verifiedAccount = entityManager.find(AccountEntity::class.java, persistedAccount.id)

                verifiedAccount.shouldNotBe(null)
                verifiedAccount.id.shouldBe(persistedAccount.id)
                verifiedAccount.name.shouldBe("Updated Name")
                verifiedAccount.username.shouldBe("originaluser") // username unchanged
                verifiedAccount.password.shouldBe("newpass")
            }
        }

        context("existsById()") {

            test("Should return true when account exists") {
                val account = AccountEntity(
                    name = "Existing User",
                    username = "existinguser",
                    password = "password123"
                )
                val persistedAccount = entityManager.persist(account)
                entityManager.flush()

                val exists = accountRepository.existsById(persistedAccount.id!!)

                exists.shouldBe(true)
            }

            test("Should return false when account doesn't exist") {
                val exists = accountRepository.existsById(999L)

                exists.shouldBe(false)
            }
        }

        context("deleteById()") {

            test("Should delete existing account") {
                val account = AccountEntity(
                    name = "Account to Delete",
                    username = "deleteme",
                    password = "password123"
                )
                val persistedAccount = entityManager.persist(account)
                entityManager.flush()
                val accountId = persistedAccount.id!!

                accountRepository.deleteById(accountId)
                entityManager.flush()

                val exists = accountRepository.existsById(accountId)
                exists.shouldBe(false)
            }

            test("Should verify account is deleted from database") {
                val account = AccountEntity(
                    name = "Another Account to Delete",
                    username = "deleteme2",
                    password = "password123"
                )
                val persistedAccount = entityManager.persist(account)
                entityManager.flush()
                val accountId = persistedAccount.id!!

                accountRepository.deleteById(accountId)
                entityManager.flush()
                entityManager.clear()

                val deletedAccount = entityManager.find(AccountEntity::class.java, accountId)
                deletedAccount.shouldBe(null)
            }
        }

        context("count()") {

            test("Should return correct count of accounts") {
                entityManager.persist(AccountEntity(name = "User 1", username = "user1", password = "pass1"))
                entityManager.persist(AccountEntity(name = "User 2", username = "user2", password = "pass2"))
                entityManager.persist(AccountEntity(name = "User 3", username = "user3", password = "pass3"))
                entityManager.persist(AccountEntity(name = "User 4", username = "user4", password = "pass4"))
                entityManager.flush()

                val count = accountRepository.count()

                count.shouldBe(4)
            }
        }
    }
}

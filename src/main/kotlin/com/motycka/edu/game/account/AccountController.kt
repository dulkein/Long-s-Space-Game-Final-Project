package com.motycka.edu.game.account

import com.motycka.edu.game.account.domain.toAccount
import com.motycka.edu.game.account.domain.toAccountResponse
import com.motycka.edu.game.account.dto.AccountRegistrationRequest
import com.motycka.edu.game.account.dto.AccountResponse
import io.github.oshai.kotlinlogging.KotlinLogging
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

/**
 * This is example of a controller class that handles HTTP requests for the account resource with service dependency injection.
 */
@RestController
@RequestMapping("/api/accounts")
class AccountController(
    private val accountService: AccountService
) {

    @GetMapping
    fun getAccount(): ResponseEntity<AccountResponse> {
        logger.info { "GET /api/accounts - Getting authenticated user account" }

        try {
            val account = accountService.getAccount().toAccountResponse().also {
                logger.info { "GET /api/accounts - Success: returning account for user '${it.username}'" }
                logger.debug { "Account details: $it" }
            }
            return ResponseEntity.ok(account)
        } catch (e: Exception) {
            logger.error(e) { "GET /api/accounts - Error getting account: ${e.message}" }
            throw e
        }
    }

    @PostMapping
    fun postAccount(
        @RequestBody account: AccountRegistrationRequest
    ): ResponseEntity<AccountResponse?> {
        logger.debug { "Creating account: ${account.copy(password ="***")}" }
        val response = accountService.createAccount(
            account = account.toAccount()
        ).toAccountResponse().also {
            logger.debug { "Responding with: $it" }
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(response)
    }

    companion object {
        private val logger = KotlinLogging.logger {}
    }

}

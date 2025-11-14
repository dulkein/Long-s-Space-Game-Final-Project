package com.motycka.edu.game.account

import com.motycka.edu.game.account.domain.Account
import com.motycka.edu.game.account.domain.AccountId
import com.motycka.edu.game.account.domain.toDomain
import com.motycka.edu.game.account.domain.toEntity
import io.github.oshai.kotlinlogging.KotlinLogging
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.security.core.userdetails.UsernameNotFoundException
import org.springframework.stereotype.Service
import kotlin.jvm.optionals.getOrNull

@Service
class AccountService(
    private val accountRepository: AccountRepository,
) {

    fun getAccount(): Account {
        logger.debug { "Getting current user" }
        val currentUserId = getCurrentAccountId()
        return accountRepository.findById(currentUserId).getOrNull()?.toDomain()
            ?: throw UsernameNotFoundException(currentUserId.toString())
    }

    fun getCurrentAccountId(): AccountId {
        logger.debug { "Getting current account" }
        val authentication = SecurityContextHolder.getContext().authentication
        val principal = authentication.principal
        return if (principal is UserDetails) {
            accountRepository.findByUsername(principal.username)?.id
                ?: throw UsernameNotFoundException(principal.username)
        } else {
            error("Unknown principal type: $principal")
        }
    }

    fun getByUsername(username: String): Account? {
        logger.info { "AccountService: Looking up user '$username'" }
        val account = accountRepository.findByUsername(username = username)?.toDomain()

        if (account != null) {
            logger.info { "AccountService: Found user '$username' with id=${account.id}" }
        } else {
            logger.warn { "AccountService: User '$username' NOT found in database" }
        }

        return account
    }

    fun createAccount(account: Account): Account {
        logger.debug { "Creating new user: $account" }
        return try {
            accountRepository.save(account.toEntity()).toDomain() //?: error(CREATE_ERROR)
        } catch (e: Exception) {
            logger.error(e) { "Error creating account: ${e.message}" }
            throw e
        }
    }


    companion object {
        private val logger = KotlinLogging.logger {}
    }
}

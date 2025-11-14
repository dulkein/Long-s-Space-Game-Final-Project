package com.motycka.edu.game.account.domain

import com.motycka.edu.game.account.AccountEntity
import com.motycka.edu.game.account.dto.AccountRegistrationRequest
import com.motycka.edu.game.account.dto.AccountResponse


fun AccountEntity.toDomain() = Account(
    id = id,
    name = name,
    username = username,
    password = password
)

fun Account.toEntity() = AccountEntity(
    id = id,
    name = name,
    username = username,
    password = password
)

fun AccountRegistrationRequest.toAccount() = Account(
    id = null,
    name = name,
    username = username,
    password = password
)

fun Account.toAccountResponse() = AccountResponse(
    id = requireNotNull(id) { "Account id must not be null" },
    name = name,
    username = username,
    password = "***" // we don't want to expose the password in the response
)

package com.motycka.edu.game.character

import com.motycka.edu.game.account.AccountService
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class CharacterService(
    private val characterRepository: CharacterRepository,
    private val accountService: AccountService
) {

    @Transactional(readOnly = true)
    fun getAll(characterClass: CharacterClass?, name: String?): List<CharacterResponse> {
        val current = accountService.currentAccount()
        val all = characterRepository.findAll()

        return all
            .filter { c -> characterClass == null || c.characterClass == characterClass }
            .filter { c -> name.isNullOrBlank() || c.name.contains(name!!, ignoreCase = true) }
            .map { CharacterService.toResponse(it, current.id!!) }
    }

    @Transactional(readOnly = true)
    fun getById(id: Long): CharacterResponse {
        val currentId = accountService.currentAccount().id!!
        val entity = characterRepository.findById(id)
            .orElseThrow { NoSuchElementException("Character not found") }

        return CharacterService.toResponse(entity, currentId)
    }

    @Transactional
    fun create(request: CharacterCreateRequest): CharacterResponse {
        CharacterService.validateAttributes(
            request.health,
            request.attack,
            request.stamina,
            request.defense,
            request.mana,
            request.healing,
            request.characterClass
        )

        val owner = accountService.currentAccount()
        val entity = CharacterEntity(
            name = request.name,
            health = request.health,
            attack = request.attack,
            stamina = request.stamina,
            defense = request.defense,
            mana = request.mana,
            healing = request.healing,
            characterClass = request.characterClass,
            owner = owner
        )

        val saved = characterRepository.save(entity)
        return CharacterService.toResponse(saved, owner.id!!)
    }

    @Transactional
    fun update(id: Long, request: CharacterUpdateRequest): CharacterResponse {
        val current = accountService.currentAccount()
        val entity = characterRepository.findById(id)
            .orElseThrow { NoSuchElementException("Character not found") }

        if (entity.owner.id != current.id) {
            throw IllegalAccessException("You can only level up your own characters")
        }

        CharacterService.validateAttributes(
            request.health,
            request.attack,
            request.stamina,
            request.defense,
            request.mana,
            request.healing,
            entity.characterClass
        )

        entity.health = request.health
        entity.attack = request.attack
        entity.stamina = request.stamina
        entity.defense = request.defense
        entity.mana = request.mana
        entity.healing = request.healing

        val saved = characterRepository.save(entity)
        return CharacterService.toResponse(saved, current.id!!)
    }

    @Transactional(readOnly = true)
    fun getChallengers(): List<CharacterResponse> {
        val current = accountService.currentAccount()
        return characterRepository.findByOwner(current)
            .map { CharacterService.toResponse(it, current.id!!) }
    }

    @Transactional(readOnly = true)
    fun getOpponents(): List<CharacterResponse> {
        val current = accountService.currentAccount()
        return characterRepository.findByOwnerNot(current)
            .map { CharacterService.toResponse(it, current.id!!) }
    }

    private fun validateAttributes(
        health: Int,
        attack: Int,
        stamina: Int?,
        defense: Int?,
        mana: Int?,
        healing: Int?,
        characterClass: CharacterClass
    ) {
        if (health <= 0 || attack <= 0) {
            throw IllegalArgumentException("Health and attack must be positive")
        }

        when (characterClass) {
            CharacterClass.WARRIOR -> {
                if (stamina == null || defense == null) {
                    throw IllegalArgumentException("Warriors must have stamina and defense")
                }
                if (mana != null || healing != null) {
                    throw IllegalArgumentException("Warriors cannot have mana or healing")
                }
            }

            CharacterClass.SORCERER -> {
                if (mana == null || healing == null) {
                    throw IllegalArgumentException("Sorcerers must have mana and healing")
                }
                if (stamina != null || defense != null) {
                    throw IllegalArgumentException("Sorcerers cannot have stamina or defense")
                }
            }
        }

        val totalPoints =
            health + attack +
                    (stamina ?: 0) + (defense ?: 0) +
                    (mana ?: 0) + (healing ?: 0)

        if (totalPoints > 300) {
            throw IllegalArgumentException("Total stat points must not exceed 300")
        }
    }

    fun computeLevel(experience: Int): Level {
        val levelNumeric = (experience / 400) + 1
        return Level.fromNumeric(levelNumeric.coerceAtMost(10))
    }

    fun shouldLevelUp(entity: CharacterEntity): Boolean {
        val expectedLevel = CharacterService.computeLevel(entity.experience)
        return expectedLevel != entity.level
    }

    fun applyLevelSync(entity: CharacterEntity) {
        val newLevel = CharacterService.computeLevel(entity.experience)
        entity.level = newLevel
    }

    fun toResponse(entity: CharacterEntity, currentAccountId: Long): CharacterResponse =
        CharacterResponse(
            id = entity.id!!,
            name = entity.name,
            health = entity.health,
            attack = entity.attack,
            stamina = entity.stamina,
            defense = entity.defense,
            mana = entity.mana,
            healing = entity.healing,
            characterClass = entity.characterClass,
            level = entity.level,
            experience = entity.experience,
            shouldLevelUp = CharacterService.shouldLevelUp(entity),
            isOwner = entity.owner.id == currentAccountId
        )
}
package com.motycka.edu.game.character

import com.motycka.edu.game.model.Level

data class CharacterResponse(
    val id: Long,
    val name: String,
    val health: Int,
    val attack: Int,
    val stamina: Int?,
    val defense: Int?,
    val mana: Int?,
    val healing: Int?,
    val characterClass: CharacterClass,
    val level: Level,
    val experience: Int,
    val shouldLevelUp: Boolean,
    val isOwner: Boolean
)

data class CharacterCreateRequest(
    val name: String,
    val health: Int,
    val attack: Int,
    val stamina: Int?,
    val defense: Int?,
    val mana: Int?,
    val healing: Int?,
    val characterClass: CharacterClass
)

data class CharacterUpdateRequest(
    val health: Int,
    val attack: Int,
    val stamina: Int?,
    val defense: Int?,
    val mana: Int?,
    val healing: Int?
)

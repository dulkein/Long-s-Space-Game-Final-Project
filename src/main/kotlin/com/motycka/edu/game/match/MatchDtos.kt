package com.motycka.edu.game.match

import com.motycka.edu.game.model.CharacterClass
import com.motycka.edu.game.model.Level

data class MatchCharacterSummary(
    val id: Long,
    val name: String,
    val characterClass: CharacterClass,
    val level: Level,
    val experienceTotal: Int,
    val experienceGained: Int
)

data class RoundResponse(
    val round: Int,
    val characterId: Long,
    val healthDelta: Int,
    val staminaDelta: Int,
    val manaDelta: Int
)

data class MatchResponse(
    val id: Long,
    val challenger: MatchCharacterSummary,
    val opponent: MatchCharacterSummary,
    val rounds: List<RoundResponse>,
    val matchOutcome: MatchOutcome
)

data class MatchCreateRequest(
    val rounds: Int,
    val challengerId: Long,
    val opponentId: Long
)

package com.motycka.edu.game.match

import com.motycka.edu.game.account.AccountService
import com.motycka.edu.game.character.CharacterEntity
import com.motycka.edu.game.character.CharacterRepository
import com.motycka.edu.game.character.CharacterService
import com.motycka.edu.game.match.RoundRepository.RoundRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import kotlin.math.sign

@Service
class MatchService(
    private val matchRepository: MatchRepository,
    private val characterRepository: CharacterRepository,
    private val roundRepository: RoundRepository,
    private val experienceStrategy: ExperienceCalculationStrategy,
    private val accountService: AccountService,
    private val characterService: CharacterService
) {

    @Transactional
    fun createMatch(request: MatchCreateRequest): MatchResponse {
        val challenger = characterRepository.findById(request.challengerId)
            .orElseThrow { NoSuchElementException("Challenger not found") }
        val opponent = characterRepository.findById(request.opponentId)
            .orElseThrow { NoSuchElementException("Opponent not found") }

        val current = accountService.currentAccount()
        if (challenger.owner.id != current.id) {
            throw IllegalAccessException("You must own the challenger character")
        }

        val (rounds, outcome) = simulateBattle(challenger, opponent, request.rounds)

        val challengerXp =
            experienceStrategy.calculateChallengerXp(challenger.level, opponent.level, outcome)
        val opponentXp = experienceStrategy.calculateOpponentXp()

        challenger.experience += challengerXp
        opponent.experience += opponentXp

        when (outcome) {
            MatchOutcome.CHALLENGER_WON -> {
                challenger.wins++; opponent.losses++
            }
            MatchOutcome.OPPONENT_WON -> {
                challenger.losses++; opponent.wins++
            }
            MatchOutcome.DRAW -> {
                challenger.draws++; opponent.draws++
            }
        }

        characterService.applyLevelSync(challenger)
        characterService.applyLevelSync(opponent)

        characterRepository.save(challenger)
        characterRepository.save(opponent)

        val match = MatchEntity(
            challenger = challenger,
            opponent = opponent,
            matchOutcome = outcome,
            challengerExperienceGained = challengerXp,
            opponentExperienceGained = opponentXp
        )

        // attach rounds to this real match
        rounds.forEach { it.match = match }
        match.rounds.addAll(rounds)

        val saved = matchRepository.save(match)
        roundRepository.saveAll(rounds)

        return saved.toResponse()
    }

    @Transactional(readOnly = true)
    fun getAllMatches(): List<MatchResponse> =
        matchRepository.findAll()
            .sortedByDescending { it.id }
            .map { it.toResponse() }

    private fun simulateBattle(
        challenger: CharacterEntity,
        opponent: CharacterEntity,
        roundCount: Int
    ): Pair<List<RoundEntity>, MatchOutcome> {
        var challengerHealth = challenger.health
        var opponentHealth = opponent.health

        var challengerResource = (challenger.stamina ?: challenger.mana ?: 0)
        var opponentResource = (opponent.stamina ?: opponent.mana ?: 0)

        val rounds = mutableListOf<RoundEntity>()

        // temporary dummy match – replaced later
        val dummyMatch = MatchEntity(
            challenger = challenger,
            opponent = opponent,
            matchOutcome = MatchOutcome.DRAW,
            challengerExperienceGained = 0,
            opponentExperienceGained = 0
        )

        for (round in 1..roundCount) {
            val challengerDamage =
                (challenger.attack - (opponent.defense ?: 0).coerceAtMost(challenger.attack / 2))
                    .coerceAtLeast(5)
            val opponentDamage =
                (opponent.attack - (challenger.defense ?: 0).coerceAtMost(opponent.attack / 2))
                    .coerceAtLeast(5)

            challengerHealth -= opponentDamage
            opponentHealth -= challengerDamage

            challengerResource -= 5
            opponentResource -= 5

            rounds += RoundEntity(
                roundNumber = round,
                character = challenger,
                healthDelta = -opponentDamage,
                staminaDelta = if (challenger.stamina != null) -5 else 0,
                manaDelta = if (challenger.mana != null) -5 else 0,
                match = dummyMatch
            )

            rounds += RoundEntity(
                roundNumber = round,
                character = opponent,
                healthDelta = -challengerDamage,
                staminaDelta = if (opponent.stamina != null) -5 else 0,
                manaDelta = if (opponent.mana != null) -5 else 0,
                match = dummyMatch
            )

            if (challengerHealth <= 0 || opponentHealth <= 0) break
        }

        val outcome = when (challengerHealth.compareTo(opponentHealth).sign) {
            1 -> MatchOutcome.CHALLENGER_WON
            -1 -> MatchOutcome.OPPONENT_WON
            else -> MatchOutcome.DRAW
        }

        return rounds to outcome
    }

    private fun MatchEntity.toResponse(): MatchResponse {
        val challengerSummary = MatchCharacterSummary(
            id = challenger.id!!,
            name = challenger.name,
            characterClass = challenger.characterClass,
            level = challenger.level,
            experienceTotal = challenger.experience,
            experienceGained = challengerExperienceGained
        )

        val opponentSummary = MatchCharacterSummary(
            id = opponent.id!!,
            name = opponent.name,
            characterClass = opponent.characterClass,
            level = opponent.level,
            experienceTotal = opponent.experience,
            experienceGained = opponentExperienceGained
        )

        val roundDtos = rounds
            .sortedWith(compareBy<RoundEntity> { it.roundNumber }.thenBy { it.character.id })
            .map {
                RoundResponse(
                    round = it.roundNumber,
                    characterId = it.character.id!!,
                    healthDelta = it.healthDelta,
                    staminaDelta = it.staminaDelta,
                    manaDelta = it.manaDelta
                )
            }

        return MatchResponse(
            id = id!!,
            challenger = challengerSummary,
            opponent = opponentSummary,
            rounds = roundDtos,
            matchOutcome = matchOutcome
        )
    }
}

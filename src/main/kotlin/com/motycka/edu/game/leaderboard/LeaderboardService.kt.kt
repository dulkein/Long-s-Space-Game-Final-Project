package com.motycka.edu.game.leaderboard

import com.motycka.edu.game.account.AccountService
import com.motycka.edu.game.character.CharacterRepository
import com.motycka.edu.game.character.CharacterService
import com.motycka.edu.game.model.CharacterClass
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class `LeaderboardService.kt`(
    private val characterRepository: CharacterRepository,
    private val characterService: CharacterService,
    private val accountService: AccountService
) {

    @Transactional(readOnly = true)
    fun getLeaderboard(characterClass: CharacterClass?): List<LeaderboardEntry> {
        val currentId = accountService.currentAccount().id!!

        val characters = characterRepository.findAll()
            .filter { characterClass == null || it.characterClass == characterClass }
            .sortedWith(
                compareByDescending<com.motycka.edu.game.character.CharacterEntity> { it.wins }
                    .thenBy { it.losses }
                    .thenByDescending { it.experience }
            )

        return characters.mapIndexed { index, entity ->
            val dto = characterService.toResponse(entity, currentId)
            LeaderboardEntry(
                position = index + 1,
                character = dto,
                wins = entity.wins,
                losses = entity.losses,
                draws = entity.draws
            )
        }
    }
}

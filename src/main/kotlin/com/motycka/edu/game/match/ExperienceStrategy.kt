package com.motycka.edu.game.match

import com.motycka.edu.game.model.Level
import org.springframework.stereotype.Component
import kotlin.math.max

interface ExperienceCalculationStrategy {
    fun calculateChallengerXp(challengerLevel: Level, opponentLevel: Level, outcome: MatchOutcome): Int
    fun calculateOpponentXp(): Int
}

@Component
class LevelBasedExperienceStrategy : ExperienceCalculationStrategy {

    override fun calculateChallengerXp(
        challengerLevel: Level,
        opponentLevel: Level,
        outcome: MatchOutcome
    ): Int {
        val levelDiff = opponentLevel.numeric - challengerLevel.numeric
        val base = max(60.0, 100.0 * (1 + levelDiff * 0.2)).toInt()

        return when (outcome) {
            MatchOutcome.CHALLENGER_WON -> (base * 1.5).toInt()
            MatchOutcome.OPPONENT_WON -> 15
            MatchOutcome.DRAW -> (base * 0.5).toInt()
        }
    }

    override fun calculateOpponentXp(): Int = 20
}

package com.motycka.edu.game.web

import com.motycka.edu.game.leaderboard.LeaderboardEntry
import com.motycka.edu.game.leaderboard.LeaderboardService
import com.motycka.edu.game.model.CharacterClass
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/leaderboards")
class LeaderboardController(
    private val leaderboardService: LeaderboardService
) {

    @GetMapping
    fun getLeaderboard(
        @RequestParam("class", required = false) characterClass: CharacterClass?
    ): List<LeaderboardEntry> =
        leaderboardService.getLeaderboard(characterClass)
}

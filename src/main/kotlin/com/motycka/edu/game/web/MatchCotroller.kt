package com.motycka.edu.game.web

import com.motycka.edu.game.match.MatchCreateRequest
import com.motycka.edu.game.match.MatchResponse
import com.motycka.edu.game.match.MatchService
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/matches")
class MatchController(
    private val matchService: MatchService
) {

    @GetMapping
    fun getAll(): List<MatchResponse> =
        matchService.getAllMatches()

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    fun create(@RequestBody request: MatchCreateRequest): MatchResponse =
        matchService.createMatch(request)
}

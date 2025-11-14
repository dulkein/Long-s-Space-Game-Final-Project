package com.motycka.edu.game.web

import com.motycka.edu.game.character.CharacterCreateRequest
import com.motycka.edu.game.character.CharacterResponse
import com.motycka.edu.game.character.CharacterService
import com.motycka.edu.game.character.CharacterUpdateRequest
import com.motycka.edu.game.model.CharacterClass
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/characters")
class CharacterController(
    private val characterService: CharacterService
) {

    @GetMapping
    fun getAll(
        @RequestParam("class", required = false) characterClass: CharacterClass?,
        @RequestParam("name", required = false) name: String?
    ): List<CharacterResponse> =
        characterService.getAll(characterClass, name)

    @GetMapping("/{id}")
    fun getById(@PathVariable id: Long): CharacterResponse =
        characterService.getById(id)

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    fun create(@RequestBody request: CharacterCreateRequest): CharacterResponse =
        characterService.create(request)

    @PutMapping("/{id}")
    fun update(
        @PathVariable id: Long,
        @RequestBody request: CharacterUpdateRequest
    ): CharacterResponse =
        characterService.update(id, request)

    @GetMapping("/challengers")
    fun getChallengers(): List<CharacterResponse> =
        characterService.getChallengers()

    @GetMapping("/opponents")
    fun getOpponents(): List<CharacterResponse> =
        characterService.getOpponents()
}

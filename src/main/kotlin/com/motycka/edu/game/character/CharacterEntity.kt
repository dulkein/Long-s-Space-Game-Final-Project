package com.motycka.edu.game.character

import com.motycka.edu.game.account.AccountEntity
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.FetchType
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.JoinColumn
import jakarta.persistence.ManyToOne
import jakarta.persistence.Table

@Entity
@Table(name = "characters")
class CharacterEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,

    var name: String,

    var health: Int,
    var attack: Int,

    var stamina: Int? = null,
    var defense: Int? = null,

    var mana: Int? = null,
    var healing: Int? = null,

    @Enumerated(EnumType.STRING)
    var characterClass: CharacterClass,

    @Enumerated(EnumType.STRING)
    var level: Level = Level.LEVEL_1,

    var experience: Int = 0,

    var wins: Int = 0,
    var losses: Int = 0,
    var draws: Int = 0,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_id")
    var owner: AccountEntity
)
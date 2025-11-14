package com.motycka.edu.game.match

import com.motycka.edu.game.character.CharacterEntity
import com.motycka.edu.game.model.MatchOutcome
import jakarta.persistence.*
import java.time.Instant

@Entity
@Table(name = "matches")
class MatchEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "challenger_id")
    var challenger: CharacterEntity,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "opponent_id")
    var opponent: CharacterEntity,

    @Enumerated(EnumType.STRING)
    var matchOutcome: MatchOutcome,

    var challengerExperienceGained: Int,
    var opponentExperienceGained: Int,

    var createdAt: Instant = Instant.now()
) {

    @OneToMany(mappedBy = "match", cascade = [CascadeType.ALL], orphanRemoval = true)
    var rounds: MutableList<RoundEntity> = mutableListOf()
}

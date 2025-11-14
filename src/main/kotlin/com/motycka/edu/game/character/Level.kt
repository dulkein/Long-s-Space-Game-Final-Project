package com.motycka.edu.game.character

enum class Level(val numeric: Int) {
    LEVEL_1(1),
    LEVEL_2(2),
    LEVEL_3(3),
    LEVEL_4(4),
    LEVEL_5(5),
    LEVEL_6(6),
    LEVEL_7(7),
    LEVEL_8(8),
    LEVEL_9(9),
    LEVEL_10(10);

    companion object {
        fun fromNumeric(value: Int): Level =
            entries.firstOrNull { it.numeric == value } ?: LEVEL_10
    }
}
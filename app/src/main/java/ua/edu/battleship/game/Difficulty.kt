package ua.edu.battleship.game

import java.util.Random

enum class Difficulty {
    EASY {
        override fun createStrategy(random: Random): ShotStrategy = RandomShotStrategy(random)
    },

    NORMAL {
        override fun createStrategy(random: Random): ShotStrategy = HuntTargetShotStrategy(random)
    };

    abstract fun createStrategy(random: Random): ShotStrategy
}

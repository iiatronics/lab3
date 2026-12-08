package ua.edu.battleship.game

import java.io.Serializable
import java.util.Random

class Game(
    val difficulty: Difficulty = Difficulty.NORMAL,
    random: Random = Random(),
) : Serializable {
    private val placer = FleetPlacer(random)
    private val computerStrategy: ShotStrategy = difficulty.createStrategy(random)

    val playerBoard = Board()

    val computerBoard = Board()

    var phase: GamePhase = GamePhase.SETUP
        private set

    var playerShotCount: Int = 0
        private set

    var lastPlayerShot: Shot? = null
        private set

    var lastComputerShot: Shot? = null
        private set

    var lastShot: Shot? = null
        private set

    init {
        placer.placeRandomly(playerBoard)
        placer.placeRandomly(computerBoard)
    }

    fun shufflePlayerFleet() {
        check(phase == GamePhase.SETUP) { "The fleet cannot be moved during the battle" }
        placer.placeRandomly(playerBoard)
    }

    fun start() {
        check(phase == GamePhase.SETUP) { "The battle has already begun" }
        phase = GamePhase.PLAYER_TURN
    }

    fun canPlayerShoot(target: Coordinate): Boolean =
        phase == GamePhase.PLAYER_TURN && target.isOnBoard && !computerBoard.isShot(target)

    fun playerShoot(target: Coordinate): ShotResult {
        check(phase == GamePhase.PLAYER_TURN) { "It is not the player's turn: $phase" }
        val result = computerBoard.shoot(target)
        playerShotCount++
        lastPlayerShot = Shot(Side.PLAYER, target, result)
        lastShot = lastPlayerShot
        phase = when {
            computerBoard.allShipsSunk -> GamePhase.PLAYER_WON
            result.givesExtraTurn -> GamePhase.PLAYER_TURN
            else -> GamePhase.COMPUTER_TURN
        }
        return result
    }

    fun computerShoot(): Shot {
        check(phase == GamePhase.COMPUTER_TURN) { "It is not the computer's turn: $phase" }
        val target = computerStrategy.nextTarget(playerBoard)
        val shot = Shot(Side.COMPUTER, target, playerBoard.shoot(target))
        lastComputerShot = shot
        lastShot = shot
        phase = when {
            playerBoard.allShipsSunk -> GamePhase.COMPUTER_WON
            shot.result.givesExtraTurn -> GamePhase.COMPUTER_TURN
            else -> GamePhase.PLAYER_TURN
        }
        return shot
    }

    companion object {
        private const val serialVersionUID = 1L
    }
}

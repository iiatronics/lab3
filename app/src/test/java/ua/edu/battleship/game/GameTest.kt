package ua.edu.battleship.game

import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.ObjectInputStream
import java.io.ObjectOutputStream
import java.util.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class GameTest {
    private fun newGame(seed: Long = 1, difficulty: Difficulty = Difficulty.NORMAL) =
        Game(difficulty, Random(seed))

    private fun startedGame(seed: Long = 1) = newGame(seed).apply { start() }

    private fun Game.waterCell() = Board.ALL_CELLS.first { computerBoard.shipAt(it) == null }

    private fun Game.shipCell() = Board.ALL_CELLS.first { computerBoard.shipAt(it) != null }

    private fun Game.layout(board: Board) = board.ships.map { it.toString() }.sorted()

    private fun Game.sinkComputerFleet() {
        computerBoard.ships.flatMap { it.cells }.forEach { playerShoot(it) }
    }

    @Test
    fun `new game waits for the player to check the fleet`() {
        val game = newGame()

        assertEquals(GamePhase.SETUP, game.phase)
        assertEquals(10, game.playerBoard.ships.size)
        assertEquals(10, game.computerBoard.ships.size)
        assertEquals(0, game.playerShotCount)
        assertNull(game.lastPlayerShot)
        assertNull(game.lastComputerShot)
        assertNull(game.lastShot)
    }

    @Test
    fun `game remembers its difficulty`() {
        assertEquals(Difficulty.EASY, newGame(difficulty = Difficulty.EASY).difficulty)
        assertEquals(Difficulty.NORMAL, Game().difficulty)
    }

    @Test
    fun `fleets of the player and the computer are different`() {
        val game = newGame()

        assertNotEquals(game.layout(game.playerBoard), game.layout(game.computerBoard))
    }

    @Test
    fun `shuffle moves the player's fleet and keeps the computer's one`() {
        val game = newGame()
        val playerBefore = game.layout(game.playerBoard)
        val computerBefore = game.layout(game.computerBoard)

        game.shufflePlayerFleet()

        assertNotEquals(playerBefore, game.layout(game.playerBoard))
        assertEquals(computerBefore, game.layout(game.computerBoard))
        assertEquals(10, game.playerBoard.ships.size)
    }

    @Test
    fun `fleet cannot be shuffled during the battle`() {
        val game = startedGame()

        assertThrows(IllegalStateException::class.java) { game.shufflePlayerFleet() }
    }

    @Test
    fun `player shoots first`() {
        assertEquals(GamePhase.PLAYER_TURN, startedGame().phase)
    }

    @Test
    fun `battle cannot be started twice`() {
        val game = startedGame()

        assertThrows(IllegalStateException::class.java) { game.start() }
    }

    @Test
    fun `nobody shoots before the battle`() {
        val game = newGame()

        assertFalse(game.canPlayerShoot(Coordinate(0, 0)))
        assertThrows(IllegalStateException::class.java) { game.playerShoot(Coordinate(0, 0)) }
        assertThrows(IllegalStateException::class.java) { game.computerShoot() }
    }

    @Test
    fun `after a miss the turn passes to the computer`() {
        val game = startedGame()
        val target = game.waterCell()

        assertEquals(ShotResult.MISS, game.playerShoot(target))

        assertEquals(GamePhase.COMPUTER_TURN, game.phase)
        assertEquals(Shot(Side.PLAYER, target, ShotResult.MISS), game.lastPlayerShot)
        assertEquals(game.lastPlayerShot, game.lastShot)
        assertEquals(1, game.playerShotCount)
    }

    @Test
    fun `after a hit the player shoots again`() {
        val game = startedGame()

        val result = game.playerShoot(game.shipCell())

        assertTrue(result.givesExtraTurn)
        assertEquals(GamePhase.PLAYER_TURN, game.phase)
    }

    @Test
    fun `player cannot shoot at the same cell twice`() {
        val game = startedGame()
        val target = game.shipCell()
        game.playerShoot(target)

        assertFalse(game.canPlayerShoot(target))
        assertThrows(IllegalStateException::class.java) { game.playerShoot(target) }
        assertEquals(1, game.playerShotCount)
    }

    @Test
    fun `player cannot shoot outside of the board`() {
        val game = startedGame()

        assertFalse(game.canPlayerShoot(Coordinate(10, 10)))
        assertThrows(IllegalArgumentException::class.java) { game.playerShoot(Coordinate(10, 10)) }
    }

    @Test
    fun `player cannot shoot during the computer's turn`() {
        val game = startedGame()
        game.playerShoot(game.waterCell())

        assertFalse(game.canPlayerShoot(game.shipCell()))
        assertThrows(IllegalStateException::class.java) { game.playerShoot(game.shipCell()) }
    }

    @Test
    fun `computer cannot shoot during the player's turn`() {
        assertThrows(IllegalStateException::class.java) { startedGame().computerShoot() }
    }

    @Test
    fun `computer shoots until it misses`() {
        val game = startedGame()
        game.playerShoot(game.waterCell())

        var shot = game.computerShoot()
        while (shot.result.givesExtraTurn) {
            assertEquals(GamePhase.COMPUTER_TURN, game.phase)
            shot = game.computerShoot()
        }

        assertEquals(GamePhase.PLAYER_TURN, game.phase)
        assertEquals(Side.COMPUTER, shot.shooter)
        assertEquals(shot, game.lastComputerShot)
        assertEquals(shot, game.lastShot)
        assertEquals(Side.PLAYER, game.lastPlayerShot?.shooter)
        assertEquals(CellState.MISS, game.playerBoard.stateAt(shot.target, revealShips = true))
    }

    @Test
    fun `player wins when all computer's ships are sunk`() {
        val game = startedGame()

        game.sinkComputerFleet()

        assertEquals(GamePhase.PLAYER_WON, game.phase)
        assertTrue(game.phase.isOver)
        assertEquals(20, game.playerShotCount)
        assertEquals(0, game.computerBoard.shipsAfloat)
    }

    @Test
    fun `nobody shoots after the end of the game`() {
        val game = startedGame()
        game.sinkComputerFleet()

        assertFalse(game.canPlayerShoot(game.waterCell()))
        assertThrows(IllegalStateException::class.java) { game.playerShoot(game.waterCell()) }
        assertThrows(IllegalStateException::class.java) { game.computerShoot() }
    }

    @Test
    fun `computer wins when the player only misses`() {
        val game = startedGame(seed = 3)
        val water = Board.ALL_CELLS.filter { game.computerBoard.shipAt(it) == null }.iterator()

        while (!game.phase.isOver) {
            when (game.phase) {
                GamePhase.PLAYER_TURN -> game.playerShoot(water.next())
                else -> game.computerShoot()
            }
        }

        assertEquals(GamePhase.COMPUTER_WON, game.phase)
        assertTrue(game.playerBoard.allShipsSunk)
        assertEquals(10, game.computerBoard.shipsAfloat)
    }

    @Test
    fun `only finished phases are over`() {
        assertEquals(
            listOf(GamePhase.PLAYER_WON, GamePhase.COMPUTER_WON),
            GamePhase.entries.filter { it.isOver },
        )
    }

    @Test
    fun `whole games end with a winner for any seed and difficulty`() {
        for (difficulty in Difficulty.entries) {
            for (seed in 0L until 50L) {
                val game = Game(difficulty, Random(seed)).apply { start() }
                val player = HuntTargetShotStrategy(Random(seed + 1000))
                var moves = 0

                while (!game.phase.isOver) {
                    when (game.phase) {
                        GamePhase.PLAYER_TURN -> game.playerShoot(player.nextTarget(game.computerBoard))
                        else -> game.computerShoot()
                    }
                    moves++
                }

                assertTrue("seed $seed", moves <= 200)
                assertTrue(game.playerBoard.allShipsSunk != game.computerBoard.allShipsSunk)
            }
        }
    }

    @Test
    fun `saved game continues from the same position`() {
        val game = startedGame(seed = 9)
        game.playerShoot(game.shipCell())
        game.playerShoot(game.waterCell())
        game.computerShoot()

        val bytes = ByteArrayOutputStream().also { ObjectOutputStream(it).writeObject(game) }
        val restored = ObjectInputStream(ByteArrayInputStream(bytes.toByteArray())).readObject() as Game

        assertEquals(game.phase, restored.phase)
        assertEquals(game.difficulty, restored.difficulty)
        assertEquals(game.playerShotCount, restored.playerShotCount)
        assertEquals(game.lastPlayerShot, restored.lastPlayerShot)
        assertEquals(game.lastComputerShot, restored.lastComputerShot)
        assertEquals(game.lastShot, restored.lastShot)
        for (cell in Board.ALL_CELLS) {
            assertEquals(
                game.playerBoard.stateAt(cell, revealShips = true),
                restored.playerBoard.stateAt(cell, revealShips = true),
            )
            assertEquals(
                game.computerBoard.stateAt(cell, revealShips = true),
                restored.computerBoard.stateAt(cell, revealShips = true),
            )
        }
        while (restored.phase == GamePhase.COMPUTER_TURN) {
            restored.computerShoot()
        }
        assertTrue(restored.phase == GamePhase.PLAYER_TURN || restored.phase.isOver)
    }
}

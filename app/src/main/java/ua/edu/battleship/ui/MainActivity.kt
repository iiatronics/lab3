package ua.edu.battleship.ui

import android.app.Activity
import android.app.AlertDialog
import android.app.Dialog
import android.content.Context
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.Button
import android.widget.TextView
import java.util.Locale
import timber.log.Timber
import ua.edu.battleship.R
import ua.edu.battleship.game.Board
import ua.edu.battleship.game.Coordinate
import ua.edu.battleship.game.Difficulty
import ua.edu.battleship.game.Game
import ua.edu.battleship.game.GamePhase
import ua.edu.battleship.game.Shot
import ua.edu.battleship.game.ShotResult
import ua.edu.battleship.game.Side
import ua.edu.battleship.i18n.AppLanguage
import ua.edu.battleship.settings.AppSettings

class MainActivity : Activity() {
    private lateinit var settings: AppSettings
    private lateinit var game: Game
    private lateinit var formatter: CoordinateFormatter

    private lateinit var statusText: TextView
    private lateinit var lastEventText: TextView
    private lateinit var enemyPanel: View
    private lateinit var enemyCaption: TextView
    private lateinit var playerCaption: TextView
    private lateinit var enemyBoardView: BoardView
    private lateinit var playerBoardView: BoardView
    private lateinit var shuffleButton: Button
    private lateinit var startButton: Button
    private lateinit var newGameButton: Button

    private val handler = Handler(Looper.getMainLooper())
    private val computerMove = Runnable { makeComputerMove() }
    private var dialog: Dialog? = null

    private val currentLocale: Locale
        get() = resources.configuration.locales[0]

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(AppLanguage.wrap(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        setTitle(R.string.app_name)

        settings = AppSettings(this)
        formatter = CoordinateFormatter(getString(R.string.board_columns), currentLocale)
        bindViews()

        val restored = restoreGame(savedInstanceState)
        if (restored == null) {
            game = createGame()
        } else {
            game = restored
            Timber.d("Game restored in phase %s, locale %s", game.phase, currentLocale)
        }
        render()
    }

    private fun bindViews() {
        statusText = findViewById(R.id.statusText)
        lastEventText = findViewById(R.id.lastEventText)
        enemyPanel = findViewById(R.id.enemyPanel)
        enemyCaption = findViewById(R.id.enemyCaption)
        playerCaption = findViewById(R.id.playerCaption)
        enemyBoardView = findViewById(R.id.enemyBoard)
        playerBoardView = findViewById(R.id.playerBoard)
        shuffleButton = findViewById(R.id.shuffleButton)
        startButton = findViewById(R.id.startButton)
        newGameButton = findViewById(R.id.newGameButton)

        enemyBoardView.formatter = formatter
        playerBoardView.formatter = formatter
        playerBoardView.revealShips = true
        enemyBoardView.onCellClickListener = ::onEnemyCellTapped

        shuffleButton.setOnClickListener { shuffleFleet() }
        startButton.setOnClickListener { startBattle() }
        newGameButton.setOnClickListener { startNewGame() }
    }

    override fun onStart() {
        super.onStart()
        if (game.phase == GamePhase.COMPUTER_TURN) {
            scheduleComputerMove()
        }
    }

    override fun onStop() {
        handler.removeCallbacks(computerMove)
        super.onStop()
    }

    override fun onDestroy() {
        dialog?.dismiss()
        super.onDestroy()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putSerializable(KEY_GAME, game)
    }

    private fun restoreGame(state: Bundle?): Game? =
        try {
            when {
                state == null -> null
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU ->
                    state.getSerializable(KEY_GAME, Game::class.java)
                else -> @Suppress("DEPRECATION") (state.getSerializable(KEY_GAME) as? Game)
            }
        } catch (e: RuntimeException) {
            Timber.e(e, "Saved game cannot be restored, a new one is started")
            null
        }

    private fun createGame(): Game {
        val difficulty = settings.difficulty
        Timber.i("New game, difficulty %s", difficulty)
        return Game(difficulty)
    }

    private fun startNewGame() {
        handler.removeCallbacks(computerMove)
        game = createGame()
        render()
    }

    private fun shuffleFleet() {
        if (game.phase != GamePhase.SETUP) {
            return
        }
        game.shufflePlayerFleet()
        Timber.d("Player's fleet reshuffled")
        render()
    }

    private fun startBattle() {
        if (game.phase != GamePhase.SETUP) {
            return
        }
        game.start()
        Timber.i("Battle started")
        render()
    }

    private fun onEnemyCellTapped(cell: Coordinate) {
        if (!game.canPlayerShoot(cell)) {
            Timber.d("Tap on %s ignored in phase %s", formatter.format(cell), game.phase)
            return
        }
        val result = game.playerShoot(cell)
        Timber.i("Player shoots at %s: %s", formatter.format(cell), result)
        render()
        when (game.phase) {
            GamePhase.COMPUTER_TURN -> scheduleComputerMove()
            GamePhase.PLAYER_WON -> Timber.i("Player won in %d shots", game.playerShotCount)
            else -> Unit
        }
    }

    private fun scheduleComputerMove() {
        handler.removeCallbacks(computerMove)
        handler.postDelayed(computerMove, COMPUTER_MOVE_DELAY_MS)
    }

    private fun makeComputerMove() {
        if (game.phase != GamePhase.COMPUTER_TURN) {
            return
        }
        val shot = game.computerShoot()
        Timber.i("Computer shoots at %s: %s", formatter.format(shot.target), shot.result)
        render()
        when (game.phase) {
            GamePhase.COMPUTER_TURN -> scheduleComputerMove()
            GamePhase.COMPUTER_WON -> Timber.i("Computer won")
            else -> Unit
        }
    }

    private fun describe(shot: Shot): String {
        val template = when (shot.shooter) {
            Side.PLAYER -> R.string.event_player_shot
            Side.COMPUTER -> R.string.event_computer_shot
        }
        val result = when (shot.result) {
            ShotResult.MISS -> R.string.result_miss
            ShotResult.HIT -> R.string.result_hit
            ShotResult.SUNK -> R.string.result_sunk
        }
        return getString(template, formatter.format(shot.target), getString(result))
    }

    private fun render() {
        val phase = game.phase
        statusText.text = when (phase) {
            GamePhase.SETUP -> getString(R.string.status_setup)
            GamePhase.PLAYER_TURN -> getString(R.string.status_player_turn)
            GamePhase.COMPUTER_TURN -> getString(R.string.status_computer_turn)
            GamePhase.PLAYER_WON -> resources.getQuantityString(
                R.plurals.status_player_won,
                game.playerShotCount,
                game.playerShotCount,
            )
            GamePhase.COMPUTER_WON -> getString(R.string.status_computer_won)
        }
        lastEventText.text = game.lastShot?.let { describe(it) }.orEmpty()

        enemyCaption.text = caption(R.string.enemy_board, game.computerBoard)
        playerCaption.text = caption(R.string.player_board, game.playerBoard)

        enemyBoardView.board = game.computerBoard
        enemyBoardView.revealShips = phase.isOver
        enemyBoardView.highlightedCell = game.lastPlayerShot?.target
        enemyBoardView.isEnabled = phase == GamePhase.PLAYER_TURN
        enemyBoardView.contentDescription = enemyCaption.text

        playerBoardView.board = game.playerBoard
        playerBoardView.highlightedCell = game.lastComputerShot?.target
        playerBoardView.contentDescription = playerCaption.text

        val setup = phase == GamePhase.SETUP
        enemyPanel.visibility = if (setup) View.GONE else View.VISIBLE
        shuffleButton.visibility = if (setup) View.VISIBLE else View.GONE
        startButton.visibility = if (setup) View.VISIBLE else View.GONE
        newGameButton.visibility = if (phase.isOver) View.VISIBLE else View.GONE
    }

    private fun caption(titleRes: Int, board: Board): String {
        val afloat = board.shipsAfloat
        return getString(
            R.string.board_caption,
            getString(titleRes),
            resources.getQuantityString(R.plurals.ships_afloat, afloat, afloat),
        )
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.main, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean =
        when (item.itemId) {
            R.id.menuNewGame -> {
                confirmNewGame()
                true
            }
            R.id.menuDifficulty -> {
                chooseDifficulty()
                true
            }
            R.id.menuLanguage -> {
                chooseLanguage()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }

    private fun show(builder: AlertDialog.Builder) {
        dialog?.dismiss()
        dialog = builder.show()
    }

    private fun confirmNewGame() {
        val battleInProgress =
            game.phase == GamePhase.PLAYER_TURN || game.phase == GamePhase.COMPUTER_TURN
        if (!battleInProgress) {
            startNewGame()
            return
        }
        show(
            AlertDialog.Builder(this)
                .setTitle(R.string.menu_new_game)
                .setMessage(R.string.confirm_new_game)
                .setPositiveButton(android.R.string.ok) { _, _ -> startNewGame() }
                .setNegativeButton(android.R.string.cancel, null),
        )
    }

    private fun chooseDifficulty() {
        val levels = Difficulty.entries
        val names = levels.map { getString(difficultyName(it)) }.toTypedArray()
        show(
            AlertDialog.Builder(this)
                .setTitle(R.string.menu_difficulty)
                .setSingleChoiceItems(names, levels.indexOf(settings.difficulty)) { choice, index ->
                    choice.dismiss()
                    if (levels[index] != settings.difficulty) {
                        settings.difficulty = levels[index]
                        Timber.i("Difficulty changed to %s", levels[index])
                        confirmNewGame()
                    }
                }
                .setNegativeButton(android.R.string.cancel, null),
        )
    }

    private fun difficultyName(difficulty: Difficulty): Int =
        when (difficulty) {
            Difficulty.EASY -> R.string.difficulty_easy
            Difficulty.NORMAL -> R.string.difficulty_normal
        }

    private fun chooseLanguage() {
        val tags = listOf(AppLanguage.SYSTEM) + AppLanguage.supportedTags(this)
        val names = tags.map { tag ->
            if (tag == AppLanguage.SYSTEM) {
                getString(R.string.language_system)
            } else {
                AppLanguage.displayName(tag)
            }
        }.toTypedArray()
        show(
            AlertDialog.Builder(this)
                .setTitle(R.string.menu_language)
                .setSingleChoiceItems(names, tags.indexOf(AppLanguage.current(this))) { choice, index ->
                    choice.dismiss()
                    if (tags[index] != AppLanguage.current(this)) {
                        AppLanguage.select(this, tags[index])
                    }
                }
                .setNegativeButton(android.R.string.cancel, null),
        )
    }

    private companion object {
        const val KEY_GAME = "game"
        const val COMPUTER_MOVE_DELAY_MS = 700L
    }
}

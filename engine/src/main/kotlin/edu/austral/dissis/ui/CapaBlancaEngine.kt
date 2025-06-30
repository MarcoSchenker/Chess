package edu.austral.dissis.ui

import edu.austral.dissis.common.board.Column
import edu.austral.dissis.common.board.Position
import edu.austral.dissis.common.board.Row
import edu.austral.dissis.checkers.classic.CheckersBoardFactory
import edu.austral.dissis.checkers.classic.CheckersRules
import edu.austral.dissis.common.game.Game
import edu.austral.dissis.common.game.result.FinishedGame
import edu.austral.dissis.common.game.result.NextMoveResult
import edu.austral.dissis.common.game.result.SameMoveResult
import edu.austral.dissis.common.moves.Movement
import edu.austral.dissis.chess.adapter.CapaBlancaGameAdapter
import edu.austral.dissis.chess.capablanca.CapaBlancaChessBoardFactory
import edu.austral.dissis.chess.capablanca.CapaBlancaChessRules
import edu.austral.dissis.chess.capablanca.CapaBlancaGameFactory
import edu.austral.dissis.chess.classic.ClassicChessRules
import edu.austral.dissis.common.types.PlayerColor as EnginePlayerColor
import edu.austral.dissis.chess.gui.*

class CapaBlancaEngine : GameEngine {    private val checkersRules = CheckersRules()
    private val capaBlancaBoardFactory = CapaBlancaChessBoardFactory()
    private val rules = CapaBlancaChessRules()
    private val classicChessRules = ClassicChessRules()
    private val gameFactory = CapaBlancaGameFactory(capaBlancaBoardFactory, rules, classicChessRules)
    private var game: Game = gameFactory.createGame()
    private val adapter = CapaBlancaGameAdapter() // Usar el adapter específico de checkers
    private var gameStates: MutableList<GameState> = mutableListOf()
    private var movementHistory: MutableList<Movement> = mutableListOf()
    private var currentStateIndex: Int = 0

    init {
        val pieces: List<ChessPiece> = adapter.convertPieces(game)
        val initialState = GameState(PlayerColor.WHITE, pieces)
        gameStates.add(initialState)
    }
    override fun applyMove(move: Move): MoveResult {
        val currentGameState = gameStates[currentStateIndex]
        val pieces = currentGameState.pieces

        val fromPiece = pieces.find { it.position == move.from }

        if (fromPiece == null) {
            return InvalidMove("No piece in (${move.from.row}, ${move.from.column})")
        }

        val from = Position(Column(move.from.column), Row(move.from.row))
        val to = Position(Column(move.to.column), Row(move.to.row))
        val movement = Movement(from, to, game.board)
        val result = game.move(movement)
        return when (result) {
            is NextMoveResult -> {
                game = result.newGameResult

                // Save the movement in history
                if (currentStateIndex < movementHistory.size) {
                    movementHistory = movementHistory.subList(0, currentStateIndex)
                }
                movementHistory.add(movement)

                // Get the current player from the game instead of alternating
                val turnColor = when (game.turn.currentColorTurn()) {
                    EnginePlayerColor.WHITE -> PlayerColor.WHITE
                    else -> PlayerColor.BLACK
                }

                val newPieces = adapter.convertPieces(game)
                val newGameState = GameState(turnColor, newPieces)

                if (currentStateIndex < gameStates.size - 1) {
                    gameStates = gameStates.subList(0, currentStateIndex + 1)
                }

                gameStates.add(newGameState)
                currentStateIndex++

                getNewGameState()
            }
            is FinishedGame -> {
                val winner = if (result.winner == EnginePlayerColor.WHITE) PlayerColor.WHITE else PlayerColor.BLACK
                GameOver(winner)
            }
            is SameMoveResult -> {
                InvalidMove(result.error)
            }
            else -> InvalidMove("Unknown error occurred")
        }
    }
    override fun init(): InitialState {
        return InitialState(
            BoardSize(10, 8),
            adapter.convertPieces(game),
            PlayerColor.WHITE
        )
    }

    override fun redo(): NewGameState {
        if (currentStateIndex >= gameStates.size - 1) {
            return getNewGameState()
        }

        currentStateIndex++
        recreateGameToCurrentState()
        return getNewGameState()
    }

    override fun undo(): NewGameState {
        if (currentStateIndex <= 0) {
            return getNewGameState()
        }

        currentStateIndex--
        recreateGameToCurrentState()
        return getNewGameState()
    }
    private fun recreateGameToCurrentState() {
        game = gameFactory.createGame()

        for (i in 0 until currentStateIndex) {
            if (i < movementHistory.size) {
                val movement = movementHistory[i]
                val result = game.move(movement)
                when (result) {
                    is NextMoveResult -> game = result.newGameResult
                    is SameMoveResult -> {
                        // SameMoveResult indicates an error - stop recreation
                        break
                    }
                    else -> break
                }
            }
        }
    }

    fun getBoard(): NewGameState {
        return getNewGameState()
    }

    private fun getNewGameState(): NewGameState {
        val currentGameState = gameStates[currentStateIndex]
        return NewGameState(
            currentGameState.pieces,
            currentGameState.currentPlayer,
            getUndoState()
        )
    }

    private fun getUndoState(): UndoState {
        val canUndo = currentStateIndex > 0
        val canRedo = currentStateIndex < gameStates.size - 1
        return UndoState(canUndo, canRedo)
    }
}

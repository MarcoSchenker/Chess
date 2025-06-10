package edu.austral.dissis.chess.ui

import edu.austral.dissis.chess.common.board.Column
import edu.austral.dissis.chess.common.board.Position
import edu.austral.dissis.chess.common.board.Row
import edu.austral.dissis.chess.checkers.classic.CheckersBoardFactory
import edu.austral.dissis.chess.checkers.classic.CheckersRules
import edu.austral.dissis.chess.checkers.classic.CheckersGameFactory
import edu.austral.dissis.chess.common.game.Game
import edu.austral.dissis.chess.common.game.result.FinishedGame
import edu.austral.dissis.chess.common.game.result.NextMoveResult
import edu.austral.dissis.chess.common.game.result.SameMoveResult
import edu.austral.dissis.chess.common.moves.Movement
import edu.austral.dissis.chess.checkers.adapter.CheckersGameAdapter
import edu.austral.dissis.chess.common.types.PlayerColor as EnginePlayerColor
import edu.austral.dissis.chess.gui.*

class ClassicCheckersEngine : GameEngine {    private val checkersRules = CheckersRules()
    private val checkersBoardFactory = CheckersBoardFactory()
    private val gameFactory = CheckersGameFactory(checkersBoardFactory, checkersRules)
    private var game: Game = gameFactory.createGame()
    private val checkersAdapter = CheckersGameAdapter() // Usar el adapter específico de checkers
    private var gameStates: MutableList<GameState> = mutableListOf()
    private var movementHistory: MutableList<Movement> = mutableListOf()
    private var currentStateIndex: Int = 0

    init {
        val pieces: List<ChessPiece> = checkersAdapter.convertPieces(game)
        val initialState = GameState(PlayerColor.WHITE, pieces)
        gameStates.add(initialState)
    }    override fun applyMove(move: Move): MoveResult {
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
                val newCurrentPlayer = if (currentGameState.currentPlayer == PlayerColor.WHITE) PlayerColor.BLACK else PlayerColor.WHITE
                val newPieces = checkersAdapter.convertPieces(game)

                val newGameState = GameState(newCurrentPlayer, newPieces)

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
            }            is SameMoveResult -> {
                // SameMoveResult indicates an error - return InvalidMove
                InvalidMove(result.error)
            }
            else -> InvalidMove("Unknown error occurred")
        }
    }    override fun init(): InitialState {
        return InitialState(
            BoardSize(8, 8),
            checkersAdapter.convertPieces(game),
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
    }    private fun recreateGameToCurrentState() {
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

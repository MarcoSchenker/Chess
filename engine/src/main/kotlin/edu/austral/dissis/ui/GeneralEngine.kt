package edu.austral.dissis.ui

import edu.austral.dissis.common.board.Column
import edu.austral.dissis.common.board.Position
import edu.austral.dissis.common.board.Row
import edu.austral.dissis.common.game.Game
import edu.austral.dissis.common.game.result.FinishedGame
import edu.austral.dissis.common.game.result.NextMoveResult
import edu.austral.dissis.common.game.result.SameMoveResult
import edu.austral.dissis.common.moves.Movement
import edu.austral.dissis.chess.adapter.ChessGameAdapter
import edu.austral.dissis.chess.gui.*
import edu.austral.dissis.common.factory.GameFactory
import edu.austral.dissis.common.types.PlayerColor as EnginePlayerColor

class GeneralEngine(private val gameFactory: GameFactory) : GameEngine {
    private var game: Game = gameFactory.createGame()
    private val gameAdapter = ChessGameAdapter()
    private var gameStates: MutableList<GameState> = mutableListOf()
    private var movementHistory: MutableList<Movement> = mutableListOf()
    private var currentStateIndex: Int = 0

    init {
        val pieces: List<ChessPiece> = gameAdapter.convertPieces(game)
        val initialState = GameState(PlayerColor.WHITE, pieces)
        gameStates.add(initialState)
    }

    override fun applyMove(move: Move): MoveResult {
        val currentGameState = gameStates[currentStateIndex]
        val currentPlayer = currentGameState.currentPlayer
        val pieces = currentGameState.pieces

        val fromPiece = pieces.find { it.position == move.from }
        val toPiece = pieces.find { it.position == move.to }

        if (fromPiece == null) {
            return InvalidMove("No piece in (${move.from.row}, ${move.from.column})")
        } else if (fromPiece.color != currentPlayer) {
            return InvalidMove("Piece does not belong to current player")
        } else if (toPiece != null && toPiece.color == currentPlayer) {
            return InvalidMove("There is a piece in (${move.to.row}, ${move.to.column})")
        }

        val from = Position(Column(move.from.column), Row(move.from.row))
        val to = Position(Column(move.to.column), Row(move.to.row))
        val movement = Movement(from, to, game.board)

        val result = game.move(movement)
        return when (result) {
            is NextMoveResult -> {
                game = result.newGameResult

                if (currentStateIndex < movementHistory.size) {
                    movementHistory = movementHistory.subList(0, currentStateIndex)
                }
                movementHistory.add(movement)

                val newCurrentPlayer = if (currentPlayer == PlayerColor.WHITE) PlayerColor.BLACK else PlayerColor.WHITE
                val newPieces = gameAdapter.convertPieces(game)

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
            }
            is SameMoveResult -> InvalidMove(result.error)
            else -> InvalidMove("Unknown error occurred")
        }
    }

    override fun init(): InitialState {
        return InitialState(
            BoardSize(8, 8),
            gameAdapter.convertPieces(game),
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
                if (result is NextMoveResult) {
                    game = result.newGameResult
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

    // Method for testing to initialize with a custom board
    fun initializeWithCustomGame(customGame: Game) {
        game = customGame
        gameStates.clear()
        movementHistory.clear()
        currentStateIndex = 0

        val pieces: List<ChessPiece> = gameAdapter.convertPieces(game)
        val initialState = GameState(PlayerColor.WHITE, pieces)
        gameStates.add(initialState)
    }
}
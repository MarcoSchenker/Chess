package edu.austral.dissis.ui

import edu.austral.dissis.common.board.Column
import edu.austral.dissis.common.board.Position
import edu.austral.dissis.common.board.Row
import edu.austral.dissis.chess.classic.ClassicChessBoardFactory
import edu.austral.dissis.chess.classic.ClassicChessRules
import edu.austral.dissis.chess.classic.ClassicGameFactory
import edu.austral.dissis.common.game.Game
import edu.austral.dissis.common.game.result.FinishedGame
import edu.austral.dissis.common.game.result.NextMoveResult
import edu.austral.dissis.common.game.result.SameMoveResult
import edu.austral.dissis.common.moves.Movement
import edu.austral.dissis.chess.adapter.ChessGameAdapter
import edu.austral.dissis.common.types.PlayerColor as EnginePlayerColor
import edu.austral.dissis.chess.gui.*

class ClassicChessEngine : GameEngine {
    private val classicChessRules = edu.austral.dissis.chess.classic.ClassicChessRules()
    private val classicChessBoardFactory = edu.austral.dissis.chess.classic.ClassicChessBoardFactory()
    private val gameFactory =
        edu.austral.dissis.chess.classic.ClassicGameFactory(classicChessBoardFactory, classicChessRules)
    private var game: Game = gameFactory.createGame()
    private val chessGameAdapter = edu.austral.dissis.chess.adapter.ChessGameAdapter()
    private var gameStates: MutableList<GameState> = mutableListOf()
    private var movementHistory: MutableList<Movement> = mutableListOf()
    // No uso el historial de game porque este me gusarda los movimientos en orden cronologico
    private var currentStateIndex: Int = 0

    init {
        val pieces: List<ChessPiece> = chessGameAdapter.convertPieces(game)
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

                // Guardar el movimiento en el historial
                if (currentStateIndex < movementHistory.size) {
                    // Si estamos en el medio de la historia, borramos los movimientos posteriores
                    movementHistory = movementHistory.subList(0, currentStateIndex)
                }
                movementHistory.add(movement)

                val newCurrentPlayer = if (currentPlayer == PlayerColor.WHITE) PlayerColor.BLACK else PlayerColor.WHITE
                val newPieces = chessGameAdapter.convertPieces(game)

                // Crear nuevo estado
                val newGameState = GameState(newCurrentPlayer, newPieces)

                // Si estamos en el medio de la historia (hicimos undo antes), 
                // borramos todos los estados posteriores
                if (currentStateIndex < gameStates.size - 1) {
                    gameStates = gameStates.subList(0, currentStateIndex + 1)
                }

                // Agregar el nuevo estado y mover el puntero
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
    }override fun init(): InitialState {        return InitialState(
        BoardSize(8, 8),
        chessGameAdapter.convertPieces(game),
        PlayerColor.WHITE
    )
    }    override fun redo(): NewGameState {
        // Verificar si podemos hacer redo (no estamos en el último estado)
        if (currentStateIndex >= gameStates.size - 1) {
            return getNewGameState()
        }

        // Mover el puntero hacia adelante
        currentStateIndex++

        // Importante: Recrear el Game engine para que coincida con el estado actual
        recreateGameToCurrentState()

        return getNewGameState()
    }

    override fun undo(): NewGameState {
        // Verificar si podemos hacer undo (no estamos en el primer estado)
        if (currentStateIndex <= 0) {
            return getNewGameState()
        }

        // Mover el puntero hacia atrás
        currentStateIndex--

        // Importante: Recrear el Game engine para que coincida con el estado actual
        recreateGameToCurrentState()

        return getNewGameState()
    }    private fun recreateGameToCurrentState() {
        // Recrear el game engine desde el inicio
        game = gameFactory.createGame()

        // Aplicar todos los movimientos hasta el índice actual
        // Usamos la lista simple de movimientos para mantener el orden cronológico
        for (i in 0 until currentStateIndex) {
            if (i < movementHistory.size) {
                val movement = movementHistory[i]
                val result = game.move(movement)
                if (result is NextMoveResult) {
                    game = result.newGameResult
                }
                // Si hay error, parar la recreación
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
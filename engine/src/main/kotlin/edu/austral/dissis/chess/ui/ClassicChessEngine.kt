package edu.austral.dissis.chess.ui

import edu.austral.dissis.chess.engine.board.Column
import edu.austral.dissis.chess.engine.board.Position
import edu.austral.dissis.chess.engine.board.Row
import edu.austral.dissis.chess.engine.classic.ClassicChessBoardFactory
import edu.austral.dissis.chess.engine.classic.ClassicChessRules
import edu.austral.dissis.chess.engine.classic.ClassicGameFactory
import edu.austral.dissis.chess.engine.game.Game
import edu.austral.dissis.chess.engine.game.result.FinishedGame
import edu.austral.dissis.chess.engine.game.result.NextMoveResult
import edu.austral.dissis.chess.engine.game.result.SameMoveResult
import edu.austral.dissis.chess.engine.moves.Movement
import edu.austral.dissis.chess.engine.types.PlayerColor as EnginePlayerColor
import edu.austral.dissis.chess.gui.*

class ClassicChessEngine : GameEngine {
    private val classicChessRules = ClassicChessRules()
    private val classicChessBoardFactory = ClassicChessBoardFactory()
    private val gameFactory = ClassicGameFactory(classicChessBoardFactory, classicChessRules)
    private var game: Game = gameFactory.createGame()

    private var gameState: GameState
    private var pastStates: List<GameState> = emptyList()
    private var undoneStates: List<GameState> = emptyList()

    init {
        val pieces = getChessPiecesFromGame()
        gameState = GameState(PlayerColor.WHITE, pieces)
    }

    override fun applyMove(move: Move): MoveResult {
        val currentPlayer = gameState.currentPlayer
        val pieces = gameState.pieces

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

                val newCurrentPlayer = if (currentPlayer == PlayerColor.WHITE) PlayerColor.BLACK else PlayerColor.WHITE
                val newPieces = getChessPiecesFromGame()


                pastStates = pastStates + gameState
                undoneStates = emptyList()
                gameState = GameState(newCurrentPlayer, newPieces)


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
            getChessPiecesFromGame(),
            PlayerColor.WHITE
        )
    }

    override fun redo(): NewGameState {
        if (undoneStates.isEmpty()) {
            return getNewGameState()
        }

        val nextState = undoneStates.last()
        undoneStates = undoneStates.dropLast(1)
        pastStates = pastStates + gameState
        gameState = nextState

        return getNewGameState()
    }

    override fun undo(): NewGameState {
        if (pastStates.isEmpty()) {
            return getNewGameState()
        }

        val lastState = pastStates.last()
        pastStates = pastStates.dropLast(1)
        undoneStates = undoneStates + gameState
        gameState = lastState

        return getNewGameState()
    }

    private fun getNewGameState(): NewGameState {
        return NewGameState(
            gameState.pieces,
            gameState.currentPlayer,
            getUndoState()
        )
    }

    private fun getUndoState(): UndoState {
        return UndoState(pastStates.isNotEmpty(), undoneStates.isNotEmpty())
    }

    private fun getChessPiecesFromGame(): List<ChessPiece> {
        val pieces = mutableListOf<ChessPiece>()

        game.board.getAllOccupiedPositions().forEach { position ->
            val piece = game.board.getPieceAt(position)
            if (piece != null) {
                val pieceType = piece.type.toString().lowercase()
                val pieceColor = if (piece.color == EnginePlayerColor.WHITE) PlayerColor.WHITE else PlayerColor.BLACK

                val uniqueId = "${pieceColor.toString().lowercase()}_${pieceType}_${position.col.value}_${position.row.value}"
                val uiPosition = Position(position.row.value, position.col.value)

                pieces.add(ChessPiece(uniqueId, pieceColor, uiPosition, pieceType))
            }
        }

        return pieces
    }
}
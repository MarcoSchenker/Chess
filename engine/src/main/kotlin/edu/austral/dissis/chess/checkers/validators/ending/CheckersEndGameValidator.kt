package edu.austral.dissis.chess.checkers.validators.ending

import edu.austral.dissis.chess.common.board.Column
import edu.austral.dissis.chess.common.board.Piece
import edu.austral.dissis.chess.common.board.Position
import edu.austral.dissis.chess.common.board.Row
import edu.austral.dissis.chess.common.game.Game
import edu.austral.dissis.chess.common.game.result.FinishedGame
import edu.austral.dissis.chess.common.game.result.GameResult
import edu.austral.dissis.chess.common.game.result.NextMoveResult
import edu.austral.dissis.chess.common.moves.Movement
import edu.austral.dissis.chess.common.types.PlayerColor
import edu.austral.dissis.chess.common.validators.ending.EndGameValidator
import edu.austral.dissis.chess.checkers.types.CheckersPieceName

class CheckersEndGameValidator : EndGameValidator {
    override fun validate(movement: Movement, game: Game): GameResult {
        val board = game.board

        // Chequear si un color ha ganado por captura de todas las piezas del oponente
        if (board.getBlackPieces().isEmpty()) return FinishedGame(PlayerColor.WHITE)
        if (board.getWhitePieces().isEmpty()) return FinishedGame(PlayerColor.BLACK)

        // Check si el jugador actual no tiene movimientos válidos
        val currentPlayer = game.turn.currentColorTurn()
        val currentPlayerPieces = board.pieces.values.filter { it.color == currentPlayer }

        // Check si el jugador actual tiene piezas y si tiene movimientos válidos
        val hasValidMoves = currentPlayerPieces.any { piece ->
            val piecePosition = board.pieces.entries.find { it.value == piece }?.key
            piecePosition?.let { pos ->
                hasValidMovesForPiece(game, piece, pos)
            } ?: false
        }

        if (!hasValidMoves) {
            return FinishedGame(game.turn.oppositeColor())
        }
        return NextMoveResult(game)
    }

    private fun hasValidMovesForPiece(game: Game, piece: Piece, position: Position): Boolean {
        // Check all possible diagonal directions for movement
        val directions = if (piece.type == CheckersPieceName.KING) {
            // Kings se mueven en todas las direcciones diagonales
            listOf(Pair(1, 1), Pair(1, -1), Pair(-1, 1), Pair(-1, -1))
        } else {
            // MAN pieces se mueve solo hacia adelante
            when (piece.color) {
                PlayerColor.WHITE -> listOf(Pair(-1, 1), Pair(-1, -1))
                PlayerColor.BLACK -> listOf(Pair(1, 1), Pair(1, -1))
            }
        }

        for ((rowDir, colDir) in directions) {
            // Chequeo de movimiento simple (move)
            val newCol = position.col.value + colDir
            val newRow = position.row.value + rowDir

            if (isValidPosition(game, newCol, newRow)) {
                val newPos = Position(Column(newCol), Row(newRow))
                if (game.board.getPieceAt(newPos) == null) {
                    return true  // Hay una casilla vacía para moverse
                }
            }

            // Chequeo de salto (jump)
            val jumpCol = position.col.value + (colDir * 2)
            val jumpRow = position.row.value + (rowDir * 2)

            if (isValidPosition(game, jumpCol, jumpRow)) {
                val midPos = Position(
                    Column(position.col.value + colDir),
                    Row(position.row.value + rowDir)
                )
                val jumpPos = Position(Column(jumpCol), Row(jumpRow))

                val midPiece = game.board.getPieceAt(midPos)
                val jumpSquare = game.board.getPieceAt(jumpPos)

                if (midPiece != null && midPiece.color != piece.color && jumpSquare == null) {
                    return true  // Found a valid jump
                }
            }
        }

        return false  // No valid moves found for this piece
    }

    private fun isValidPosition(game: Game, col: Int, row: Int): Boolean {
        return col in 1..game.board.columns.value && row in 1..game.board.rows.value
    }
}
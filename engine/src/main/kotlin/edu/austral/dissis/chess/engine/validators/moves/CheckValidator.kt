package edu.austral.dissis.chess.engine.validators.moves

import edu.austral.dissis.chess.engine.board.Board
import edu.austral.dissis.chess.engine.board.Piece
import edu.austral.dissis.chess.engine.board.Position
import edu.austral.dissis.chess.engine.game.Game
import edu.austral.dissis.chess.engine.moves.Movement
import edu.austral.dissis.chess.engine.result.Failure
import edu.austral.dissis.chess.engine.result.Result
import edu.austral.dissis.chess.engine.result.Valid
import edu.austral.dissis.chess.engine.types.PieceName
import edu.austral.dissis.chess.engine.types.PlayerColor
import edu.austral.dissis.chess.engine.validators.Validator

class CheckValidator : Validator {
    override fun validate(movement: Movement, game: Game): Result {
        return if (isInCheck(movement, game)) {
            Failure("It's in check!") // because it will be in check if it moves
        } else {
            Valid()
        }
    }

    private fun isInCheck(movement: Movement, game: Game): Boolean {
        val board = movement.board
        val piece = board.getPieceAt(movement.from) ?: return false
        val pieceColor = piece.color
        // Make the movement and validate for check
        val newBoard = board.setPieceAt(movement, piece)
        return isCheck(newBoard, pieceColor, game)
    }

    fun isCheck(board: Board, color: PlayerColor, game: Game): Boolean {
        val kingPosition = getKingPosition(board, color) ?: return false
        val enemyPieces = getAllPiecesOfColor(board, oppositeColor(color))

        for ((position, enemyPiece) in enemyPieces) {
            if (isAttackingKing(board, position, enemyPiece, kingPosition, game)) {
                return true
            }
        }
        return false
    }

    private fun isAttackingKing(board: Board, from: Position, enemyPiece: Piece, kingPosition: Position, game: Game): Boolean {
        val movement = Movement(from, kingPosition, board)
        val rules = game.pieceMovementsValidators[enemyPiece] ?: return false
        val result = rules.validate(movement, game)
        return result is Valid
    }

    private fun getKingPosition(board: Board, color: PlayerColor): Position? {
        for (position in board.getAllOccupiedPositions()) {
            val piece = board.getPieceAt(position)
            if (piece != null && piece.color == color && piece.type == PieceName.KING) {
                return position
            }
        }
        return null
    }

    private fun getAllPiecesOfColor(board: Board, color: PlayerColor): Map<Position, Piece> {
        val pieces = mutableMapOf<Position, Piece>()
        for (position in board.getAllOccupiedPositions()) {
            val piece = board.getPieceAt(position)
            if (piece != null && piece.color == color) {
                pieces[position] = piece
            }
        }
        return pieces
    }

    private fun oppositeColor(color: PlayerColor): PlayerColor {
        return if (color == PlayerColor.WHITE) PlayerColor.BLACK else PlayerColor.WHITE
    }
}
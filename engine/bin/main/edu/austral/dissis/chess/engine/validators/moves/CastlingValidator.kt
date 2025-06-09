package edu.austral.dissis.chess.engine.validators.moves

import edu.austral.dissis.chess.engine.board.Column
import edu.austral.dissis.chess.engine.board.Position
import edu.austral.dissis.chess.engine.game.Game
import edu.austral.dissis.chess.engine.moves.Movement
import edu.austral.dissis.chess.engine.result.Failure
import edu.austral.dissis.chess.engine.result.Result
import edu.austral.dissis.chess.engine.result.Valid
import edu.austral.dissis.chess.engine.types.PieceName
import edu.austral.dissis.chess.engine.validators.Validator

class CastlingValidator : Validator {
    override fun validate(movement: Movement, game: Game): Result {
        val board = movement.board
        val fromPiece = board.getPieceAt(movement.from) ?: return Failure("No piece at starting position")

        // Check if it's a king
        if (fromPiece.type != PieceName.KING) {
            return Failure("Castling can only be performed with a king")        }

        // Check if king has moved
        if (game.moveHistory.hasPieceMoved(fromPiece.id)) {
            return Failure("King has already moved")
        }

        // Check horizontal move and row stay the same
        if (movement.from.row != movement.to.row) {
            return Failure("Castling must be horizontal")
        }

        // Check if it's a 2-square horizontal move
        val colDiff = Math.abs(movement.to.col.value - movement.from.col.value)
        if (colDiff != 2) {
            return Failure("Castling requires king to move 2 squares horizontally")
        }

        // Determine if it's kingside or queenside castling
        val isKingSide = movement.to.col.value > movement.from.col.value
        val rookCol = if (isKingSide) 8 else 1
        val rookPos = Position(Column(rookCol), movement.from.row)

        // Check if there's a rook in the corner
        val rookPiece = board.getPieceAt(rookPos)
        if (rookPiece == null || rookPiece.type != PieceName.ROOK) {
            return Failure("No rook found for castling")
        }        // Check if rook has moved
        if (game.moveHistory.hasPieceMoved(rookPiece.id)) {
            return Failure("Rook has already moved")
        }

        // Check if path between king and rook is clear
        val direction = if (isKingSide) 1 else -1
        var col = movement.from.col.value + direction

        while (col != rookCol) {
            val pos = Position(Column(col), movement.from.row)
            if (board.getPieceAt(pos) != null) {
                return Failure("Path between king and rook is not clear")
            }
            col += direction
        }

        return Valid()
    }
}
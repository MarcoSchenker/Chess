package edu.austral.dissis.chess.engine.validators.moves

import edu.austral.dissis.chess.common.board.Position
import edu.austral.dissis.chess.common.game.Game
import edu.austral.dissis.chess.common.moves.Movement
import edu.austral.dissis.chess.common.result.Failure
import edu.austral.dissis.chess.common.result.Result
import edu.austral.dissis.chess.common.result.Valid
import edu.austral.dissis.chess.engine.types.PieceName
import edu.austral.dissis.chess.common.validators.Validator
import kotlin.math.abs

class EnPassantValidator : Validator {
    override fun validate(movement: Movement, game: Game): Result {
        val fromPiece = game.board.getPieceAt(movement.from) ?: return Failure("No piece at source position")

        // Only pawns can perform en passant
        if (fromPiece.type != PieceName.PAWN) return Failure("Only pawns can perform en passant")

        // Must be a diagonal move of one square
        if (abs(movement.to.col.value - movement.from.col.value) != 1 ||
            abs(movement.to.row.value - movement.from.row.value) != 1) {
            return Failure("En passant must be a diagonal move of one square")
        }

        // Destination must be empty for en passant
        if (game.board.getPieceAt(movement.to) != null) return Failure("Destination square must be empty for en passant")

        // Check if there's an opponent pawn beside that just moved 2 squares
        val enPassantPosition = Position(movement.to.col, movement.from.row)
        val adjacentPiece = game.board.getPieceAt(enPassantPosition) ?: return Failure("No piece to capture with en passant")

        // The piece must be a pawn of the opposite color
        if (adjacentPiece.type != PieceName.PAWN || adjacentPiece.color == fromPiece.color) {
            return Failure("Adjacent piece must be an opponent's pawn")        }        // The pawn must have just moved (in the immediately previous turn) and it must be a 2-square move
        if (!game.moveHistory.wasLastMoveTwoSquarePawnMove(adjacentPiece.id)) return Failure("En passant only works if the pawn just moved 2 squares")
        if (!game.moveHistory.wasLastMoveInGame(adjacentPiece.id)) return Failure("En passant must be done immediately after the pawn's 2-square move")

        return Valid()
    }
}
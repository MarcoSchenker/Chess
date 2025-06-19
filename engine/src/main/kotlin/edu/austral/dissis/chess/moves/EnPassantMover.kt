package edu.austral.dissis.chess.moves

import edu.austral.dissis.common.board.Position
import edu.austral.dissis.common.game.Game
import edu.austral.dissis.common.moves.Movement
import edu.austral.dissis.common.moves.Mover
import edu.austral.dissis.chess.types.PieceName

class EnPassantMover : Mover {    override fun canExecuteMove(game: Game, movement: Movement): Boolean {
        val fromPiece = game.board.getPieceAt(movement.from) ?: return false
        if (fromPiece.type != PieceName.PAWN) return false

        // Check if this is a diagonal move to an empty square
        val isDiagonalMove = movement.to.col.value != movement.from.col.value
        val targetEmpty = game.board.getPieceAt(movement.to) == null
        if (!isDiagonalMove || !targetEmpty) return false

        // Check if there's a pawn to capture via en passant
        val capturedPawnPosition = Position(movement.to.col, movement.from.row)
        val capturedPawn = game.board.getPieceAt(capturedPawnPosition) ?: return false

        return capturedPawn.type == PieceName.PAWN &&
                capturedPawn.color != fromPiece.color &&
                game.moveHistory.getMoveCount(capturedPawn.id) == 1 &&
                game.moveHistory.wasLastMoveTwoSquarePawnMove(capturedPawn.id)
    }    override fun move(game: Game, movement: Movement): Game {
        // Get position of the pawn to be captured
        val capturedPawnPosition = Position(movement.to.col, movement.from.row)
        val movingPiece = game.board.getPieceAt(movement.from) ?: error("No moving piece found")

        val newMoveHistory = game.moveHistory.copy()
        newMoveHistory.addMove(movingPiece.id, movement)

        // Remove the captured pawn
        val boardWithoutCapturedPawn = game.board.removePiece(capturedPawnPosition)

        // Then move the capturing pawn
        val newBoard = boardWithoutCapturedPawn.move(movement)

        return game.copy(newBoard, game.switchTurn(), game.newPiecesValidatorMap(newBoard, movement), newMoveHistory)
    }
}
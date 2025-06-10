package edu.austral.dissis.chess.checkers.moves

import edu.austral.dissis.chess.common.game.Game
import edu.austral.dissis.chess.common.moves.Movement
import edu.austral.dissis.chess.common.moves.Mover
import edu.austral.dissis.chess.checkers.types.CheckersPieceName
import edu.austral.dissis.chess.common.types.PlayerColor

class CheckersPromotionMover : Mover {
    override fun canExecuteMove(game: Game, movement: Movement): Boolean {
        val movingPiece = game.board.getPieceAt(movement.from) ?: return false
        
        // Only promote MAN pieces
        if (movingPiece.type != CheckersPieceName.MAN) {
            return false
        }
        
        // Check if the piece reaches the opposite end of the board
        val targetRow = movement.to.row.value
        
        return when (movingPiece.color) {
            PlayerColor.WHITE -> targetRow == 1 // White reaches the top
            PlayerColor.BLACK -> targetRow == 8 // Black reaches the bottom
        }
    }
      override fun move(game: Game, movement: Movement): Game {
        val movingPiece = game.board.getPieceAt(movement.from) ?: error("No moving piece found")
        
        val newMoveHistory = game.moveHistory.copy()
        newMoveHistory.addMove(movingPiece.id, movement)
        
        // Create a new piece (KING) with the same color and original piece ID
        val promotedPiece = edu.austral.dissis.chess.common.board.Piece(
            movingPiece.color,
            CheckersPieceName.KING,
            movingPiece.id // Keep the same ID to maintain piece identity
        )
        
        // Move the piece to destination, then replace it with the promoted piece
        val boardAfterMove = game.board.move(movement)
        val boardWithPromotion = boardAfterMove.removePiece(movement.to).addPiece(movement.to, promotedPiece)
        
        return game.copy(
            boardWithPromotion,
            game.switchTurn(),
            game.newPiecesValidatorMap(boardWithPromotion, movement),
            newMoveHistory
        )
    }
}

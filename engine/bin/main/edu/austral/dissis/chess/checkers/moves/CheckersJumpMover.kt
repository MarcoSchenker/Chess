package edu.austral.dissis.chess.checkers.moves

import edu.austral.dissis.chess.common.board.Position
import edu.austral.dissis.chess.common.game.Game
import edu.austral.dissis.chess.common.moves.Movement
import edu.austral.dissis.chess.common.moves.Mover
import edu.austral.dissis.chess.checkers.types.CheckersPieceName

class CheckersJumpMover : Mover {
    override fun canExecuteMove(game: Game, movement: Movement): Boolean {
        val movingPiece = game.board.getPieceAt(movement.from) ?: return false
        
        // Only handle jumps (2-step diagonal moves)
        val colDiff = movement.to.col.value - movement.from.col.value
        val rowDiff = movement.to.row.value - movement.from.row.value
        
        if (kotlin.math.abs(colDiff) != 2 || kotlin.math.abs(rowDiff) != 2) {
            return false
        }
        
        // Verify target is empty
        if (game.board.getPieceAt(movement.to) != null) {
            return false
        }
        
        // Find the middle position (the piece being jumped over)
        val middleCol = movement.from.col.value + colDiff / 2
        val middleRow = movement.from.row.value + rowDiff / 2
        val middlePosition = Position(
            edu.austral.dissis.chess.common.board.Column(middleCol),
            edu.austral.dissis.chess.common.board.Row(middleRow)
        )
        
        val jumpedPiece = game.board.getPieceAt(middlePosition) ?: return false
        
        // Verify the jumped piece is of opposite color
        return jumpedPiece.color != movingPiece.color
    }
    
    override fun move(game: Game, movement: Movement): Game {
        val movingPiece = game.board.getPieceAt(movement.from) ?: error("No moving piece found")
        
        // Find the middle position (the piece being jumped over)
        val colDiff = movement.to.col.value - movement.from.col.value
        val rowDiff = movement.to.row.value - movement.from.row.value
        val middleCol = movement.from.col.value + colDiff / 2
        val middleRow = movement.from.row.value + rowDiff / 2
        val middlePosition = Position(
            edu.austral.dissis.chess.common.board.Column(middleCol),
            edu.austral.dissis.chess.common.board.Row(middleRow)
        )
        
        val newMoveHistory = game.moveHistory.copy()
        newMoveHistory.addMove(movingPiece.id, movement)
        
        // Move the piece
        val newBoard = game.board.move(movement)
        
        // Remove the jumped piece
        val boardWithoutJumpedPiece = newBoard.removePiece(middlePosition)
        
        return game.copy(
            boardWithoutJumpedPiece, 
            game.switchTurn(), 
            game.newPiecesValidatorMap(boardWithoutJumpedPiece, movement), 
            newMoveHistory
        )
    }
}

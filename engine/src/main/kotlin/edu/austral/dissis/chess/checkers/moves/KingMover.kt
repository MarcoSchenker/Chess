package edu.austral.dissis.chess.checkers.moves

import edu.austral.dissis.chess.common.board.Position
import edu.austral.dissis.chess.common.game.Game
import edu.austral.dissis.chess.common.moves.Movement
import edu.austral.dissis.chess.common.moves.Mover
import edu.austral.dissis.chess.checkers.types.CheckersPieceName

class KingMover : Mover {
    override fun canExecuteMove(game: Game, movement: Movement): Boolean {
        val movingPiece = game.board.getPieceAt(movement.from) ?: return false
        
        // Only handle KING pieces
        if (movingPiece.type != CheckersPieceName.KING) {
            return false
        }
        
        // Check if target square is empty
        if (game.board.getPieceAt(movement.to) != null) {
            return false
        }
        
        val colDiff = movement.to.col.value - movement.from.col.value
        val rowDiff = movement.to.row.value - movement.from.row.value
        
        // Must be diagonal
        if (kotlin.math.abs(colDiff) != kotlin.math.abs(rowDiff)) {
            return false
        }
        
        val distance = kotlin.math.abs(colDiff)
        
        // For normal moves (not jumps), check that path is clear
        if (distance > 1) {
            val colStep = if (colDiff > 0) 1 else -1
            val rowStep = if (rowDiff > 0) 1 else -1
            
            // Check if path is clear (no pieces in between)
            for (i in 1 until distance) {
                val checkCol = movement.from.col.value + (i * colStep)
                val checkRow = movement.from.row.value + (i * rowStep)
                val checkPosition = Position(
                    edu.austral.dissis.chess.common.board.Column(checkCol),
                    edu.austral.dissis.chess.common.board.Row(checkRow)
                )
                
                if (game.board.getPieceAt(checkPosition) != null) {
                    return false // Path blocked
                }
            }
        }
        
        return true
    }
    
    override fun move(game: Game, movement: Movement): Game {
        val movingPiece = game.board.getPieceAt(movement.from) ?: error("No moving piece found")
        
        val newMoveHistory = game.moveHistory.copy()
        newMoveHistory.addMove(movingPiece.id, movement)
        
        val newBoard = game.board.move(movement)
        
        return game.copy(
            newBoard,
            game.switchTurn(),
            game.newPiecesValidatorMap(newBoard, movement),
            newMoveHistory
        )
    }
}

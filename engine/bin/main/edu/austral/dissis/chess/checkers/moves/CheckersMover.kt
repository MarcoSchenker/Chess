package edu.austral.dissis.chess.checkers.moves

import edu.austral.dissis.chess.common.game.Game
import edu.austral.dissis.chess.common.moves.Movement
import edu.austral.dissis.chess.common.moves.Mover

class CheckersMover : Mover {
    override fun canExecuteMove(game: Game, movement: Movement): Boolean {
        // This is a basic mover that handles normal moves (not jumps or promotions)
        val movingPiece = game.board.getPieceAt(movement.from) ?: return false
        
        // Check if target square is empty
        if (game.board.getPieceAt(movement.to) != null) {
            return false
        }
        
        // Check if it's a simple diagonal move (1 step)
        val colDiff = kotlin.math.abs(movement.to.col.value - movement.from.col.value)
        val rowDiff = kotlin.math.abs(movement.to.row.value - movement.from.row.value)
        
        return colDiff == 1 && rowDiff == 1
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

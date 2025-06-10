package edu.austral.dissis.chess.checkers.moves

import edu.austral.dissis.chess.common.board.Position
import edu.austral.dissis.chess.common.game.Game
import edu.austral.dissis.chess.common.moves.Movement
import edu.austral.dissis.chess.common.moves.Mover
import edu.austral.dissis.chess.checkers.types.CheckersPieceName

class KingJumpMover : Mover {
    override fun canExecuteMove(game: Game, movement: Movement): Boolean {
        val movingPiece = game.board.getPieceAt(movement.from) ?: return false
        
        // Only handle KING pieces
        if (movingPiece.type != CheckersPieceName.KING) {
            return false
        }
        
        val colDiff = movement.to.col.value - movement.from.col.value
        val rowDiff = movement.to.row.value - movement.from.row.value
        
        // Must be diagonal with distance >= 2
        if (kotlin.math.abs(colDiff) != kotlin.math.abs(rowDiff) || kotlin.math.abs(colDiff) < 2) {
            return false
        }
        
        // Verify target is empty
        if (game.board.getPieceAt(movement.to) != null) {
            return false
        }
        
        // Check if there's exactly one enemy piece in the path
        val distance = kotlin.math.abs(colDiff)
        val colStep = if (colDiff > 0) 1 else -1
        val rowStep = if (rowDiff > 0) 1 else -1
        
        var enemyPieceCount = 0
        
        for (i in 1 until distance) {
            val checkCol = movement.from.col.value + (i * colStep)
            val checkRow = movement.from.row.value + (i * rowStep)
            val checkPosition = Position(
                edu.austral.dissis.chess.common.board.Column(checkCol),
                edu.austral.dissis.chess.common.board.Row(checkRow)
            )
            
            val pieceAtPosition = game.board.getPieceAt(checkPosition)
            if (pieceAtPosition != null) {
                if (pieceAtPosition.color == movingPiece.color) {
                    return false // Can't jump over own pieces
                } else {
                    enemyPieceCount++
                    if (enemyPieceCount > 1) {
                        return false // Can't jump over multiple pieces
                    }
                }
            }
        }
        
        return enemyPieceCount == 1 // Must jump over exactly one enemy piece
    }
    
    override fun move(game: Game, movement: Movement): Game {
        val movingPiece = game.board.getPieceAt(movement.from) ?: error("No moving piece found")
        
        val newMoveHistory = game.moveHistory.copy()
        newMoveHistory.addMove(movingPiece.id, movement)
        
        // Move the piece
        val newBoard = game.board.move(movement)
        
        // Find and remove the jumped piece
        val colDiff = movement.to.col.value - movement.from.col.value
        val rowDiff = movement.to.row.value - movement.from.row.value
        val distance = kotlin.math.abs(colDiff)
        val colStep = if (colDiff > 0) 1 else -1
        val rowStep = if (rowDiff > 0) 1 else -1
        
        var boardWithoutJumpedPiece = newBoard
        
        for (i in 1 until distance) {
            val checkCol = movement.from.col.value + (i * colStep)
            val checkRow = movement.from.row.value + (i * rowStep)
            val checkPosition = Position(
                edu.austral.dissis.chess.common.board.Column(checkCol),
                edu.austral.dissis.chess.common.board.Row(checkRow)
            )
            
            val pieceAtPosition = boardWithoutJumpedPiece.getPieceAt(checkPosition)
            if (pieceAtPosition != null && pieceAtPosition.color != movingPiece.color) {
                boardWithoutJumpedPiece = boardWithoutJumpedPiece.removePiece(checkPosition)
                break // Only remove one piece
            }
        }
        
        return game.copy(
            boardWithoutJumpedPiece, 
            game.switchTurn(), 
            game.newPiecesValidatorMap(boardWithoutJumpedPiece, movement), 
            newMoveHistory
        )
    }
}

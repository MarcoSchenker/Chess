package edu.austral.dissis.chess.checkers.validators.ending

import edu.austral.dissis.chess.common.game.Game
import edu.austral.dissis.chess.common.validators.Validator
import edu.austral.dissis.chess.common.result.Result
import edu.austral.dissis.chess.common.result.Valid
import edu.austral.dissis.chess.common.result.Failure
import edu.austral.dissis.chess.common.moves.Movement
import edu.austral.dissis.chess.checkers.types.CheckersPieceName

class CheckersEndGameValidator : Validator {
    override fun validate(movement: Movement, game: Game): Result {
        val currentPlayer = game.turn.currentColorTurn()
        
        // Check if the current player has any pieces left
        val currentPlayerPieces = game.board.pieces.values.filter { it.color == currentPlayer }
        
        if (currentPlayerPieces.isEmpty()) {
            return Failure("Game over: No pieces left for $currentPlayer")
        }
        
        // Check if the current player has any valid moves
        val hasValidMoves = currentPlayerPieces.any { piece ->
            val piecePosition = game.board.pieces.entries.find { it.value == piece }?.key
            piecePosition?.let { pos ->
                hasValidMovesForPiece(game, piece, pos)
            } ?: false
        }
        
        if (!hasValidMoves) {
            return Failure("Game over: No valid moves for $currentPlayer")
        }
        
        return Valid()
    }
    
    private fun hasValidMovesForPiece(game: Game, piece: edu.austral.dissis.chess.common.board.Piece, position: edu.austral.dissis.chess.common.board.Position): Boolean {
        // Check all possible diagonal moves (1 step and 2 step for jumps)
        val directions = listOf(
            Pair(1, 1), Pair(1, -1), Pair(-1, 1), Pair(-1, -1)
        )
        
        for ((colDir, rowDir) in directions) {
            // Check 1-step move (normal move)
            val newCol = position.col.value + colDir
            val newRow = position.row.value + rowDir
            
            if (isValidPosition(game, newCol, newRow)) {
                val newPos = edu.austral.dissis.chess.common.board.Position(
                    edu.austral.dissis.chess.common.board.Column(newCol),
                    edu.austral.dissis.chess.common.board.Row(newRow)
                )
                
                // For normal moves, target must be empty
                if (game.board.getPieceAt(newPos) == null) {
                    // For MAN pieces, check if they can move backwards
                    if (piece.type == CheckersPieceName.MAN) {
                        val isMovingBackward = if (piece.color == edu.austral.dissis.chess.common.types.PlayerColor.WHITE) {
                            rowDir < 0 // White moves up (decreasing row numbers)
                        } else {
                            rowDir > 0 // Black moves down (increasing row numbers)
                        }
                        
                        if (!isMovingBackward) {
                            return true
                        }
                    } else {
                        // KING can move in any direction
                        return true
                    }
                }
                
                // Check 2-step move (jump)
                val jumpCol = position.col.value + (colDir * 2)
                val jumpRow = position.row.value + (rowDir * 2)
                
                if (isValidPosition(game, jumpCol, jumpRow)) {
                    val jumpPos = edu.austral.dissis.chess.common.board.Position(
                        edu.austral.dissis.chess.common.board.Column(jumpCol),
                        edu.austral.dissis.chess.common.board.Row(jumpRow)
                    )
                    
                    // Target must be empty and there must be an enemy piece to jump
                    if (game.board.getPieceAt(jumpPos) == null) {
                        val jumpedPiece = game.board.getPieceAt(newPos)
                        if (jumpedPiece != null && jumpedPiece.color != piece.color) {
                            return true
                        }
                    }
                }
            }
        }
        
        return false
    }
    
    private fun isValidPosition(game: Game, col: Int, row: Int): Boolean {
        return col >= 1 && col <= game.board.columns.value &&
               row >= 1 && row <= game.board.rows.value
    }
}

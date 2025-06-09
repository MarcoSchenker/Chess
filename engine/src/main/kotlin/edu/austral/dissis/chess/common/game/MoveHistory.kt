package edu.austral.dissis.chess.common.game

import edu.austral.dissis.chess.common.moves.Movement
import edu.austral.dissis.chess.engine.types.PieceName
import kotlin.math.abs

class MoveHistory(
    private val moves: MutableMap<String, MutableList<Movement>> = mutableMapOf(),
    private var lastMovePieceId: String? = null
) {
      fun addMove(pieceId: String, movement: Movement) {
        moves.getOrPut(pieceId) { mutableListOf() }.add(movement)
        lastMovePieceId = pieceId
    }
    
    fun getMovesForPiece(pieceId: String): List<Movement> {
        return moves[pieceId]?.toList() ?: emptyList()
    }
    
    fun getAllMoves(): Map<String, List<Movement>> {
        return moves.mapValues { it.value.toList() }
    }
      fun copy(): MoveHistory {
        val copiedMoves = mutableMapOf<String, MutableList<Movement>>()
        moves.forEach { (pieceId, movementList) ->
            copiedMoves[pieceId] = movementList.toMutableList()
        }
        return MoveHistory(copiedMoves, lastMovePieceId)
    }
    
    fun getLastMoveForPiece(pieceId: String): Movement? {
        return moves[pieceId]?.lastOrNull()
    }
      fun getMoveCount(pieceId: String): Int {
        return moves[pieceId]?.size ?: 0
    }
    
    fun hasPieceMoved(pieceId: String): Boolean {
        return getMoveCount(pieceId) > 0
    }
    
    fun wasLastMoveTwoSquarePawnMove(pieceId: String): Boolean {
        val lastMove = getLastMoveForPiece(pieceId) ?: return false
        
        // Check if it was a vertical move of exactly 2 squares
        val isVertical = lastMove.from.col.value == lastMove.to.col.value
        val isTwoSquares = abs(lastMove.from.row.value - lastMove.to.row.value) == 2
        
        // Additional check: verify the piece is actually a pawn by checking the board
        val piece = lastMove.board.getPieceAt(lastMove.to)
        val isPawn = piece?.type == PieceName.PAWN
        
        return isVertical && isTwoSquares && isPawn
    }
      fun wasLastMoveInGame(pieceId: String): Boolean {
        return lastMovePieceId == pieceId
    }
}
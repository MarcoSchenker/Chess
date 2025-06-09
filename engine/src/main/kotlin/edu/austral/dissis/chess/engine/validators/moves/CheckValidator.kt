package edu.austral.dissis.chess.engine.validators.moves

import edu.austral.dissis.chess.engine.board.Board
import edu.austral.dissis.chess.engine.board.Piece
import edu.austral.dissis.chess.engine.board.Position
import edu.austral.dissis.chess.engine.game.Game
import edu.austral.dissis.chess.engine.moves.Movement
import edu.austral.dissis.chess.engine.result.Failure
import edu.austral.dissis.chess.engine.result.Result
import edu.austral.dissis.chess.engine.result.Valid
import edu.austral.dissis.chess.engine.types.PieceName
import edu.austral.dissis.chess.engine.types.PlayerColor
import edu.austral.dissis.chess.engine.validators.Validator
import edu.austral.dissis.chess.engine.validators.operators.AndValidator
import edu.austral.dissis.chess.engine.validators.operators.OrValidator

class CheckValidator : Validator {
    override fun validate(movement: Movement, game: Game): Result {
        return if (wouldBeInCheckAfterMove(movement, game)) {
            Failure("King would be in check after this move!")
        } else {
            Valid()
        }
    }

    /**
     * Verifica si el rey del jugador que mueve estaría en jaque después del movimiento
     */
    private fun wouldBeInCheckAfterMove(movement: Movement, game: Game): Boolean {
        val board = movement.board
        val piece = board.getPieceAt(movement.from) ?: return false
        val playerColor = piece.color
        
        // Simular el movimiento completo
        val boardAfterMove = board.move(movement)
        
        // Verificar si el rey del jugador que mueve está en jaque después del movimiento
        return isKingInCheck(boardAfterMove, playerColor, game)
    }    /**
     * Verifica si el rey de un color específico está en jaque en el tablero dado
     */
    fun isKingInCheck(board: Board, kingColor: PlayerColor, game: Game): Boolean {
        val kingPosition = findKingPosition(board, kingColor) ?: return false
        
        // Obtener todas las piezas enemigas
        val enemyColor = getOppositeColor(kingColor)
        
        // Verificar cada pieza enemiga para ver si puede atacar al rey
        for (position in board.getAllOccupiedPositions()) {
            val piece = board.getPieceAt(position)
            if (piece != null && piece.color == enemyColor) {
                if (canPieceAttackPosition(board, position, piece, kingPosition)) {
                    return true
                }
            }
        }
        
        return false
    }

    /**
     * Método de compatibilidad para CheckMateValidator
     */
    fun isCheck(board: Board, kingColor: PlayerColor, game: Game): Boolean {
        return isKingInCheck(board, kingColor, game)
    }
    
    /**
     * Verifica si una pieza puede atacar una posición específica usando solo las reglas básicas
     * (sin validaciones globales como CheckValidator para evitar recursión)
     */
    private fun canPieceAttackPosition(
        board: Board, 
        piecePosition: Position, 
        piece: Piece, 
        targetPosition: Position
    ): Boolean {
        // Crear un movimiento hipotético
        val hypotheticalMovement = Movement(piecePosition, targetPosition, board)
        
        // Validar usando solo las reglas específicas de la pieza
        return when (piece.type) {
            PieceName.PAWN -> canPawnAttack(hypotheticalMovement)
            PieceName.ROOK -> canRookAttack(hypotheticalMovement, board)
            PieceName.KNIGHT -> canKnightAttack(hypotheticalMovement)
            PieceName.BISHOP -> canBishopAttack(hypotheticalMovement, board)
            PieceName.QUEEN -> canQueenAttack(hypotheticalMovement, board)
            PieceName.KING -> canKingAttack(hypotheticalMovement)
            else -> false
        }
    }
    
    /**
     * Verifica si un peón puede atacar la posición (solo diagonal)
     */
    private fun canPawnAttack(movement: Movement): Boolean {
        val deltaRow = movement.to.row.value - movement.from.row.value
        val deltaCol = kotlin.math.abs(movement.to.col.value - movement.from.col.value)
        
        // Los peones atacan en diagonal 1 casilla
        return deltaCol == 1 && kotlin.math.abs(deltaRow) == 1
    }
    
    /**
     * Verifica si una torre puede atacar la posición
     */
    private fun canRookAttack(movement: Movement, board: Board): Boolean {
        val from = movement.from
        val to = movement.to
        
        // Movimiento horizontal o vertical
        if (from.row.value != to.row.value && from.col.value != to.col.value) {
            return false
        }
        
        // Verificar que no hay obstáculos en el camino
        return isPathClear(board, from, to)
    }
    
    /**
     * Verifica si un caballo puede atacar la posición
     */
    private fun canKnightAttack(movement: Movement): Boolean {
        val deltaRow = kotlin.math.abs(movement.to.row.value - movement.from.row.value)
        val deltaCol = kotlin.math.abs(movement.to.col.value - movement.from.col.value)
        return (deltaRow == 2 && deltaCol == 1) || (deltaRow == 1 && deltaCol == 2)
    }
    
    /**
     * Verifica si un alfil puede atacar la posición
     */
    private fun canBishopAttack(movement: Movement, board: Board): Boolean {
        val deltaRow = kotlin.math.abs(movement.to.row.value - movement.from.row.value)
        val deltaCol = kotlin.math.abs(movement.to.col.value - movement.from.col.value)
        
        // Movimiento diagonal
        if (deltaRow != deltaCol) {
            return false
        }
        
        // Verificar que no hay obstáculos en el camino
        return isPathClear(board, movement.from, movement.to)
    }
    
    /**
     * Verifica si una reina puede atacar la posición
     */
    private fun canQueenAttack(movement: Movement, board: Board): Boolean {
        return canRookAttack(movement, board) || canBishopAttack(movement, board)
    }
    
    /**
     * Verifica si un rey puede atacar la posición
     */
    private fun canKingAttack(movement: Movement): Boolean {
        val deltaRow = kotlin.math.abs(movement.to.row.value - movement.from.row.value)
        val deltaCol = kotlin.math.abs(movement.to.col.value - movement.from.col.value)
        return deltaRow <= 1 && deltaCol <= 1 && (deltaRow != 0 || deltaCol != 0)
    }
    
    /**
     * Verifica si el camino entre dos posiciones está libre de obstáculos
     */
    private fun isPathClear(board: Board, from: Position, to: Position): Boolean {
        val rowDirection = when {
            to.row.value > from.row.value -> 1
            to.row.value < from.row.value -> -1
            else -> 0
        }
        
        val colDirection = when {
            to.col.value > from.col.value -> 1
            to.col.value < from.col.value -> -1
            else -> 0
        }
        
        var currentRow = from.row.value + rowDirection
        var currentCol = from.col.value + colDirection
        
        while (currentRow != to.row.value || currentCol != to.col.value) {
            val currentPos = Position(
                edu.austral.dissis.chess.engine.board.Column(currentCol), 
                edu.austral.dissis.chess.engine.board.Row(currentRow)
            )
            if (board.getPieceAt(currentPos) != null) {
                return false
            }
            currentRow += rowDirection
            currentCol += colDirection
        }
        
        return true
    }    /**
     * Encuentra la posición del rey de un color específico
     */
    private fun findKingPosition(board: Board, color: PlayerColor): Position? {
        for (position in board.getAllOccupiedPositions()) {
            val piece = board.getPieceAt(position)
            if (piece != null && piece.color == color && piece.type == PieceName.KING) {
                return position
            }
        }
        return null
    }

    /**
     * Obtiene el color opuesto
     */
    private fun getOppositeColor(color: PlayerColor): PlayerColor {
        return if (color == PlayerColor.WHITE) PlayerColor.BLACK else PlayerColor.WHITE
    }
}
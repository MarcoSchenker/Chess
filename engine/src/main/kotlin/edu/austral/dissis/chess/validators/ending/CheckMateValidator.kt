package edu.austral.dissis.chess.validators.ending

import edu.austral.dissis.common.board.Board
import edu.austral.dissis.common.game.Game
import edu.austral.dissis.common.game.result.FinishedGame
import edu.austral.dissis.common.game.result.GameResult
import edu.austral.dissis.common.game.result.NextMoveResult
import edu.austral.dissis.common.moves.Movement
import edu.austral.dissis.common.result.Valid
import edu.austral.dissis.common.types.PlayerColor
import edu.austral.dissis.common.validators.ending.EndGameValidator
import edu.austral.dissis.chess.validators.moves.CheckValidator

class CheckMateValidator : EndGameValidator {
    private val checkValidator = CheckValidator()

    override fun validate(movement: Movement, game: Game): GameResult {
        // Determinar qué jugador verificar según el contexto
        // Si se llama antes del movimiento, verificar el jugador actual
        // Si se llama después del movimiento, verificar el oponente
        
        val currentPlayer = game.getCurrentTurn()
        val opponent = if (currentPlayer == PlayerColor.WHITE) PlayerColor.BLACK else PlayerColor.WHITE
        
        // Verificar si el jugador actual está en jaque mate (no puede mover)
        if (isInCheckmate(game.board, currentPlayer, game)) {
            return FinishedGame(opponent, game) // El oponente gana
        }
        
        // Si no hay jaque mate del jugador actual, el juego continúa
        return NextMoveResult(game)
    }

    /**
     * Verifica si un jugador está en jaque mate
     */
    private fun isInCheckmate(board: edu.austral.dissis.common.board.Board, playerColor: PlayerColor, game: Game): Boolean {
        // Primero verificar si el rey está en jaque
        if (!checkValidator.isKingInCheck(board, playerColor, game)) {
            return false // No está en jaque, por lo tanto no puede ser jaque mate
        }
        
        // Si está en jaque, verificar si puede escapar
        return !canEscapeCheck(board, playerColor, game)
    }

    /**
     * Verifica si un jugador puede escapar del jaque
     */
    private fun canEscapeCheck(board: edu.austral.dissis.common.board.Board, playerColor: PlayerColor, game: Game): Boolean {
        // Obtener todas las piezas del jugador
        val playerPieces = if (playerColor == PlayerColor.WHITE) {
            board.getWhitePieces()
        } else {
            board.getBlackPieces()
        }

        // Probar todos los movimientos posibles
        for ((position, piece) in playerPieces) {
            for (targetPos in board.getAllPossiblePositions()) {
                if (targetPos != position) {
                    val testMove = Movement(position, targetPos, board)

                    // Verificar si el movimiento es válido según las reglas de la pieza
                    val pieceValidator = game.pieceMovementsValidators[piece]
                    if (pieceValidator != null && pieceValidator.validate(testMove, game) is Valid) {
                        
                        // Simular el movimiento completo
                        val testBoard = board.move(testMove)

                        // Verificar si después del movimiento el rey ya no está en jaque
                        if (!checkValidator.isKingInCheck(testBoard, playerColor, game)) {
                            return true // Encontró una forma de escapar del jaque
                        }
                    }
                }
            }
        }
        
        return false // No hay forma de escapar del jaque = jaque mate
    }
}
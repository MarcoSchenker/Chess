package edu.austral.dissis.chess.checkers.moves

import edu.austral.dissis.chess.checkers.classic.CheckersRules
import edu.austral.dissis.chess.common.game.Game
import edu.austral.dissis.chess.common.moves.Movement
import edu.austral.dissis.chess.common.moves.Mover
import edu.austral.dissis.chess.checkers.types.CheckersPieceName
import edu.austral.dissis.chess.common.board.Piece
import edu.austral.dissis.chess.common.types.PlayerColor

class CheckersPromotionMover : Mover {
    override fun canExecuteMove(game: Game, movement: Movement): Boolean {
        val movingPiece = game.board.getPieceAt(movement.from) ?: return false

        if (movingPiece.type != CheckersPieceName.MAN) {
            return false
        }
        val targetRow = movement.to.row.value
        
        return when (movingPiece.color) {
            PlayerColor.WHITE -> targetRow == 1
            PlayerColor.BLACK -> targetRow == 8
        }
    }
    override fun move(game: Game, movement: Movement): Game {
        val movingPiece = game.board.getPieceAt(movement.from) ?: error("No moving piece found")

        val newMoveHistory = game.moveHistory.copy()
        newMoveHistory.addMove(movingPiece.id, movement)

        // Crear la pieza promovida a KING con el mismo id
        val promotedPiece = Piece(
            movingPiece.color,
            CheckersPieceName.KING,
            movingPiece.id
        )

        val boardAfterMove = game.board.move(movement)
        val boardWithPromotion = boardAfterMove.removePiece(movement.to).addPiece(movement.to, promotedPiece)

        val newValidatorMap = game.pieceMovementsValidators.toMutableMap()
        newValidatorMap.remove(movingPiece)
        newValidatorMap[promotedPiece] = CheckersRules().kingRules()

        return game.copy(
            boardWithPromotion,
            game.switchTurn(),
            newValidatorMap,
            newMoveHistory
        )
    }
}

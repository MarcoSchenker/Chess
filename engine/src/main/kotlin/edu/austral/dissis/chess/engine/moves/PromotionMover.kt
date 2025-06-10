package edu.austral.dissis.chess.engine.moves

import edu.austral.dissis.chess.common.board.Piece
import edu.austral.dissis.chess.common.game.Game
import edu.austral.dissis.chess.common.game.MoveHistory
import edu.austral.dissis.chess.common.moves.Movement
import edu.austral.dissis.chess.common.moves.Mover
import edu.austral.dissis.chess.common.result.Valid
import edu.austral.dissis.chess.engine.types.PieceName
import edu.austral.dissis.chess.engine.validators.moves.PawnPromotionValidator
import edu.austral.dissis.chess.common.validators.operators.AndValidator

class PromotionMover(val newPieceType: PieceName, val newValidators: AndValidator) : Mover {
    override fun canExecuteMove(game: Game, movement: Movement): Boolean {
        return PawnPromotionValidator().validate(movement, game) is Valid
    }    override fun move(game: Game, movement: Movement): Game {
        val movingPiece = game.board.getPieceAt(movement.from) ?: error("No moving piece found")
        val newMoveHistory = game.moveHistory.copy()
        newMoveHistory.addMove(movingPiece.id, movement)
        
        return promotePawn(movement, game, newMoveHistory)
    }    private fun promotePawn(movement: Movement, game: Game, newMoveHistory: MoveHistory): Game {
        val oldPawn = game.board.getPieceAt(movement.from) ?: throw NoSuchElementException("No piece found")
        val newPiece = Piece(oldPawn.color, newPieceType, oldPawn.id)
        // Move the pawn to destination, then replace it with the promoted piece
        val boardAfterMove = game.board.move(movement)
        val newBoard = boardAfterMove.removePiece(movement.to).addPiece(movement.to, newPiece)
        return game.copy(newBoard, game.switchTurn(), game.newPiecesValidatorMap(newBoard, movement), newMoveHistory)
    }
}
package edu.austral.dissis.chess.engine.moves

import edu.austral.dissis.chess.engine.board.Piece
import edu.austral.dissis.chess.engine.game.Game
import edu.austral.dissis.chess.engine.result.Valid
import edu.austral.dissis.chess.engine.types.PieceName
import edu.austral.dissis.chess.engine.validators.moves.PawnPromotionValidator
import edu.austral.dissis.chess.engine.validators.operators.AndValidator

class PromotionMover(val newPieceType: PieceName, val newValidators: AndValidator) : Mover {
    override fun canExecuteMove(game: Game, movement: Movement): Boolean {
        return PawnPromotionValidator().validate(movement, game) is Valid
    }

    override fun move(game: Game, movement: Movement): Game {
        return promotePawn(movement, game)
    }

    private fun promotePawn(movement: Movement, game: Game): Game {
        val oldPawn = game.board.getPieceAt(movement.to) ?: throw NoSuchElementException("No piece found")
        val newPiece = Piece(oldPawn.color, newPieceType, oldPawn.amountOfMoves)
        val newBoard = game.board.setPieceAt(Movement(movement.from, movement.to, game.board), newPiece)
//        val newBoardWithoutMiddlePiece = newBoard.removePiece(calculateMiddleSquare(movement))
//        return game.copy(newBoardWithoutMiddlePiece, game.turn,
//            game.pieceMovementsValidators - oldPawn + (newPiece to newValidators))
        return game // No terminado por ahora
    }
}
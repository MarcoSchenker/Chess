package edu.austral.dissis.chess.engine.moves

import edu.austral.dissis.chess.common.board.Column
import edu.austral.dissis.chess.common.board.Position
import edu.austral.dissis.chess.common.game.Game
import edu.austral.dissis.chess.common.moves.Movement
import edu.austral.dissis.chess.common.moves.Mover
import edu.austral.dissis.chess.common.result.Valid
import edu.austral.dissis.chess.engine.validators.moves.CastlingValidator

class CastlingMover : Mover {
    override fun canExecuteMove(game: Game, movement: Movement): Boolean {
        return (CastlingValidator().validate(movement, game) is Valid)
    }

    override fun move(game: Game, movement: Movement): Game {
        if (movement.to.col.value - movement.from.col.value == 2) {
            // short castling
            return shortCastlingGame(movement, game)
        }
        // long castling
        return longCastlingGame(movement, game)
    }    private fun longCastlingGame(
        movement: Movement,
        game: Game
    ): Game {
        val rookPosition = Position((movement.from.col - Column(4)), movement.from.row)
        val king = game.board.getPieceAt(movement.from) ?: error("No king found")
        val rook = game.board.getPieceAt(rookPosition) ?: error("No rook found")
        
        val newMoveHistory = game.moveHistory.copy()
        newMoveHistory.addMove(king.id, movement)
        
        var newBoard = game.board.move(movement)
        var newGame = game.copy(newBoard, game.switchTurn(), game.newPiecesValidatorMap(newBoard, movement), newMoveHistory)
        
        val rookMovement = Movement(
            rookPosition,
            Position((movement.from.col - Column(1)), movement.from.row),
            newGame.board
        )
        newGame.moveHistory.addMove(rook.id, rookMovement)
        newBoard = newBoard.move(rookMovement)
        newGame = newGame.copy(
            newBoard, newGame.turn, newGame.newPiecesValidatorMap(newBoard, rookMovement), newGame.moveHistory
        )
        return newGame
    }    private fun shortCastlingGame(
        movement: Movement,
        game: Game
    ): Game {
        val rookPosition = Position((movement.from.col + Column(3)), movement.from.row)
        val king = game.board.getPieceAt(movement.from) ?: error("No king found")
        val rook = game.board.getPieceAt(rookPosition) ?: error("No rook found")
        
        val newMoveHistory = game.moveHistory.copy()
        newMoveHistory.addMove(king.id, movement)
        
        var newBoard = game.board.move(movement)
        var newGame = game.copy(newBoard, game.switchTurn(), game.newPiecesValidatorMap(newBoard, movement), newMoveHistory)
        
        val rookMovement = Movement(
            rookPosition,
            Position((movement.from.col + Column(1)), movement.from.row),
            game.board
        )
        newGame.moveHistory.addMove(rook.id, rookMovement)
        newBoard = newBoard.move(rookMovement)
        newGame = newGame.copy(
            newBoard, newGame.turn, newGame.newPiecesValidatorMap(newBoard, rookMovement), newGame.moveHistory
        )
        return newGame
    }
}
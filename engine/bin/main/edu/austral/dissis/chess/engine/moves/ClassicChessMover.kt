package edu.austral.dissis.chess.engine.moves

import edu.austral.dissis.chess.common.game.Game
import edu.austral.dissis.chess.common.moves.Movement
import edu.austral.dissis.chess.common.moves.Mover

class ClassicChessMover : Mover {
    override fun canExecuteMove(game: Game, movement: Movement): Boolean {
        return game.board.getPieceAt(movement.from) != null
    }    override fun move(game: Game, movement: Movement): Game {
        val piece = game.board.getPieceAt(movement.from) ?: error("No piece found")
        val newMoveHistory = game.moveHistory.copy()
        newMoveHistory.addMove(piece.id, movement)
        
        val newBoard = game.board.move(movement)
        return game.copy(newBoard, game.switchTurn(), game.newPiecesValidatorMap(newBoard, movement), newMoveHistory)
    }
}
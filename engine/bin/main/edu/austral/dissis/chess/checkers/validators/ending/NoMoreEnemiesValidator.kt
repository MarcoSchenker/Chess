package edu.austral.dissis.chess.checkers.validators.ending

import edu.austral.dissis.chess.common.board.Board
import edu.austral.dissis.chess.common.game.Game
import edu.austral.dissis.chess.common.game.result.FinishedGame
import edu.austral.dissis.chess.common.game.result.GameResult
import edu.austral.dissis.chess.common.game.result.NextMoveResult
import edu.austral.dissis.chess.common.moves.Movement
import edu.austral.dissis.chess.common.types.PlayerColor
import edu.austral.dissis.chess.common.validators.ending.EndGameValidator

class NoMoreEnemiesValidator : EndGameValidator {
    override fun validate(movement: Movement, game: Game): GameResult {
        val board = game.board
        val lastPieceMoved = board.getPieceAt(movement.to)
        val color = lastPieceMoved?.color
        return gameResult(color, board, game)
    }

    private fun gameResult(
        color: PlayerColor?,
        board: Board,
        game: Game
    ): GameResult {
        return if (color == PlayerColor.WHITE) {
            if (board.getBlackPieces().isEmpty()) FinishedGame(PlayerColor.WHITE)
            else NextMoveResult(game)
        } else {
            if (board.getWhitePieces().isEmpty()) FinishedGame(PlayerColor.BLACK)
            else NextMoveResult(game)
        }
    }
}
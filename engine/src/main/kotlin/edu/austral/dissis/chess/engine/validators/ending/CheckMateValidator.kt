package edu.austral.dissis.chess.engine.validators.ending

import edu.austral.dissis.chess.engine.board.Board
import edu.austral.dissis.chess.engine.board.Position
import edu.austral.dissis.chess.engine.game.Game
import edu.austral.dissis.chess.engine.game.result.FinishedGame
import edu.austral.dissis.chess.engine.game.result.GameResult
import edu.austral.dissis.chess.engine.game.result.NextMoveResult
import edu.austral.dissis.chess.engine.moves.Movement
import edu.austral.dissis.chess.engine.result.Valid
import edu.austral.dissis.chess.engine.validators.moves.CheckValidator

class CheckMateValidator : EndGameValidator {
    private val checkValidator = CheckValidator()

    override fun validate(movement: Movement, game: Game): GameResult {
        val board = movement.board
        val currentPlayerColor = game.getCurrentTurn()

        if (checkValidator.isCheck(board, currentPlayerColor, game)) {
            if (!canEscapeCheck(game, currentPlayerColor)) {
                return FinishedGame(game.turn.oppositeColor())
            }
        }

        return NextMoveResult(game)
    }

    private fun canEscapeCheck(game: Game, playerColor: edu.austral.dissis.chess.engine.types.PlayerColor): Boolean {
        val board = game.board
        val playerPieces = if (playerColor == edu.austral.dissis.chess.engine.types.PlayerColor.WHITE) {
            board.getWhitePieces()
        } else {
            board.getBlackPieces()
        }

        for ((position, piece) in playerPieces) {
            val possibleMoves = board.getAllPossiblePositions().filter { it != position }

            for (targetPos in possibleMoves) {
                val testMove = Movement(position, targetPos, board)

                // Check if this move is valid according to piece rules
                val pieceValidator = game.pieceMovementsValidators[piece]
                if (pieceValidator != null && pieceValidator.validate(testMove, game) is Valid) {

                    val testBoard = board.setPieceAt(testMove, piece)


                    if (!checkValidator.isCheck(testBoard, playerColor, game)) {
                        return true
                    }
                }
            }
        }
        return false
    }
}
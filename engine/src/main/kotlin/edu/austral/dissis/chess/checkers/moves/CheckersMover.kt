package edu.austral.dissis.chess.checkers.moves

import edu.austral.dissis.chess.checkers.turns.CheckersTurn
import edu.austral.dissis.chess.common.board.Position
import edu.austral.dissis.chess.common.game.Game
import edu.austral.dissis.chess.common.moves.Movement
import edu.austral.dissis.chess.common.moves.Mover
import edu.austral.dissis.chess.checkers.types.CheckersPieceName
import edu.austral.dissis.chess.common.board.Column
import edu.austral.dissis.chess.common.board.Piece
import edu.austral.dissis.chess.common.board.Row
import edu.austral.dissis.chess.common.types.PlayerColor
import kotlin.math.abs

class CheckersMover : Mover {
    override fun canExecuteMove(game: Game, movement: Movement): Boolean {
        val movingPiece = game.board.getPieceAt(movement.from) ?: return false

        // Only allow MAN pieces
        if (movingPiece.type != CheckersPieceName.MAN) {
            return false
        }

        // Check if there is a restricted piece (after a capture)
        if (game.turn is CheckersTurn) {
            val turn = game.turn as CheckersTurn

            // If there's a restricted piece, only that piece can move
            if (turn.restrictedPiece != null) {
                // If this is not the restricted piece, movement is not allowed
                if (turn.restrictedPiece.id != movingPiece.id) {
                    return false
                }

                // If the restricted piece has jumps available, only allow jumps (no regular moves)
                if (hasAvailableJump(game, movingPiece, movement.from)) {
                    return false // Regular moves aren't allowed when jumps are available
                }
            } else {
                // No restricted piece, but check if ANY piece has a jump available
                val currentPlayerPieces = game.board.pieces.filter { (_, piece) ->
                    piece.color == game.turn.currentColorTurn()
                }

                // If any piece can jump, only allow jump moves
                if (currentPlayerPieces.any { (pos, piece) ->
                        hasAvailableJump(game, piece, pos)
                    }) {
                    return false // Regular moves aren't allowed when any piece can jump
                }
            }
        }

        // Check if target square is empty
        if (game.board.getPieceAt(movement.to) != null) {
            return false
        }

        // Check if it's a simple diagonal move (1 step)
        val colDiff = abs(movement.to.col.value - movement.from.col.value)
        val rowDiff = abs(movement.to.row.value - movement.from.row.value)

        // Also check direction for MAN pieces (can only move forward)
        val rowDirection = movement.to.row.value - movement.from.row.value
        val correctDirection = when (movingPiece.color) {
            PlayerColor.WHITE -> rowDirection < 0 // White moves up (decreasing row)
            PlayerColor.BLACK -> rowDirection > 0 // Black moves down (increasing row)
        }

        return colDiff == 1 && rowDiff == 1 && correctDirection
    }

    override fun move(game: Game, movement: Movement): Game {
        val movingPiece = game.board.getPieceAt(movement.from) ?: error("No moving piece found")
        val newMoveHistory = game.moveHistory.copy()
        newMoveHistory.addMove(movingPiece.id, movement)
        val newBoard = game.board.move(movement)

        // Check if promotion is needed after the normal move
        val finalBoard = if (shouldPromote(movingPiece, movement)) {
            val promotedPiece = Piece(
                movingPiece.color,
                CheckersPieceName.KING,
                movingPiece.id
            )
            newBoard.removePiece(movement.to).addPiece(movement.to, promotedPiece)
        } else {
            newBoard
        }

        return game.copy(
            finalBoard,
            game.switchTurn(),
            game.newPiecesValidatorMap(finalBoard, movement),
            newMoveHistory
        )
    }

    private fun shouldPromote(piece: Piece, movement: Movement): Boolean {
        // Only promote MAN pieces
        if (piece.type != CheckersPieceName.MAN) {
            return false
        }

        // Check if the piece reaches the opposite end of the board
        val targetRow = movement.to.row.value

        return when (piece.color) {
            PlayerColor.WHITE -> targetRow == 1
            PlayerColor.BLACK -> targetRow == 8
        }
    }

    // Helper function to check if a piece has available capture jumps
    private fun hasAvailableJump(game: Game, piece: Piece, position: Position): Boolean {
        // Define jump directions based on piece type
        val directions = if (piece.type == CheckersPieceName.KING) {
            // Kings can jump in all diagonal directions
            listOf(Pair(2, 2), Pair(2, -2), Pair(-2, 2), Pair(-2, -2))
        } else {
            // Regular pieces can only jump forward based on color
            when (piece.color) {
                PlayerColor.WHITE -> listOf(Pair(-2, 2), Pair(-2, -2)) // White jumps up
                PlayerColor.BLACK -> listOf(Pair(2, 2), Pair(2, -2))   // Black jumps down
            }
        }

        for ((dirRow, dirCol) in directions) {
            // Check if the potential position is on the board
            val newCol = position.col.value + dirCol
            val newRow = position.row.value + dirRow
            if (newCol < 1 || newCol > 8 || newRow < 1 || newRow > 8) {
                continue
            }

            val to = Position(
                Column(newCol),
                Row(newRow)
            )
            val movement = Movement(position, to, game.board)
            if (CheckersJumpMover().canExecuteMove(game, movement)) {
                return true
            }
        }
        return false
    }
}
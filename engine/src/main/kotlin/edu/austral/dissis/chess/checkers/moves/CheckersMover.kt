package edu.austral.dissis.chess.checkers.moves

import edu.austral.dissis.chess.common.board.Position
import edu.austral.dissis.chess.common.game.Game
import edu.austral.dissis.chess.common.moves.Movement
import edu.austral.dissis.chess.common.moves.Mover
import edu.austral.dissis.chess.checkers.types.CheckersPieceName

class CheckersMover : Mover {
    override fun canExecuteMove(game: Game, movement: Movement): Boolean {
        // This is a basic mover that handles normal moves (not jumps or promotions)
        val movingPiece = game.board.getPieceAt(movement.from) ?: return false

        // Check if this piece is in the middle of a multi-jump sequence
        // If so, only allow jump moves (prevent regular moves)
        if (game.turn is edu.austral.dissis.chess.checkers.turns.CheckersTurn) {
            val turn = game.turn as edu.austral.dissis.chess.checkers.turns.CheckersTurn
            if (turn.restrictedPiece != null && turn.restrictedPiece.id == movingPiece.id) {
                // The piece is restricted (after a previous jump)
                // Check if it has jump opportunities
                if (hasAvailableJump(game, movingPiece, movement.from)) {
                    return false // Prevent regular moves when jumps are available
                }
            }
        }

        // Check if target square is empty
        if (game.board.getPieceAt(movement.to) != null) {
            return false
        }

        // Check if it's a simple diagonal move (1 step)
        val colDiff = kotlin.math.abs(movement.to.col.value - movement.from.col.value)
        val rowDiff = kotlin.math.abs(movement.to.row.value - movement.from.row.value)

        return colDiff == 1 && rowDiff == 1
    }

    override fun move(game: Game, movement: Movement): Game {
        val movingPiece = game.board.getPieceAt(movement.from) ?: error("No moving piece found")

        val newMoveHistory = game.moveHistory.copy()
        newMoveHistory.addMove(movingPiece.id, movement)

        val newBoard = game.board.move(movement)

        // Check if promotion is needed after the normal move
        val finalBoard = if (shouldPromote(movingPiece, movement)) {
            val promotedPiece = edu.austral.dissis.chess.common.board.Piece(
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

    private fun shouldPromote(piece: edu.austral.dissis.chess.common.board.Piece, movement: Movement): Boolean {
        // Only promote MAN pieces
        if (piece.type != CheckersPieceName.MAN) {
            return false
        }

        // Check if the piece reaches the opposite end of the board
        val targetRow = movement.to.row.value

        return when (piece.color) {
            edu.austral.dissis.chess.common.types.PlayerColor.WHITE -> targetRow == 1 // White reaches the top
            edu.austral.dissis.chess.common.types.PlayerColor.BLACK -> targetRow == 8 // Black reaches the bottom
        }
    }

    // Helper function to check if a piece has available capture jumps
    private fun hasAvailableJump(game: Game, piece: edu.austral.dissis.chess.common.board.Piece, position: Position): Boolean {
        // Define jump directions based on piece type
        val directions = if (piece.type == CheckersPieceName.KING) {
            // Kings can jump in all four diagonal directions
            listOf(Pair(2, 2), Pair(2, -2), Pair(-2, 2), Pair(-2, -2))
        } else {
            // MAN pieces can only jump forward based on color
            when (piece.color) {
                edu.austral.dissis.chess.common.types.PlayerColor.WHITE -> {
                    // White pieces move "up" (decreasing row)
                    listOf(Pair(-2, 2), Pair(-2, -2))
                }
                edu.austral.dissis.chess.common.types.PlayerColor.BLACK -> {
                    // Black pieces move "down" (increasing row)
                    listOf(Pair(2, 2), Pair(2, -2))
                }
            }
        }

        for ((dr, dc) in directions) {
            // Check if the potential position is on the board
            val newCol = position.col.value + dc
            val newRow = position.row.value + dr
            if (newCol < 1 || newCol > 8 || newRow < 1 || newRow > 8) {
                continue
            }

            val to = Position(
                edu.austral.dissis.chess.common.board.Column(newCol),
                edu.austral.dissis.chess.common.board.Row(newRow)
            )
            val movement = Movement(position, to, game.board)
            if (CheckersJumpMover().canExecuteMove(game, movement)) {
                return true
            }
        }
        return false
    }
}
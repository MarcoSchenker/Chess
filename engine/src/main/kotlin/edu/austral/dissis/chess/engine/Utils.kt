package edu.austral.dissis.chess.engine

import edu.austral.dissis.chess.common.board.Board
import edu.austral.dissis.chess.common.board.Position
import edu.austral.dissis.chess.common.game.Game
import edu.austral.dissis.chess.common.moves.Movement
import edu.austral.dissis.chess.common.result.Valid
import edu.austral.dissis.chess.engine.types.PieceName
import edu.austral.dissis.chess.common.types.PlayerColor

fun movesFinder(pieceFrom: Position, game: Game): List<Movement> {
    val piece = game.board.getPieceAt(pieceFrom) ?: return emptyList()
    val color = piece.color
    val validMoves = mutableListOf<Movement>()
    if (color == PlayerColor.WHITE) {
        for ((to, toPiece) in game.board.getBlackPieces()) {
            val move = Movement(pieceFrom, to, game.board)
            if (game.pieceMovementsValidators[piece]?.validate(move, game) is Valid) {
                validMoves.add(move)
            }
        }
    }
    else if (color == PlayerColor.BLACK) {
        for ((to, toPiece) in game.board.getWhitePieces()) {
            val move = Movement(pieceFrom, to, game.board)
            if (game.pieceMovementsValidators[piece]?.validate(move, game) is Valid) {
                validMoves.add(move)
            }
        }
    }
    else {
        throw IllegalArgumentException("Invalid piece color: $color")
    }
    return validMoves
}

fun availableMovesFinder(pieceFrom: Position, game: Game): List<Movement> {
    val piece = game.board.getPieceAt(pieceFrom) ?: return emptyList()
    val validMoves = mutableListOf<Movement>()
    for (toSquare in game.board.getAllPossiblePositions()) {
        if (toSquare != pieceFrom) {
            val move = Movement(pieceFrom, toSquare, game.board)
            if (game.pieceMovementsValidators[piece]?.validate(move, game) is Valid) {
                validMoves.add(move)
            }
        }
    }
    return validMoves
}

fun movesToFinder(to: Position, game: Game): List<Movement> {
    val piece = game.board.getPieceAt(to) ?: return emptyList()
    val color = piece.color
    val validMoves = mutableListOf<Movement>()
    if (color == PlayerColor.WHITE) {
        for ((from, fromPiece) in game.board.getBlackPieces()) {
            val move = Movement(from, to, game.board)
            if (game.pieceMovementsValidators[fromPiece]?.validate(move, game) is Valid) {
                validMoves.add(move)
            }
        }
    } else if (color == PlayerColor.BLACK) {
        for ((from, fromPiece) in game.board.getWhitePieces()) {
            val move = Movement(from, to, game.board)
            if (game.pieceMovementsValidators[fromPiece]?.validate(move, game) is Valid) {
                validMoves.add(move)
            }
        }
    } else {
        throw IllegalArgumentException("Invalid piece color: $color")
    }
    return validMoves
}

fun getKingPosition(board: Board, color: PlayerColor): Position? {
    val positions = board.getAllOccupiedPositions()
    for (position in positions) {
        val piece = board.getPieceAt(position) ?: throw NoSuchElementException("No piece found")
        if (piece.type == PieceName.KING && piece.color == color) return position
    }
    return null
}
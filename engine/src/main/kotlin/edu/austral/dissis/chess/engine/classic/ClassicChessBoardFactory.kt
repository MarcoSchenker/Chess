package edu.austral.dissis.chess.engine.classic

import edu.austral.dissis.chess.engine.board.Board
import edu.austral.dissis.chess.engine.board.Column
import edu.austral.dissis.chess.engine.board.Position
import edu.austral.dissis.chess.engine.board.Row
import edu.austral.dissis.chess.engine.factory.BoardFactory
import edu.austral.dissis.chess.engine.factory.NormalPieceFactory
import edu.austral.dissis.chess.engine.turns.ClassicChessTurn
import edu.austral.dissis.chess.engine.types.PieceName
import edu.austral.dissis.chess.engine.types.PlayerColor

class ClassicChessBoardFactory : BoardFactory {
    val piecesFactory : NormalPieceFactory = NormalPieceFactory()
    override fun createBoard(rows: Int, cols: Int): Board {
        val pieces = mapOf(
            Position(Column(1), Row(1)) to piecesFactory.createPiece(PieceName.ROOK, PlayerColor.BLACK),
            Position(Column(2), Row(1)) to piecesFactory.createPiece(PieceName.KNIGHT, PlayerColor.BLACK),
            Position(Column(3), Row(1)) to piecesFactory.createPiece(PieceName.BISHOP, PlayerColor.BLACK),
            Position(Column(4), Row(1)) to piecesFactory.createPiece(PieceName.QUEEN, PlayerColor.BLACK),
            Position(Column(5), Row(1)) to piecesFactory.createPiece(PieceName.KING, PlayerColor.BLACK),
            Position(Column(6), Row(1)) to piecesFactory.createPiece(PieceName.BISHOP, PlayerColor.BLACK),
            Position(Column(7), Row(1)) to piecesFactory.createPiece(PieceName.KNIGHT, PlayerColor.BLACK),
            Position(Column(8), Row(1)) to piecesFactory.createPiece(PieceName.ROOK, PlayerColor.BLACK),
            Position(Column(1), Row(2)) to piecesFactory.createPiece(PieceName.PAWN, PlayerColor.BLACK),
            Position(Column(2), Row(2)) to piecesFactory.createPiece(PieceName.PAWN, PlayerColor.BLACK),
            Position(Column(3), Row(2)) to piecesFactory.createPiece(PieceName.PAWN, PlayerColor.BLACK),
            Position(Column(4), Row(2)) to piecesFactory.createPiece(PieceName.PAWN, PlayerColor.BLACK),
            Position(Column(5), Row(2)) to piecesFactory.createPiece(PieceName.PAWN, PlayerColor.BLACK),
            Position(Column(6), Row(2)) to piecesFactory.createPiece(PieceName.PAWN, PlayerColor.BLACK),
            Position(Column(7), Row(2)) to piecesFactory.createPiece(PieceName.PAWN, PlayerColor.BLACK),
            Position(Column(8), Row(2)) to piecesFactory.createPiece(PieceName.PAWN, PlayerColor.BLACK),

            Position(Column(1), Row(7)) to piecesFactory.createPiece(PieceName.PAWN, PlayerColor.WHITE),
            Position(Column(2), Row(7)) to piecesFactory.createPiece(PieceName.PAWN, PlayerColor.WHITE),
            Position(Column(3), Row(7)) to piecesFactory.createPiece(PieceName.PAWN, PlayerColor.WHITE),
            Position(Column(4), Row(7)) to piecesFactory.createPiece(PieceName.PAWN, PlayerColor.WHITE),
            Position(Column(5), Row(7)) to piecesFactory.createPiece(PieceName.PAWN, PlayerColor.WHITE),
            Position(Column(6), Row(7)) to piecesFactory.createPiece(PieceName.PAWN, PlayerColor.WHITE),
            Position(Column(7), Row(7)) to piecesFactory.createPiece(PieceName.PAWN, PlayerColor.WHITE),
            Position(Column(8), Row(7)) to piecesFactory.createPiece(PieceName.PAWN, PlayerColor.WHITE),
            Position(Column(1), Row(8)) to piecesFactory.createPiece(PieceName.ROOK, PlayerColor.WHITE),
            Position(Column(2), Row(8)) to piecesFactory.createPiece(PieceName.KNIGHT, PlayerColor.WHITE),
            Position(Column(3), Row(8)) to piecesFactory.createPiece(PieceName.BISHOP, PlayerColor.WHITE),
            Position(Column(4), Row(8)) to piecesFactory.createPiece(PieceName.QUEEN, PlayerColor.WHITE),
            Position(Column(5), Row(8)) to piecesFactory.createPiece(PieceName.KING, PlayerColor.WHITE),
            Position(Column(6), Row(8)) to piecesFactory.createPiece(PieceName.BISHOP, PlayerColor.WHITE),
            Position(Column(7), Row(8)) to piecesFactory.createPiece(PieceName.KNIGHT, PlayerColor.WHITE),
            Position(Column(8), Row(8)) to piecesFactory.createPiece(PieceName.ROOK, PlayerColor.WHITE)
        )
        return Board(Row(rows), Column(cols), pieces)
    }
}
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
            Position(Column(1), Row(1)) to piecesFactory.createPiece(PieceName.ROOK, PlayerColor.BLACK, "black_rook_a8"),
            Position(Column(2), Row(1)) to piecesFactory.createPiece(PieceName.KNIGHT, PlayerColor.BLACK, "black_knight_b8"),
            Position(Column(3), Row(1)) to piecesFactory.createPiece(PieceName.BISHOP, PlayerColor.BLACK, "black_bishop_c8"),
            Position(Column(4), Row(1)) to piecesFactory.createPiece(PieceName.QUEEN, PlayerColor.BLACK, "black_queen_d8"),
            Position(Column(5), Row(1)) to piecesFactory.createPiece(PieceName.KING, PlayerColor.BLACK, "black_king_e8"),
            Position(Column(6), Row(1)) to piecesFactory.createPiece(PieceName.BISHOP, PlayerColor.BLACK, "black_bishop_f8"),
            Position(Column(7), Row(1)) to piecesFactory.createPiece(PieceName.KNIGHT, PlayerColor.BLACK, "black_knight_g8"),
            Position(Column(8), Row(1)) to piecesFactory.createPiece(PieceName.ROOK, PlayerColor.BLACK, "black_rook_h8"),
            Position(Column(1), Row(2)) to piecesFactory.createPiece(PieceName.PAWN, PlayerColor.BLACK, "black_pawn_a7"),
            Position(Column(2), Row(2)) to piecesFactory.createPiece(PieceName.PAWN, PlayerColor.BLACK, "black_pawn_b7"),
            Position(Column(3), Row(2)) to piecesFactory.createPiece(PieceName.PAWN, PlayerColor.BLACK, "black_pawn_c7"),
            Position(Column(4), Row(2)) to piecesFactory.createPiece(PieceName.PAWN, PlayerColor.BLACK, "black_pawn_d7"),
            Position(Column(5), Row(2)) to piecesFactory.createPiece(PieceName.PAWN, PlayerColor.BLACK, "black_pawn_e7"),
            Position(Column(6), Row(2)) to piecesFactory.createPiece(PieceName.PAWN, PlayerColor.BLACK, "black_pawn_f7"),
            Position(Column(7), Row(2)) to piecesFactory.createPiece(PieceName.PAWN, PlayerColor.BLACK, "black_pawn_g7"),
            Position(Column(8), Row(2)) to piecesFactory.createPiece(PieceName.PAWN, PlayerColor.BLACK, "black_pawn_h7"),

            Position(Column(1), Row(7)) to piecesFactory.createPiece(PieceName.PAWN, PlayerColor.WHITE, "white_pawn_a2"),
            Position(Column(2), Row(7)) to piecesFactory.createPiece(PieceName.PAWN, PlayerColor.WHITE, "white_pawn_b2"),
            Position(Column(3), Row(7)) to piecesFactory.createPiece(PieceName.PAWN, PlayerColor.WHITE, "white_pawn_c2"),
            Position(Column(4), Row(7)) to piecesFactory.createPiece(PieceName.PAWN, PlayerColor.WHITE, "white_pawn_d2"),
            Position(Column(5), Row(7)) to piecesFactory.createPiece(PieceName.PAWN, PlayerColor.WHITE, "white_pawn_e2"),
            Position(Column(6), Row(7)) to piecesFactory.createPiece(PieceName.PAWN, PlayerColor.WHITE, "white_pawn_f2"),
            Position(Column(7), Row(7)) to piecesFactory.createPiece(PieceName.PAWN, PlayerColor.WHITE, "white_pawn_g2"),
            Position(Column(8), Row(7)) to piecesFactory.createPiece(PieceName.PAWN, PlayerColor.WHITE, "white_pawn_h2"),
            Position(Column(1), Row(8)) to piecesFactory.createPiece(PieceName.ROOK, PlayerColor.WHITE, "white_rook_a1"),
            Position(Column(2), Row(8)) to piecesFactory.createPiece(PieceName.KNIGHT, PlayerColor.WHITE, "white_knight_b1"),
            Position(Column(3), Row(8)) to piecesFactory.createPiece(PieceName.BISHOP, PlayerColor.WHITE, "white_bishop_c1"),
            Position(Column(4), Row(8)) to piecesFactory.createPiece(PieceName.QUEEN, PlayerColor.WHITE, "white_queen_d1"),
            Position(Column(5), Row(8)) to piecesFactory.createPiece(PieceName.KING, PlayerColor.WHITE, "white_king_e1"),
            Position(Column(6), Row(8)) to piecesFactory.createPiece(PieceName.BISHOP, PlayerColor.WHITE, "white_bishop_f1"),
            Position(Column(7), Row(8)) to piecesFactory.createPiece(PieceName.KNIGHT, PlayerColor.WHITE, "white_knight_g1"),
            Position(Column(8), Row(8)) to piecesFactory.createPiece(PieceName.ROOK, PlayerColor.WHITE, "white_rook_h1")
        )
        return Board(Row(rows), Column(cols), pieces)
    }
}
package edu.austral.dissis.chess.engine

import edu.austral.dissis.chess.capablanca.CapaBlancaGameFactory
import edu.austral.dissis.chess.adapter.CapaBlancaGameAdapter
import edu.austral.dissis.ui.CapaBlancaEngine
import edu.austral.dissis.checkers.classic.CheckersGameFactory
import edu.austral.dissis.checkers.adapter.CheckersGameAdapter
import edu.austral.dissis.checkers.classic.CheckersRules
import edu.austral.dissis.ui.ClassicCheckersEngine
import edu.austral.dissis.chess.classic.ClassicChessRules
import edu.austral.dissis.chess.adapter.ChessGameAdapter
import edu.austral.dissis.ui.ClassicChessEngine
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Test
import edu.austral.dissis.common.board.*
import edu.austral.dissis.common.types.PlayerColor
import edu.austral.dissis.chess.types.PieceName
import org.junit.jupiter.api.Assertions.assertTrue
import edu.austral.dissis.chess.classic.ClassicChessBoardFactory
import edu.austral.dissis.chess.classic.ClassicGameFactory
import edu.austral.dissis.chess.gui.Move
import edu.austral.dissis.common.game.Game
import edu.austral.dissis.common.game.result.NextMoveResult
import edu.austral.dissis.common.game.result.SameMoveResult
import edu.austral.dissis.common.moves.Movement
import edu.austral.dissis.common.result.Valid

class BasicEnginesTest {


    @Test
    fun testChessRulesBasicMoves() {
        val game = ClassicGameFactory().createGame()
        val result = game.move(Movement(Position(Column(2), Row(2)), Position(Column(2), Row(3)), game.board))
        assertTrue( result is NextMoveResult)
        assertTrue( game.move(Movement(Position(Column(1), Row(2)), Position(Column(1), Row(4)), game.board)) is NextMoveResult)
        assertTrue( game.move(Movement(Position(Column(1), Row(1)), Position(Column(1), Row(2)), game.board)) is SameMoveResult)
        assertTrue( game.move(Movement(Position(Column(2), Row(1)), Position(Column(3), Row(3)), game.board)) is NextMoveResult)
    }

    @Test
    fun testCheckersRulesBasicMovesInvalid() {
        val game = CheckersGameFactory().createGame()
        assertTrue( game.move(Movement(Position(Column(1), Row(2)), Position(Column(1), Row(4)), game.board)) is SameMoveResult)
        assertTrue( game.move(Movement(Position(Column(1), Row(3)), Position(Column(1), Row(2)), game.board)) is SameMoveResult)
        assertTrue( game.move(Movement(Position(Column(1), Row(3)), Position(Column(1), Row(4)), game.board)) is SameMoveResult)
    }
}

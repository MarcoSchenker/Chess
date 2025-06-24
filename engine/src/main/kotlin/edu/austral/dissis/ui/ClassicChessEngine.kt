package edu.austral.dissis.ui

import edu.austral.dissis.chess.classic.ClassicChessBoardFactory
import edu.austral.dissis.chess.classic.ClassicChessRules
import edu.austral.dissis.chess.classic.ClassicGameFactory
import edu.austral.dissis.chess.gui.*
import edu.austral.dissis.common.board.*
import edu.austral.dissis.common.game.Game
import edu.austral.dissis.common.types.PlayerColor as EnginePlayerColor

class ClassicChessEngine : GameEngine {
    private val classicChessRules = ClassicChessRules()
    private val classicChessBoardFactory = ClassicChessBoardFactory()
    private val gameFactory = ClassicGameFactory(classicChessBoardFactory, classicChessRules)
    private val generalEngine: GeneralEngine = GeneralEngine(gameFactory)

    constructor() {
        // Default constructor
    }

    constructor(customBoard: Board) {
        // Initialize with a custom board
        val customGame = gameFactory.createGameWithTestBoard(customBoard)
        generalEngine.initializeWithCustomGame(customGame)
    }

    constructor(customGame: Game) {
        // Initialize with a custom game
        generalEngine.initializeWithCustomGame(customGame)
    }

    override fun applyMove(move: Move): MoveResult {
        return generalEngine.applyMove(move)
    }

    override fun init(): InitialState {
        return generalEngine.init()
    }

    override fun redo(): NewGameState {
        return generalEngine.redo()
    }

    override fun undo(): NewGameState {
        return generalEngine.undo()
    }

    fun getBoard(): NewGameState {
        return generalEngine.getBoard()
    }
}
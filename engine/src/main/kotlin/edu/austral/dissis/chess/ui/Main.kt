package edu.austral.dissis.chess.ui

import edu.austral.dissis.chess.engine.classic.ClassicChessBoardFactory
import edu.austral.dissis.chess.engine.classic.ClassicChessRules
import edu.austral.dissis.chess.engine.classic.ClassicGameFactory
import edu.austral.dissis.chess.gui.CachedImageResolver
import edu.austral.dissis.chess.gui.DefaultImageResolver
import edu.austral.dissis.chess.gui.GameView
import edu.austral.dissis.chess.gui.SimpleGameEngine
import edu.austral.dissis.chess.gui.createGameViewFrom
import javafx.application.Application
import javafx.application.Application.launch
import javafx.scene.Scene
import javafx.stage.Stage


fun main() {
    launch(CheckersGameApplication::class.java)
}

class ChessGameApplication : Application() {
    private val classicChessRules = ClassicChessRules()
    private val classicChessBoardFactory = ClassicChessBoardFactory()
    private val gameFactory = ClassicGameFactory(classicChessBoardFactory, classicChessRules)

    private val gameEngine = ClassicChessEngine()
    private val imageResolver = CachedImageResolver(DefaultImageResolver())

    companion object {
        const val GameTitle = "Chess"
    }

    override fun start(primaryStage: Stage) {
        primaryStage.title = GameTitle

        val root = createGameViewFrom(gameEngine, imageResolver)

        primaryStage.scene = Scene(root)

        primaryStage.show()
    }
}

class CheckersGameApplication : Application() {
    private val checkersGameEngine = ClassicCheckersEngine()
    private val imageResolver = CachedImageResolver(DefaultImageResolver())

    companion object {
        const val GameTitle = "Checkers"
    }

    override fun start(primaryStage: Stage) {
        primaryStage.title = GameTitle

        val root = createGameViewFrom(checkersGameEngine, imageResolver)

        primaryStage.scene = Scene(root)

        primaryStage.show()
    }
}
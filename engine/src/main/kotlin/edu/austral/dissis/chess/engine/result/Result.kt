package edu.austral.dissis.chess.engine.result

interface Result {
    fun isSuccess(): Boolean{
        return this is Valid
    }
}
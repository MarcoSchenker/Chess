package edu.austral.dissis.chess.common.result

interface Result {
    fun isSuccess(): Boolean{
        return this is Valid
    }
}
package edu.austral.dissis.chess.common.board

@JvmInline
value class Row(val value: Int) {
    operator fun plus(other: Row): Row = Row(value + other.value)

    operator fun minus(other: Row): Row = Row(value - other.value)

    operator fun rangeTo(other: Row): IntRange = value..other.value

    override fun toString(): String = value.toString()
}
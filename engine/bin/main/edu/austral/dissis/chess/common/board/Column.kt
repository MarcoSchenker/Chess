package edu.austral.dissis.chess.common.board

@JvmInline
value class Column (val value: Int) {

    operator fun plus(other: Column): Column = Column(value + other.value)

    operator fun minus(other: Column): Column = Column(value - other.value)

    operator fun rangeTo(other: Column): IntRange = value..other.value

    override fun toString(): String = value.toString()
}
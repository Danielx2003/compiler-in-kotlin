package org.example.ir

data class IrItem(
    val lhs: IrTerm,
    val left: IrTerm,
    val right: IrTerm,
    val op: IrOp
)

enum class IrOp {
    Add,
    Subtract,
    Multiply,
    Equiv,
    GreaterThan,
    LessThan,
    GoTo,
    None
}

sealed interface IrTerm {

    data class Temp(val value: Int): IrTerm
    data class Constant(val value: Int): IrTerm
    data class Identifier(val value: String): IrTerm
    data class Label(val value: Int): IrTerm
    object IfZ: IrTerm
    object None: IrTerm
}
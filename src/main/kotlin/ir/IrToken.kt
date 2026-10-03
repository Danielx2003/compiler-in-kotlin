package org.example.ir

sealed interface IrItem {

    data class Assign(
        val lhs: IrTerm,
        val left: IrTerm,
        val right: IrTerm,
        val op: IrOp
    ): IrItem

    data class Conditional(
        val left: IrTerm,
        val right: IrTerm,
        val op: IrOp
    ): IrItem

    sealed interface Return: IrItem {
        data class Data(
            val left: IrTerm,
            val right: IrTerm,
            val op: IrOp
        ): Return

        object Void: Return
    }

    data class FunctionName(
        val name: IrTerm.Identifier
    ): IrItem

    data class Params(
        val params: List<IrTerm>
    ): IrItem

    sealed interface Jump: IrItem {
        data class NotEqual(
            val left: IrTerm,
            val right: IrTerm.Label
        ): Jump

        data class Unconditional(
            val to: IrTerm.Label
        ): Jump
    }

    data class Label(
        val value: IrTerm.Label
    ): IrItem

    data class FunctionCall(
        val name: IrTerm.Identifier,
    ): IrItem

    data class Args(
        val args: List<IrTerm>
    ): IrItem
}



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
    data class FunctionName(val value: String): IrTerm // Just a named Label
    object None: IrTerm
}
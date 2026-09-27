package org.example.parser

import dev.forkhandles.result4k.Result4k
import dev.forkhandles.result4k.Success
import org.example.lexer.LexToken

enum class AstType {
    INT,
    STRING,
    FLOAT,
    VOID,
    ERROR;

    companion object {
        fun fromToken(token: LexToken): Result4k<AstType, Exception> {
            val value = (token as? LexToken.TypeToken)?.value

            return when (value) {
                "int" -> Success(INT)
                "void" -> Success(VOID)
                else -> {
                    throw Exception("hello")
                }
            }
        }
    }
}
enum class AstOpType {
    AstOpEquiv,
    AstOpLessThan,
    AstOpGreaterThan,
    AstOpAdd;

    companion object {
        fun fromToken(token: LexToken): AstOpType {
            return when (token) {
                is LexToken.EquivToken -> AstOpEquiv
                is LexToken.AddToken -> AstOpAdd
                else -> throw Exception("Not a valid op type")
            }
        }
    }
}

sealed interface AstId {

    data class Data(val text: String): AstId
    object EOF: AstId
    object Error: AstId
}

sealed interface AstTerm {
    data class Data<T>(val value: T): AstTerm
    object Error: AstTerm
}

sealed interface AstConstant {

    data class Data(val value: Int): AstConstant
    object EOF: AstConstant
    object Error: AstConstant

}


data class AstFuncCall(
    val id: AstId,
    val args: AstArg
)

sealed interface AstParam {

    data class Data(
        val type: AstType,
        val id: AstId,
        val tail: AstParamTail
    ): AstParam

    object EOF: AstParam
    object Error: AstParam
    object None: AstParam
}

sealed interface AstParamTail {
    data class Data(
        val type: AstType,
        val id: AstId,
        val next: AstParamTail
    ): AstParamTail
    object EOF: AstParamTail
    object Error: AstParamTail
    object None: AstParamTail
}

sealed interface AstArg {

    data class Data(
        val term: AstTerm,
        val tail: AstArgTail
    ): AstArg

    object EOF: AstArg
    object Error: AstArg
    object None: AstArg
}

sealed interface AstArgTail {
    data class Data(
        val term: AstTerm,
        val next: AstArgTail
    ): AstArgTail
    object EOF: AstArgTail
    object Error: AstArgTail
    object None: AstArgTail
}

sealed interface AstExprTail {
    data class Data(
        val op: AstOpType,
        val term: AstTerm,
        val next: AstExprTail
    ): AstExprTail
    object EOF: AstExprTail
    object EndOfTail: AstExprTail
}

sealed interface AstExpr {
    data class Data(
        val term: AstTerm,
        val tail: AstExprTail
    ): AstExpr

    object EOF: AstExpr
    object Error: AstExpr
}


data class AstReturn(
    val expr: AstExpr
)

data class AstVariableDeclaration(
    val type: AstType,
    val id: AstId,
    val expr: AstExpr
)

sealed interface AstAssignment {

    data class Data(
        val id: AstId,
        val expr: AstExpr
    ): AstAssignment
    object EOF: AstAssignment
    object Error: AstAssignment

}


data class AstCondition(
    val leftTerm: AstTerm,
    val rightTerm: AstTerm,
    val op: AstOpType
)

sealed interface AstBody {
    data class Data(
        val lines: List<AstLine>
    ): AstBody
    object EOF : AstBody
    // add one for failures
}


data class AstWhileLoop(
    val condition: AstCondition,
    val body: AstBody
)



data class AstIfStmt(
    val condition: AstCondition,
    val body: AstBody
)

sealed interface AstFunctionDeclaration {

    data class Data(
        val returnType: AstType,
        val id: AstId,
        val params: AstParam,
        val body: AstBody
    ): AstFunctionDeclaration

    object EOF: AstFunctionDeclaration
    object Error: AstFunctionDeclaration
}

sealed interface AstLine {

    data class Data<T>(val value: T): AstLine
    object Error: AstLine
    object EOF: AstLine
}
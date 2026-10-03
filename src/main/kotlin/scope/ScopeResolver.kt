package org.example.scope

import org.example.parser.*
import java.util.*

class ScopeResolver(
    val lines: List<AstLine>
) {
    val scopes = LinkedList<MutableSet<String>>()

    fun resolve(): Boolean {
        createSymbolTableStack()

        return lines.all { resolveLine(it) }
    }

    private fun resolveLine(line: AstLine): Boolean {
        return when ((line as AstLine.Data<*>).value) {
            is AstIfStmt -> resolveIfStatement(line.value as AstIfStmt)
            is AstId -> resolveIdentifier(line.value as AstId)
            is AstVariableDeclaration -> resolveVariableDeclaration(line.value as AstVariableDeclaration)
            is AstFunctionDeclaration -> resolveFunctionDeclaration(line.value as AstFunctionDeclaration)
            is AstReturn -> resolveReturn(line.value as AstReturn)
            is AstWhileLoop -> resolveWhileLoop(line.value as AstWhileLoop)
            else -> throw Exception("not impl: ${line.value::class}")
        }
    }

    private fun resolveReturn(ret: AstReturn): Boolean {
        return resolveExpression(ret.expr)
    }

    private fun resolveFunctionDeclaration(function: AstFunctionDeclaration): Boolean {
        function as AstFunctionDeclaration.Data
        createSymbolTableStack()
        resolveParams(function.params)
        return resolveBody(function.body)
    }

    private fun resolveParams(params: AstParam) {
        if (params is AstParam.None) return

        params as AstParam.Data

        register((params.id as AstId.Data).text)
        resolveParamsTail(params.tail)
    }

    private fun resolveParamsTail(params: AstParamTail) {
        if (params is AstParamTail.None) return

        params as AstParamTail.Data
        register((params.id as AstId.Data).text)
        resolveParamsTail(params.next)
    }

    private fun resolveVariableDeclaration(variableDeclaration: AstVariableDeclaration): Boolean {
        val result = resolveExpression(variableDeclaration.expr)

        register((variableDeclaration.id as AstId.Data).text)

        return result
    }

    private fun resolveExpression(expr: AstExpr): Boolean {
        expr as AstExpr.Data

        return resolveTerm(expr.term) && resolveExpressionTail(expr.tail)
    }

    private fun resolveExpressionTail(exprTail: AstExprTail): Boolean {
        if (exprTail is AstExprTail.EndOfTail) return true

        exprTail as AstExprTail.Data

        return resolveTerm(exprTail.term) && resolveExpressionTail(exprTail.next)
    }

    private fun resolveIdentifier(id: AstId): Boolean = lookup((id as AstId.Data).text)

    private fun resolveIfStatement(ifStatement: AstIfStmt): Boolean {
        val a = resolveCondition(ifStatement.condition)
        createSymbolTableStack()
        val b = resolveBody(ifStatement.body)
        popSymbolTableStack()

        return a && b
    }

    private fun resolveWhileLoop(whileLoop: AstWhileLoop): Boolean {
        val a = resolveCondition(whileLoop.condition)
        createSymbolTableStack()
        val b = resolveBody(whileLoop.body)
        popSymbolTableStack()

        return a && b
    }

    private fun resolveCondition(condition: AstCondition): Boolean {
        return resolveTerm(condition.leftTerm) && resolveTerm(condition.rightTerm)
    }

    private fun resolveBody(body: AstBody): Boolean {
        body as AstBody.Data

        return body.lines.all {
            resolveLine(it)
        }
    }

    private fun resolveTerm(term: AstTerm): Boolean {
        term as AstTerm.Data<*>

        return when (term.value) {
            is AstId -> {
                lookup((term.value as AstId.Data).text)
            }
            is AstFuncCall -> {
                lookup(((term.value.id) as AstId.Data).text)
            }
            is AstConstant -> true
            else -> {
                throw Exception("invalid")
            }
        }
    }

    private fun lookup(value: String): Boolean = scopes.any { it.contains(value) }
    private fun register(value: String) = scopes.peekLast().add(value)
    private fun createSymbolTableStack() = scopes.add(mutableSetOf<String>())
    private fun popSymbolTableStack() = scopes.pop()
}
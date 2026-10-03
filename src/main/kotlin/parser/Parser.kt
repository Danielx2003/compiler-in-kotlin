package org.example.parser

import dev.forkhandles.result4k.Failure
import dev.forkhandles.result4k.Success
import dev.forkhandles.result4k.map
import dev.forkhandles.result4k.onFailure
import org.example.lexer.LexToken
import org.example.lexer.LexTokenType

class Parser(
    private val tokens: List<LexToken>
) {
    var curIdx = 0

    fun parse(): List<AstLine> {
        val result = mutableListOf<AstLine>()

        while (!match(LexTokenType.LEX_TOKEN_EOF)) {
            result.add(parseLine())
        }

        return result
    }

    private fun parseEquals() {
        if (match(LexTokenType.LEX_TOKEN_EQUAL))
            consume()
        else throw Exception("got ${tokens[curIdx].type} wanted equals")
    }

    private fun parseExpression(): AstExpr {
        val term = parseTerm()
        val tail = parseExpressionTail()

        if (tail is AstExprTail.EOF) { return AstExpr.EOF }
        return AstExpr.Data(
            term,
            tail
        )
    }

    private fun parseExpressionTail(): AstExprTail {
        if (match(LexTokenType.LEX_TOKEN_ADD)) {
            return AstExprTail.Data(
                parseOp(),
                parseTerm(),
                parseExpressionTail()
            )
        } else {
            return AstExprTail.EndOfTail
        }
    }

    private fun parseVariableDeclaration(): AstVariableDeclaration {
        if (match(LexTokenType.LEX_TOKEN_TYPE)) {
            // Type.fromToken (yields string, int etc)
            consume()
            val id = parseIdentifier()
            parseEquals()
            val expr = parseExpression()

            return AstVariableDeclaration(
                AstType.INT,
                id,
                expr
            )
        }
        else {
            throw Exception("parseVariableDeclaration(): Unexpected token type: ${tokens[curIdx].type}")
        }
    }

    private fun parseLine(): AstLine {
        return when (tokens[curIdx].type) {
            LexTokenType.LEX_TOKEN_IF -> {
                consume()
                AstLine.Data<AstIfStmt>(parseIf())
            }
            LexTokenType.LEX_TOKEN_TYPE -> {
                when (peek(2)) {
                    is LexToken.EqualToken -> {
                        val variableDeclaration = parseVariableDeclaration()
                        parseTerminator()
                        AstLine.Data<AstVariableDeclaration>(variableDeclaration)
                    }
                    is LexToken.PunctuatorToken.OpenBracketToken -> {
                        AstLine.Data<AstFunctionDeclaration>(parseFunctionDeclaration())
                    }
                    else -> { throw Exception("parseLine: Expected Token = Type. Unexpected token type ${tokens[curIdx].type}") }
                }
            }
            LexTokenType.LEX_TOKEN_IDENTIFIER -> {
                when (peek(1)) {
                    is LexToken.EqualToken -> {
                        val assignment = parseAssignment()
                        parseTerminator()
                        AstLine.Data<AstAssignment>(assignment)
                    }
                    is LexToken.PunctuatorToken.OpenBracketToken -> {
                        val funcCall = parseFuncCall()
                        parseTerminator()
                        AstLine.Data(funcCall)
                    }
                    else -> throw Exception("parseLine ID is not implemented")
                }
            }
            LexTokenType.LEX_TOKEN_RETURN -> {
                consume()
                val returnToken = AstLine.Data<AstReturn>(AstReturn(parseExpression()))
                parseTerminator()
                returnToken
            }
            LexTokenType.LEX_TOKEN_WHILE -> {
                consume()
                AstLine.Data(parseWhile())
            }
            else -> throw Exception("Unexpected token ${tokens[curIdx].type}")
        }
    }

    private fun parseAssignment(): AstAssignment {
        if (notMatch(LexTokenType.LEX_TOKEN_IDENTIFIER)) {
            throw Exception("parseAssignment(): Expected identifier, got ${tokens[curIdx].type}")
        }

        val identifier = parseIdentifier()
        when (identifier) {
            is AstId.Data -> { }
            is AstId.EOF -> return AstAssignment.EOF
            else -> { throw Exception("do cleanup in parseAssignment()") }
        }

        parseEquals()

        val expression = parseExpression()
        when (expression) {
            is AstExpr.Data -> {}
            is AstExpr.EOF -> return AstAssignment.EOF
            else -> throw Exception("parseAssignment(): do cleanup from expression failure")
        }

        return AstAssignment.Data(identifier, expression)
    }

    private fun parseFunctionDeclaration(): AstFunctionDeclaration {
        if (notMatch(LexTokenType.LEX_TOKEN_TYPE)) {
            consume()
            throw Exception("do cleanup in parseFunctionDeclaration")
        }

        val type = AstType.fromToken(cur()).map { it }.onFailure { return AstFunctionDeclaration.Error }
        consume()

        if (notMatch(LexTokenType.LEX_TOKEN_IDENTIFIER)) {
            throw Exception("do cleanup in parseFunctionDeclaration")
        }

        val id = parseIdentifier()

        if (notMatch(LexTokenType.LEX_TOKEN_OPEN_BRACKET)) {
            throw Exception("do cleanup in parseFunctionDeclaration")
        }

        consume()
        var params: AstParam = AstParam.None

        if (notMatch(LexTokenType.LEX_TOKEN_CLOSE_BRACKET)) {
            // means we have function params as: '(' SOME_TOKEN
            params = parseParams()
        }

        if (notMatch(LexTokenType.LEX_TOKEN_CLOSE_BRACKET)) {
            throw Exception("do cleanup in parseFunctionDeclaration")
        }

        consume()

        return when (val body = parseBody()) {
            is AstBody.Data -> {
                AstFunctionDeclaration.Data(
                    type,
                    id,
                    params,
                    body
                )
            }
            is AstBody.EOF -> {
                AstFunctionDeclaration.EOF
            }
        }
    }

    private fun parseTerminator() {
        if (match(LexTokenType.LEX_TOKEN_SEMI_COLON)) {
            consume()
            return
        }
        // do a while
    }

    private fun parseArgs(): AstArg {
        if (notMatch(LexTokenType.LEX_TOKEN_IDENTIFIER)
            && notMatch(LexTokenType.LEX_TOKEN_CONSTANT)) {
            throw Exception("do cleanup in parseArgs")
        }

        val term = parseTerm()

        return AstArg.Data(term, parseArgsTail())
    }

    private fun parseArgsTail(): AstArgTail {
        if (notMatch(LexTokenType.LEX_TOKEN_COMMA)) {
            return AstArgTail.None
        }

        // comma ','
        consume()

        if (notMatch(LexTokenType.LEX_TOKEN_IDENTIFIER)
            && notMatch(LexTokenType.LEX_TOKEN_CONSTANT)) {
            throw Exception("parse args tail expected id or constant")
        }

        val term = parseTerm()
        return AstArgTail.Data(term, parseArgsTail())
    }

    private fun parseParams(): AstParam {
        if (notMatch(LexTokenType.LEX_TOKEN_TYPE)) {
            throw Exception("wanted type: do cleanup in parseParams")
        }

        consume()

        val id = parseIdentifier()
        when (id) {
            is AstId.Error -> return AstParam.Error
            is AstId.EOF -> return AstParam.EOF
            else -> { }
        }

        return AstParam.Data(
            AstType.INT,
            id,
            parseAstParamTail()
        )
    }

    private fun parseAstParamTail(): AstParamTail {
        if (notMatch(LexTokenType.LEX_TOKEN_COMMA)) {
            return AstParamTail.None
        }

        // consume ','
        consume()

        val type = parseType()
        when (type) {
            AstType.ERROR -> return AstParamTail.Error
            else -> { }
        }

        val identifier = parseIdentifier()
        when (identifier) {
            is AstId.Error -> return AstParamTail.Error
            is AstId.EOF -> return AstParamTail.EOF
            else -> { }
        }

        return AstParamTail.Data(type, identifier, parseAstParamTail())
    }

    private fun parseType(): AstType =
        when (val type = AstType.fromToken(tokens[curIdx])) {
            is Success -> {
                consume()
                return type.value
            }
            is Failure -> return AstType.ERROR
        }

    private fun parseIf(): AstIfStmt {
        return when (tokens[curIdx].type) {
            LexTokenType.LEX_TOKEN_OPEN_BRACKET -> {
                consume()

                AstIfStmt(parseCondition(), parseBody())
            }
            else -> {
                throw Exception("Unexpected token ${tokens[curIdx].type}")
                // do the error handling
            }
        }
    }

    private fun parseWhile(): AstWhileLoop {
        return when (tokens[curIdx].type) {
            LexTokenType.LEX_TOKEN_OPEN_BRACKET -> {
                consume()

                AstWhileLoop(parseCondition(), parseBody())
            }
            else -> {
                throw Exception("Unexpected token for while ${tokens[curIdx].type}")
                // do the error handling
            }
        }
    }

    private fun parseCondition(): AstCondition {
        // we want a wrapper which has a .Failed or similar to return
        val leftTerm = parseTerm()
        val operator = parseOp()
        val rightTerm = parseTerm()

        if (leftTerm == null
                    || operator == null || rightTerm == null) {
            // do cleanup
            throw Exception("Unexpected token ${tokens[curIdx].type}")
        }

        if (notMatch(LexTokenType.LEX_TOKEN_CLOSE_BRACKET)) { // do smth
        }
        consume()


        return AstCondition(
            leftTerm,
            rightTerm,
            operator,
        )
    }

    private fun parseBody(): AstBody {
        val lines: MutableList<AstLine> = mutableListOf()

        if (match(LexTokenType.LEX_TOKEN_OPEN_SCOPE)) {
            val numLines = (cur() as LexToken.PunctuatorToken.OpenScopeToken).numLines
            consume()

            for (i in 1..numLines) { lines.add(parseLine()) }
        }

        return when (cur()) {
            is LexToken.PunctuatorToken.CloseScopeToken -> {
                consume()
                AstBody.Data(lines)
            }
            else -> {
                if (match(LexTokenType.LEX_TOKEN_EOF)) { return AstBody.EOF }
                throw Exception("handle bad case")
            }
        }
    }

    private fun parseOp(): AstOpType {
        val res = AstOpType.fromToken(cur())
        consume()
        return res
    }

    private fun parseTerm(): AstTerm {
        return when (tokens[curIdx].type) {
            LexTokenType.LEX_TOKEN_IDENTIFIER -> {
                if (peek().type == LexTokenType.LEX_TOKEN_OPEN_BRACKET) {
                    AstTerm.Data<AstFuncCall>(parseFuncCall())
                } else {
                    AstTerm.Data<AstId>(parseIdentifier())
                }
            }
            LexTokenType.LEX_TOKEN_CONSTANT -> {
                AstTerm.Data<AstConstant>(parseConstant())
            }
            // do cleanup on else
            else -> throw Exception("Unexpected token ${tokens[curIdx].type}")
        }
    }

    private fun parseConstant(): AstConstant {
        if (notMatch(LexTokenType.LEX_TOKEN_CONSTANT)) {
            throw Exception("Expected constant token ${tokens[curIdx].type}")

        }

        val token = tokens[curIdx] as LexToken.ConstantToken
        consume()
        return AstConstant.Data(
            token.value.toInt()
        )
    }

    private fun parseIdentifier(): AstId {
        return when (val token = cur()) {
            is LexToken.IdentifierToken -> {
                val result = AstId.Data(token.value)
                consume()

                result
            }
            else -> {
                AstId.Error
            }
        }

    }

    private fun parseFuncCall(): AstFuncCall {
        if (notMatch(LexTokenType.LEX_TOKEN_IDENTIFIER)) {
            throw Exception ("parseFuncCall: Expected Id, got ${tokens[curIdx].type}")
        }

        val name = parseIdentifier()

        if (notMatch(LexTokenType.LEX_TOKEN_OPEN_BRACKET)) {
            throw Exception ("parseFuncCall: Expected OpenBracket, got ${tokens[curIdx].type}")
        }

        // consumes '('
        consume()

        val args =
            if (notMatch(LexTokenType.LEX_TOKEN_CLOSE_BRACKET)) parseArgs()
            else {
                consume()
                AstArg.None
            }

        if (notMatch(LexTokenType.LEX_TOKEN_CLOSE_BRACKET)) {
            throw Exception ("parseFuncCall: Expected CloseBracket, got ${tokens[curIdx].type}")
        }
        // consumes ')'
        consume()


        return AstFuncCall(name, args)
    }

    private fun cur(): LexToken = tokens[curIdx]
    private fun peek(n: Int = 1): LexToken = tokens[curIdx+n]
    private fun match(type: LexTokenType, n: Int = 0): Boolean = tokens[curIdx+n].type == type
    private fun notMatch(type: LexTokenType): Boolean = tokens[curIdx].type != type
    private fun consume() = curIdx++
}
package parser

import org.example.lexer.LexToken
import org.example.parser.Parser
import org.junit.jupiter.api.Test

class ParserAcceptanceTest {
    @Test
    fun `parse variable declaration`() {
        val tokens = listOf(
            LexToken.TypeToken("int"),
            LexToken.IdentifierToken("x"),
            LexToken.EqualToken(),
            LexToken.ConstantToken("1"),
            LexToken.PunctuatorToken.SemiColonToken(),
            LexToken.EOFToken(),
        )

        val parser = Parser(tokens)

        parser.parse()
    }

    @Test
    fun `parse if statement`() {
        val tokens = listOf(
            LexToken.IfToken(),
            LexToken.PunctuatorToken.OpenBracketToken(),
            LexToken.IdentifierToken("x"),
            LexToken.EquivToken(),
            LexToken.ConstantToken("1"),
            LexToken.PunctuatorToken.CloseBracketToken(),
            LexToken.PunctuatorToken.OpenScopeToken(),
            LexToken.PunctuatorToken.CloseScopeToken(),
            LexToken.EOFToken()
        )

        val parser = Parser(tokens)

        parser.parse()
    }

    @Test
    fun `parse variable declaration to expression`() {
        val tokens = listOf(
            LexToken.TypeToken("int"),
            LexToken.IdentifierToken("x"),
            LexToken.EqualToken(),
            LexToken.ConstantToken("1"),
            LexToken.AddToken(),
            LexToken.ConstantToken("2"),
            LexToken.PunctuatorToken.SemiColonToken(),
            LexToken.EOFToken(),
        )

        val parser = Parser(tokens)

        parser.parse()
    }

    @Test
    fun `parse variable declaration to function call`() {
        val tokens = listOf(
            LexToken.TypeToken("int"),
            LexToken.IdentifierToken("x"),
            LexToken.EqualToken(),
            LexToken.IdentifierToken("add"),
            LexToken.PunctuatorToken.OpenBracketToken(),
            LexToken.ConstantToken("1"),
            LexToken.PunctuatorToken.CommaToken(),
            LexToken.IdentifierToken("y"),
            LexToken.PunctuatorToken.CloseBracketToken(),
            LexToken.PunctuatorToken.SemiColonToken(),
            LexToken.EOFToken(),
        )

        val parser = Parser(tokens)
        parser.parse()
    }

    @Test
    fun `parse variable re-assignment to constant`() {
        val tokens = listOf(
            LexToken.IdentifierToken("x"),
            LexToken.EqualToken(),
            LexToken.ConstantToken("1"),
            LexToken.PunctuatorToken.SemiColonToken(),
            LexToken.EOFToken(),
        )

        val parser = Parser(tokens)
        parser.parse()
    }

    @Test
    fun `parse variable re-assignment to function call`() {
        val tokens = listOf(
            LexToken.IdentifierToken("x"),
            LexToken.EqualToken(),
            LexToken.IdentifierToken("add"),
            LexToken.PunctuatorToken.OpenBracketToken(),
            LexToken.ConstantToken("1"),
            LexToken.PunctuatorToken.CommaToken(),
            LexToken.IdentifierToken("y"),
            LexToken.PunctuatorToken.CloseBracketToken(),
            LexToken.PunctuatorToken.SemiColonToken(),
            LexToken.EOFToken()
        )

        val parser = Parser(tokens)
        parser.parse()
    }
}
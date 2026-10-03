package lexer

import org.example.lexer.LexToken
import org.example.lexer.Lexer
import org.example.reader.StreamReader
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.Arguments
import org.junit.jupiter.params.provider.MethodSource
import java.util.stream.Stream

class LexerAcceptanceTest {
    private val lexer = Lexer()

    @ParameterizedTest
    @MethodSource("lexerDataProvider")
    fun `test lexer`(input: String, expectedOutput: List<LexToken>) {
        val stream = StreamReader(input)

        val actualOutput = lexer.lex(stream)
        assertEquals(expectedOutput, actualOutput)
    }

    companion object {
        @JvmStatic
        fun lexerDataProvider(): Stream<Arguments> {
            return Stream.of(
                Arguments.of(
                    "int x = 1;",
                    listOf(
                        LexToken.TypeToken("int"),
                        LexToken.IdentifierToken("x"),
                        LexToken.EqualToken(),
                        LexToken.ConstantToken("1"),
                        LexToken.PunctuatorToken.SemiColonToken(),
                        LexToken.EOFToken(),
                    )
                ),
                Arguments.of(
                    "int x = 5 + 4;",
                    listOf(
                        LexToken.TypeToken("int"),
                        LexToken.IdentifierToken("x"),
                        LexToken.EqualToken(),
                        LexToken.ConstantToken("5"),
                        LexToken.AddToken("+"),
                        LexToken.ConstantToken("4"),
                        LexToken.PunctuatorToken.SemiColonToken(),
                        LexToken.EOFToken(),
                    )
                ),
                Arguments.of(
                    """
                        if (x == 1) {
                        }
                    """.trimIndent(),
                    listOf(
                        LexToken.IfToken(),
                        LexToken.PunctuatorToken.OpenBracketToken(),
                        LexToken.IdentifierToken("x"),
                        LexToken.EquivToken(),
                        LexToken.ConstantToken("1"),
                        LexToken.PunctuatorToken.CloseBracketToken(),
                        LexToken.PunctuatorToken.OpenScopeToken(),
                        LexToken.PunctuatorToken.CloseScopeToken(),
                        LexToken.EOFToken(),
                    )
                ),
                Arguments.of(
                    """
                        if (x == 1) {
                    """.trimIndent(),
                    listOf(
                        LexToken.IfToken(),
                        LexToken.PunctuatorToken.OpenBracketToken(),
                        LexToken.IdentifierToken("x"),
                        LexToken.EquivToken(),
                        LexToken.ConstantToken("1"),
                        LexToken.PunctuatorToken.CloseBracketToken(),
                        LexToken.PunctuatorToken.OpenScopeToken(),
                        LexToken.EOFToken(),
                    )
                ),
                Arguments.of(
                    """
                        if (x == 1) {
                            int y = 1;
                        }
                    """.trimIndent(),
                    listOf(
                        LexToken.IfToken(),
                        LexToken.PunctuatorToken.OpenBracketToken(),
                        LexToken.IdentifierToken("x"),
                        LexToken.EquivToken(),
                        LexToken.ConstantToken("1"),
                        LexToken.PunctuatorToken.CloseBracketToken(),
                        LexToken.PunctuatorToken.OpenScopeToken(),
                        LexToken.TypeToken("int"),
                        LexToken.IdentifierToken("y"),
                        LexToken.EqualToken(),
                        LexToken.ConstantToken("1"),
                        LexToken.PunctuatorToken.SemiColonToken(),
                        LexToken.PunctuatorToken.CloseScopeToken(),
                        LexToken.EOFToken(),
                    )
                ),
                Arguments.of(
                    """
                        void add(int x, int y) {
                            return x + y;
                        }
                        add(1, 2);
                    """.trimIndent(),
                    listOf(
                        LexToken.TypeToken("void"),
                        LexToken.IdentifierToken("add"),
                        LexToken.PunctuatorToken.OpenBracketToken(),
                        LexToken.TypeToken("int"),
                        LexToken.IdentifierToken("x"),
                        LexToken.PunctuatorToken.CommaToken(),
                        LexToken.TypeToken("int"),
                        LexToken.IdentifierToken("y"),
                        LexToken.PunctuatorToken.CloseBracketToken(),
                        LexToken.PunctuatorToken.OpenScopeToken(),
                        LexToken.ReturnToken(),
                        LexToken.IdentifierToken("x"),
                        LexToken.AddToken(),
                        LexToken.IdentifierToken("y"),
                        LexToken.PunctuatorToken.SemiColonToken(),
                        LexToken.PunctuatorToken.CloseScopeToken(),
                        LexToken.IdentifierToken("add"),
                        LexToken.PunctuatorToken.OpenBracketToken(),
                        LexToken.ConstantToken("1"),
                        LexToken.PunctuatorToken.CommaToken(),
                        LexToken.ConstantToken("2"),
                        LexToken.PunctuatorToken.CloseBracketToken(),
                        LexToken.PunctuatorToken.SemiColonToken(),
                        LexToken.EOFToken(),
                    )
                ),
                Arguments.of(
                    """
                        while (x == 1) {
                            int y = 1;
                        }
                    """.trimIndent(),
                    listOf(
                        LexToken.WhileToken(),
                        LexToken.PunctuatorToken.OpenBracketToken(),
                        LexToken.IdentifierToken("x"),
                        LexToken.EquivToken(),
                        LexToken.ConstantToken("1"),
                        LexToken.PunctuatorToken.CloseBracketToken(),
                        LexToken.PunctuatorToken.OpenScopeToken(),
                        LexToken.TypeToken("int"),
                        LexToken.IdentifierToken("y"),
                        LexToken.EqualToken(),
                        LexToken.ConstantToken("1"),
                        LexToken.PunctuatorToken.SemiColonToken(),
                        LexToken.PunctuatorToken.CloseScopeToken(),
                        LexToken.EOFToken(),
                    )
                )
            )
        }
    }
}
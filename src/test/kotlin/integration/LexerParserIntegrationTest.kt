package integration

import org.example.lexer.Lexer
import org.example.parser.*
import org.example.reader.StreamReader
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.DynamicTest
import org.junit.jupiter.api.TestFactory

class LexerParserIntegrationTest {

    @TestFactory
    fun parserTests() = cases.map { case ->
        DynamicTest.dynamicTest(case.name) {
            val tokens = Lexer().lex(StreamReader(case.source))
            val result = Parser(tokens).parse()
            assertEquals(case.expected, result)
        }
    }
}

data class ParserTestCase(
    val name: String,
    val source: String,
    val expected: List<AstLine>
)

private val cases = listOf(
    ParserTestCase(
        name = "simple if",
        source = "if (x == 5) { int y = 1; }",
        expected = listOf(
            AstLine.Data<AstIfStmt>(
                AstIfStmt(
                    AstCondition(
                        AstTerm.Data(AstId.Data("x")),
                        AstTerm.Data(AstConstant.Data(5)),
                        AstOpType.AstOpEquiv
                    ),
                    AstBody.Data(listOf(
                        AstLine.Data<AstVariableDeclaration>(
                            AstVariableDeclaration(
                                AstType.INT,
                                AstId.Data("y"),
                                AstExpr.Data(AstTerm.Data(AstConstant.Data(1)), AstExprTail.EndOfTail)
                            )
                        )
                    ))
                )
            )
        )
    ),
    ParserTestCase(
        name = "variable declaration to constant",
        source = "int x = 1;",
        expected = listOf(
            AstLine.Data<AstVariableDeclaration>(
                AstVariableDeclaration(
                    type = AstType.INT,
                    id = AstId.Data("x"),
                    expr = AstExpr.Data(
                        term = AstTerm.Data<AstConstant>(AstConstant.Data(1)),
                        tail = AstExprTail.EndOfTail
                    ),
                )
            )
        )
    ),
    ParserTestCase(
        name = "variable declaration to function call",
        source = "int x = add(1, 2);",
        expected = listOf(
            AstLine.Data<AstVariableDeclaration>(
                AstVariableDeclaration(
                    type = AstType.INT,
                    id = AstId.Data("x"),
                    expr = AstExpr.Data(
                        term = AstTerm.Data<AstFuncCall>(
                            AstFuncCall(
                                id = AstId.Data("add"),
                                args = AstArg.Data(
                                    term = AstTerm.Data<AstConstant>(AstConstant.Data(1)),
                                    tail = AstArgTail.Data(
                                        term = AstTerm.Data<AstConstant>(AstConstant.Data(2)),
                                        next = AstArgTail.None
                                    )
                                )
                            )
                        ),
                        tail = AstExprTail.EndOfTail
                    ),
                )
            )
        )
    ),
    ParserTestCase(
        name = "variable declaration to addition expression",
        source = "int x = 1 + 2;",
        expected = listOf(
            AstLine.Data<AstVariableDeclaration>(
                AstVariableDeclaration(
                    type = AstType.INT,
                    id = AstId.Data("x"),
                    expr = AstExpr.Data(
                        term = AstTerm.Data<AstConstant>(AstConstant.Data(1)),
                        tail = AstExprTail.Data(
                            op = AstOpType.AstOpAdd,
                            term = AstTerm.Data<AstConstant>(AstConstant.Data(2)),
                            next = AstExprTail.EndOfTail
                        )
                    )
                )
            )
        )
    ),
    ParserTestCase(
        name = "function declaration",
        source = "void add(int x, int y) { int z = 1; }",
        expected = listOf(
            AstLine.Data<AstFunctionDeclaration>(
                AstFunctionDeclaration.Data(
                    returnType = AstType.VOID,
                    id = AstId.Data("add"),
                    params = AstParam.Data(
                        type = AstType.INT,
                        id = AstId.Data("x"),
                        tail = AstParamTail.Data(
                            type = AstType.INT,
                            id = AstId.Data("y"),
                            next = AstParamTail.None
                        )
                    ),
                    body = AstBody.Data(
                        lines = listOf(
                            AstLine.Data<AstVariableDeclaration>(
                                AstVariableDeclaration(
                                    type = AstType.INT,
                                    id = AstId.Data("z"),
                                    expr = AstExpr.Data(
                                        term = AstTerm.Data<AstConstant>(AstConstant.Data(1)),
                                        tail = AstExprTail.EndOfTail
                                    )
                                )
                            )
                        )
                    )
                )
            )
        )
    ),
    ParserTestCase(
        name = "function declaration body with multiple lines",
        source = "void add(int x, int y) { int z = 1; int a = 2; }",
        expected = listOf(
            AstLine.Data<AstFunctionDeclaration>(
                AstFunctionDeclaration.Data(
                    returnType = AstType.VOID,
                    id = AstId.Data("add"),
                    params = AstParam.Data(
                        type = AstType.INT,
                        id = AstId.Data("x"),
                        tail = AstParamTail.Data(
                            type = AstType.INT,
                            id = AstId.Data("y"),
                            next = AstParamTail.None
                        )
                    ),
                    body = AstBody.Data(
                        lines = listOf(
                            AstLine.Data<AstVariableDeclaration>(
                                AstVariableDeclaration(
                                    type = AstType.INT,
                                    id = AstId.Data("z"),
                                    expr = AstExpr.Data(
                                        term = AstTerm.Data<AstConstant>(AstConstant.Data(1)),
                                        tail = AstExprTail.EndOfTail
                                    )
                                )
                            ),
                            AstLine.Data<AstVariableDeclaration>(
                                AstVariableDeclaration(
                                    type = AstType.INT,
                                    id = AstId.Data("a"),
                                    expr = AstExpr.Data(
                                        term = AstTerm.Data<AstConstant>(AstConstant.Data(2)),
                                        tail = AstExprTail.EndOfTail
                                    )
                                )
                            )
                        )
                    )
                )
            )
        )
    ),
    ParserTestCase(
        name = "function declaration with return type",
        source = "int add(int x, int y) { return x + y; }",
        expected = listOf(
            AstLine.Data<AstFunctionDeclaration>(
                AstFunctionDeclaration.Data(
                    returnType = AstType.INT,
                    id = AstId.Data("add"),
                    params = AstParam.Data(
                        type = AstType.INT,
                        id = AstId.Data("x"),
                        tail = AstParamTail.Data(
                            type = AstType.INT,
                            id = AstId.Data("y"),
                            next = AstParamTail.None
                        )
                    ),
                    body = AstBody.Data(
                        lines = listOf(
                            AstLine.Data<AstReturn>(
                                AstReturn(
                                    AstExpr.Data(
                                        term = AstTerm.Data<AstId>(AstId.Data("x")),
                                        tail = AstExprTail.Data(
                                            op = AstOpType.AstOpAdd,
                                            term = AstTerm.Data<AstId>(AstId.Data("y")),
                                            next = AstExprTail.EndOfTail
                                        )
                                    )
                                )
                            )
                        )
                    )
                )
            )
        )
    ),
    ParserTestCase(
        name = "call function with constant parameters",
        source = """
            void add(int x, int y) {
                return x + y;
            }
            add(1, 2);
        """.trimIndent(),
        expected = listOf(
            AstLine.Data(
                AstFunctionDeclaration.Data(
                    returnType = AstType.VOID,
                    id = AstId.Data("add"),
                    params = AstParam.Data(
                        type = AstType.INT,
                        id = AstId.Data("x"),
                        tail = AstParamTail.Data(
                            type = AstType.INT,
                            id = AstId.Data("y"),
                            next = AstParamTail.None
                        )
                    ),
                    body = AstBody.Data(
                        lines = listOf(
                            AstLine.Data(
                                AstReturn(
                                    expr = AstExpr.Data(
                                        term = AstTerm.Data(
                                            AstId.Data("x")
                                        ),
                                        tail = AstExprTail.Data(
                                            term = AstTerm.Data(
                                                AstId.Data("y")
                                            ),
                                            op = AstOpType.AstOpAdd,
                                            next = AstExprTail.EndOfTail
                                        )
                                    )
                                )
                            )
                        )
                    )
                )
            ),
            AstLine.Data(
                AstFuncCall(
                    id = AstId.Data("add"),
                    args = AstArg.Data(
                        term = AstTerm.Data(AstConstant.Data(1)),
                        tail = AstArgTail.Data(
                            term = AstTerm.Data(AstConstant.Data(2)),
                            next = AstArgTail.None
                        )
                    )
                )
            )
        )
    ),
    ParserTestCase(
        name = "simple while",
        source = "while (x == 5) { int y = 1; }",
        expected = listOf(
            AstLine.Data(
                AstWhileLoop(
                    AstCondition(
                        AstTerm.Data(AstId.Data("x")),
                        AstTerm.Data(AstConstant.Data(5)),
                        AstOpType.AstOpEquiv
                    ),
                    AstBody.Data(listOf(
                        AstLine.Data(
                            AstVariableDeclaration(
                                AstType.INT,
                                AstId.Data("y"),
                                AstExpr.Data(AstTerm.Data(AstConstant.Data(1)), AstExprTail.EndOfTail)
                            )
                        )
                    ))
                )
            )
        )
    ),
)
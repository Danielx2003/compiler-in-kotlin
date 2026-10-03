package scope

import integration.ParserTestCase
import org.example.parser.*
import org.example.scope.ScopeResolver
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.DynamicTest
import org.junit.jupiter.api.TestFactory

class ScopeResolverAcceptanceTest {

    @TestFactory
    fun scopeResolverTests() = cases.map { case ->
        DynamicTest.dynamicTest(case.name) {
            val result = ScopeResolver(case.source).resolve()
            
            assertEquals(case.expected, result)
        }
    }

}

data class ScopeResolverTestCase(
    val name: String,
    val source: List<AstLine>,
    val expected: Boolean
)



private val cases = listOf(
    ScopeResolverTestCase(
        // "if (x == 5) { int y = 1; }",
        name = "if condition using unresolved variable",
        source = listOf(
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
        ),
        expected = false
    ),
    ScopeResolverTestCase(
        // "int x = 1; if (x == 5) { int y = 1; }",
        name = "if condition using resolved variable",
        source = listOf(
            AstLine.Data<AstVariableDeclaration>(
                AstVariableDeclaration(
                    type = AstType.INT,
                    id = AstId.Data("x"),
                    expr = AstExpr.Data(
                        term = AstTerm.Data<AstConstant>(AstConstant.Data(1)),
                        tail = AstExprTail.EndOfTail
                    ),
                )
            ),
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
        ),
        expected = true
    ),
    ScopeResolverTestCase(
        // "int x = add(1, y);",
        name = "variable declaration to function call with identifier arg",
        source = listOf(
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
                                        term = AstTerm.Data<AstId>(AstId.Data("y")),
                                        next = AstArgTail.None
                                    )
                                )
                            )
                        ),
                        tail = AstExprTail.EndOfTail
                    ),
                )
            )
        ),
        expected = false
    ),
    ScopeResolverTestCase(
        // "int x = 1 + y;",
        name = "variable declaration to addition expression with identifiers",
        source = listOf(
            AstLine.Data<AstVariableDeclaration>(
                AstVariableDeclaration(
                    type = AstType.INT,
                    id = AstId.Data("x"),
                    expr = AstExpr.Data(
                        term = AstTerm.Data<AstConstant>(AstConstant.Data(1)),
                        tail = AstExprTail.Data(
                            op = AstOpType.AstOpAdd,
                            term = AstTerm.Data<AstId>(AstId.Data("y")),
                            next = AstExprTail.EndOfTail
                        )
                    )
                )
            )
        ),
        expected = false
    ),
    ScopeResolverTestCase(
        // "int y = 2; int x = 1 + y;",
        name = "variable declaration to addition expression with identifiers scoped",
        source = listOf(
            AstLine.Data<AstVariableDeclaration>(
                AstVariableDeclaration(
                    type = AstType.INT,
                    id = AstId.Data("y"),
                    expr = AstExpr.Data(
                        term = AstTerm.Data<AstConstant>(AstConstant.Data(2)),
                        tail = AstExprTail.EndOfTail
                        )
                    )
                ),
            AstLine.Data<AstVariableDeclaration>(
                AstVariableDeclaration(
                    type = AstType.INT,
                    id = AstId.Data("x"),
                    expr = AstExpr.Data(
                        term = AstTerm.Data<AstConstant>(AstConstant.Data(1)),
                        tail = AstExprTail.Data(
                            op = AstOpType.AstOpAdd,
                            term = AstTerm.Data<AstId>(AstId.Data("y")),
                            next = AstExprTail.EndOfTail
                        )
                    )
                )
            )
        ),
        expected = true
    ),
    ScopeResolverTestCase(
        // "void add(int x, int y) { int z = 1; }",
        name = "function declaration",
        source = listOf(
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
        ),
        expected = true
    ),
    ScopeResolverTestCase(
        // "void add(int x, int y) { int z = 1; int a = 2; }",
        name = "function declaration body with multiple lines",
        source = listOf(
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
        ),
        expected = true
    ),
    ScopeResolverTestCase(
        // "int add(int x, int y) { return z + y; }",
        name = "function declaration with return type using unresolved identifier",
        source = listOf(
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
                                        term = AstTerm.Data<AstId>(AstId.Data("z")),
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
        ),
        expected = false
    ),
    ScopeResolverTestCase(
        // "int add(int x, int y) { int z = 12; return z + y; }",
        name = "function declaration with return type using resolved identifiers",
        source = listOf(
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
                            AstLine.Data<AstVariableDeclaration>(
                                AstVariableDeclaration(
                                    type = AstType.INT,
                                    id = AstId.Data("z"),
                                    expr = AstExpr.Data(
                                        term = AstTerm.Data<AstConstant>(AstConstant.Data(12)),
                                        tail = AstExprTail.EndOfTail
                                    )
                                )
                            ),
                            AstLine.Data<AstReturn>(
                                AstReturn(
                                    AstExpr.Data(
                                        term = AstTerm.Data<AstId>(AstId.Data("z")),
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
        ),
        expected = true
    ),
    ScopeResolverTestCase(
        // "int z = 12; int add(int x, int y) { return z + y; }",
        name = "can use variable in parent scope inside function body",
        source = listOf(
            AstLine.Data<AstVariableDeclaration>(
                AstVariableDeclaration(
                    type = AstType.INT,
                    id = AstId.Data("z"),
                    expr = AstExpr.Data(
                        term = AstTerm.Data<AstConstant>(AstConstant.Data(12)),
                        tail = AstExprTail.EndOfTail
                    )
                )
            ),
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
                                        term = AstTerm.Data<AstId>(AstId.Data("z")),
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
        ),
        expected = true
    ),
    ScopeResolverTestCase(
        name = "simple while with no condition id pre-defined",
        // while (x == 5) { int y = 1; }
        source = listOf(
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
        ),
        expected = false
    ),
    ScopeResolverTestCase(
        name = "simple while",
        // int x = 1; while (x == 5) { int y = 1; }
        source = listOf(
            AstLine.Data(
                AstVariableDeclaration(
                    AstType.INT,
                    AstId.Data("x"),
                    AstExpr.Data(
                        AstTerm.Data(AstConstant.Data(1)),
                        AstExprTail.EndOfTail
                    )
                )
            ),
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
        ),
        expected = true
    ),
)
package ir

import org.example.ir.Ir
import org.example.ir.IrItem
import org.example.ir.IrOp
import org.example.ir.IrTerm
import org.example.parser.*
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.DynamicTest
import org.junit.jupiter.api.TestFactory

class IrAcceptanceTest {

    @TestFactory
    fun irTests() = cases.map { case ->
        DynamicTest.dynamicTest(case.name) {
            val result = Ir().generate(case.source)
            assertEquals(case.expected, result)
        }
    }

}

data class IrTestCase(
    val name: String,
    val source: List<AstLine>,
    val expected: List<IrItem>
)

private val cases = listOf(
    IrTestCase(
        // "int y = 1 + 2;",
        name = "simple variable declaration to constant",
        source = listOf(
            AstLine.Data(
                AstVariableDeclaration(
                    type = AstType.INT,
                    id = AstId.Data("y"),
                    expr = AstExpr.Data(
                        term = AstTerm.Data(AstConstant.Data(1)),
                        tail = AstExprTail.Data(
                            AstOpType.AstOpAdd,
                            AstTerm.Data(AstConstant.Data(2)),
                            AstExprTail.EndOfTail
                        )
                    )
                )
            ),
        ),
        expected = listOf(
            IrItem.Assign(
                lhs = IrTerm.Temp(0),
                left = IrTerm.Constant(1),
                right = IrTerm.Constant(2),
                op = IrOp.Add,
            ),
            IrItem.Assign(
                lhs = IrTerm.Identifier("y"),
                left = IrTerm.Temp(0),
                right = IrTerm.None,
                op = IrOp.None
            )
        )
    ),
    IrTestCase(
        // "int x = 1; if (x == 5) { int y = 1; }",
        name = "if condition with equiv",
        source = listOf(
            AstLine.Data(
                AstVariableDeclaration(
                    type = AstType.INT,
                    id = AstId.Data("x"),
                    expr = AstExpr.Data(
                        term = AstTerm.Data(AstConstant.Data(1)),
                        tail = AstExprTail.EndOfTail
                        )
                    )
                ),
            AstLine.Data(
                AstIfStmt(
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
        expected = listOf(
            IrItem.Assign(
                lhs = IrTerm.Identifier("x"),
                left = IrTerm.Constant(1),
                right = IrTerm.None,
                op = IrOp.None
            ),
            IrItem.Assign(
                lhs = IrTerm.Temp(0),
                left = IrTerm.Identifier("x"),
                right = IrTerm.Constant(5),
                op = IrOp.Equiv,
            ),
            IrItem.Jump.NotEqual(
                left = IrTerm.Temp(0),
                right = IrTerm.Label(0),
            ),
            IrItem.Assign(
                lhs = IrTerm.Identifier("y"),
                left = IrTerm.Constant(1),
                right = IrTerm.None,
                op = IrOp.None
            ),
            IrItem.Label(
                IrTerm.Label(0)
            )
        )
    ),
    IrTestCase(
        // "int x = 1 + 2 + 3 + 4",
        name = "variable declaration with expr tail",
        source = listOf(
            AstLine.Data(
                AstVariableDeclaration(
                    type = AstType.INT,
                    id = AstId.Data("x"),
                    expr = AstExpr.Data(
                        term = AstTerm.Data(AstConstant.Data(1)),
                        tail = AstExprTail.Data(
                            op = AstOpType.AstOpAdd,
                            term = AstTerm.Data(AstConstant.Data(2)),
                            next = AstExprTail.Data(
                                op = AstOpType.AstOpAdd,
                                term = AstTerm.Data(AstConstant.Data(3)),
                                next =  AstExprTail.Data(
                                    op = AstOpType.AstOpAdd,
                                    term = AstTerm.Data(AstConstant.Data(4)),
                                    next = AstExprTail.EndOfTail
                                )
                            )
                        )
                    )
                )
            )
        ),
        expected = listOf(
            IrItem.Assign(
                IrTerm.Temp(0),
                IrTerm.Constant(3),
                IrTerm.Constant(4),
                IrOp.Add
            ),
            IrItem.Assign(
                IrTerm.Temp(1),
                IrTerm.Constant(2),
                IrTerm.Temp(0),
                IrOp.Add
            ),
            IrItem.Assign(
                IrTerm.Temp(2),
                IrTerm.Constant(1),
                IrTerm.Temp(1),
                IrOp.Add
            ),
            IrItem.Assign(
                IrTerm.Identifier("x"),
                IrTerm.Temp(2),
                IrTerm.None,
                IrOp.None
            )
        )

    ),
    IrTestCase(
        // "void add(int x, int y) { int z = 1; }",
        name = "function declaration",
        source = listOf(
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
                                AstVariableDeclaration(
                                    type = AstType.INT,
                                    id = AstId.Data("z"),
                                    expr = AstExpr.Data(
                                        term = AstTerm.Data(AstConstant.Data(1)),
                                        tail = AstExprTail.EndOfTail
                                    )
                                )
                            )
                        )
                    )
                )
            )
        ),
        expected = listOf(
            IrItem.FunctionName(
                name = IrTerm.Identifier("add"),
            ),
            IrItem.Params(
                params = listOf(
                    IrTerm.Identifier("x"),
                    IrTerm.Identifier("y"),
                )
            ),
            IrItem.Assign(
                IrTerm.Identifier("z"),
                IrTerm.Constant(1),
                IrTerm.None,
                IrOp.None
            ),
            IrItem.Return.Void
        )
    ),
    IrTestCase(
        // "void add(int x, int y) { int z = 1; int a = 2; }",
        name = "function declaration body with multiple lines",
        source = listOf(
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
                                AstVariableDeclaration(
                                    type = AstType.INT,
                                    id = AstId.Data("z"),
                                    expr = AstExpr.Data(
                                        term = AstTerm.Data(AstConstant.Data(1)),
                                        tail = AstExprTail.EndOfTail
                                    )
                                )
                            ),
                            AstLine.Data(
                                AstVariableDeclaration(
                                    type = AstType.INT,
                                    id = AstId.Data("a"),
                                    expr = AstExpr.Data(
                                        term = AstTerm.Data(AstConstant.Data(2)),
                                        tail = AstExprTail.EndOfTail
                                    )
                                )
                            )
                        )
                    )
                )
            )
        ),
        expected = listOf(
            IrItem.FunctionName(
                name = IrTerm.Identifier("add"),
            ),
            IrItem.Params(
                params = listOf(
                    IrTerm.Identifier("x"),
                    IrTerm.Identifier("y"),
                )
            ),
            IrItem.Assign(
                IrTerm.Identifier("z"),
                IrTerm.Constant(1),
                IrTerm.None,
                IrOp.None
            ),
            IrItem.Assign(
                IrTerm.Identifier("a"),
                IrTerm.Constant(2),
                IrTerm.None,
                IrOp.None
            ),
            IrItem.Return.Void
        )
    ),
    IrTestCase(
        // "int add(int x, int y) { int z = 12; return z + y; }",
        name = "function declaration with return type using resolved identifiers",
        source = listOf(
            AstLine.Data(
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
                            AstLine.Data(
                                AstVariableDeclaration(
                                    type = AstType.INT,
                                    id = AstId.Data("z"),
                                    expr = AstExpr.Data(
                                        term = AstTerm.Data(AstConstant.Data(12)),
                                        tail = AstExprTail.EndOfTail
                                    )
                                )
                            ),
                            AstLine.Data(
                                AstReturn(
                                    AstExpr.Data(
                                        term = AstTerm.Data(AstId.Data("z")),
                                        tail = AstExprTail.Data(
                                            op = AstOpType.AstOpAdd,
                                            term = AstTerm.Data(AstId.Data("y")),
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
        expected = listOf(
            IrItem.FunctionName(
                name = IrTerm.Identifier("add"),
            ),
            IrItem.Params(
                params = listOf(
                    IrTerm.Identifier("x"),
                    IrTerm.Identifier("y"),
                )
            ),
            IrItem.Assign(
                IrTerm.Identifier("z"),
                IrTerm.Constant(12),
                IrTerm.None,
                IrOp.None
            ),
            IrItem.Assign(
                IrTerm.Temp(0),
                IrTerm.Identifier("z"),
                IrTerm.Identifier("y"),
                IrOp.Add
            ),
            IrItem.Return.Data(
                IrTerm.Temp(0),
                IrTerm.None,
                IrOp.None
            )
        )
    ),
    IrTestCase(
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
        expected = listOf(
            IrItem.Assign(
                IrTerm.Identifier("z"),
                IrTerm.Constant(12),
                IrTerm.None,
                IrOp.None
            ),
            IrItem.FunctionName(
                name = IrTerm.Identifier("add"),
            ),
            IrItem.Params(
                params = listOf(
                    IrTerm.Identifier("x"),
                    IrTerm.Identifier("y"),
                )
            ),
            IrItem.Assign(
                IrTerm.Temp(0),
                IrTerm.Identifier("z"),
                IrTerm.Identifier("y"),
                IrOp.Add
            ),
            IrItem.Return.Data(
                IrTerm.Temp(0),
                IrTerm.None,
                IrOp.None
            )
        )
    ),
    IrTestCase(
        name = "call function with constant parameters",
        /*
            int add(int x, int y) {
                return x + y;
            }
            add(1, 2);
         */
        source = listOf(
            AstLine.Data(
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
        ),
        expected = listOf(
            IrItem.FunctionName(
                name = IrTerm.Identifier("add"),
            ),
            IrItem.Params(
                params = listOf(
                    IrTerm.Identifier("x"),
                    IrTerm.Identifier("y"),
                )
            ),
            IrItem.Assign(
                lhs = IrTerm.Temp(0),
                left = IrTerm.Identifier("x"),
                right = IrTerm.Identifier("y"),
                op = IrOp.Add
            ),
            IrItem.Return.Data(
                IrTerm.Temp(0),
                IrTerm.None,
                IrOp.None
            ),
            IrItem.Args(
                args = listOf(
                    IrTerm.Constant(1),
                    IrTerm.Constant(2),
                )
            ),
            IrItem.FunctionCall(
                name = IrTerm.Identifier("add"),
            ),
        )
    ),
    IrTestCase(
        name = "no function return statement still emits a return item",
        /*
            void add(int x, int y) {
                int z = 1;
            }
            add(1, 2);
         */
        source = listOf(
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
                                AstVariableDeclaration(
                                    type = AstType.INT,
                                    id = AstId.Data("z"),
                                    expr = AstExpr.Data(
                                        term = AstTerm.Data(
                                            AstConstant.Data(1)
                                        ),
                                        tail = AstExprTail.EndOfTail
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
        ),
        expected = listOf(
            IrItem.FunctionName(
                name = IrTerm.Identifier("add"),
            ),
            IrItem.Params(
                params = listOf(
                    IrTerm.Identifier("x"),
                    IrTerm.Identifier("y"),
                )
            ),
            IrItem.Assign(
                lhs = IrTerm.Identifier("z"),
                left = IrTerm.Constant(1),
                right = IrTerm.None,
                op = IrOp.None
            ),
            IrItem.Return.Void,
            IrItem.Args(
                args = listOf(
                    IrTerm.Constant(1),
                    IrTerm.Constant(2),
                )
            ),
            IrItem.FunctionCall(
                name = IrTerm.Identifier("add"),
            ),
        )
    ),
    IrTestCase(
        // "int x = 1; while (x == 5) { int y = 1; }",
        name = "while condition with equiv",
        source = listOf(
            AstLine.Data(
                AstVariableDeclaration(
                    type = AstType.INT,
                    id = AstId.Data("x"),
                    expr = AstExpr.Data(
                        term = AstTerm.Data(AstConstant.Data(1)),
                        tail = AstExprTail.EndOfTail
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
        expected = listOf(
            IrItem.Assign(
                lhs = IrTerm.Identifier("x"),
                left = IrTerm.Constant(1),
                right = IrTerm.None,
                op = IrOp.None
            ),
            IrItem.Label(IrTerm.Label(0)),
            IrItem.Assign(
                lhs = IrTerm.Temp(0),
                left = IrTerm.Identifier("x"),
                right = IrTerm.Constant(5),
                op = IrOp.Equiv,
            ),
            IrItem.Jump.NotEqual(
                left = IrTerm.Temp(0),
                right = IrTerm.Label(1),
            ),
            IrItem.Assign(
                lhs = IrTerm.Identifier("y"),
                left = IrTerm.Constant(1),
                right = IrTerm.None,
                op = IrOp.None
            ),
            IrItem.Jump.Unconditional(
                to = IrTerm.Label(0)
            ),
            IrItem.Label(
                IrTerm.Label(1)
            )
        )
    ),
)
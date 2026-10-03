package asm.yasm

import org.example.asm.generator.YasmGenerator
import org.example.ir.IrItem
import org.example.ir.IrOp
import org.example.ir.IrTerm
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.DynamicTest
import org.junit.jupiter.api.TestFactory

class YasmGeneratorAcceptanceTest {

    @TestFactory
    fun scopeResolverTests() = cases.map { case ->
        DynamicTest.dynamicTest(case.name) {
            val result = YasmGenerator().generate(case.source)

            assertEquals(case.expected, result)
        }
    }

}

data class AsmGeneratorTestCase(
    val name: String,
    val source: List<IrItem>,
    val expected: String
)

private val cases = listOf(
    AsmGeneratorTestCase(
        // "int x = 1;",
        name = "simple variable declaration to constant",
        source = listOf(
            IrItem.Assign(
                lhs = IrTerm.Identifier("x"),
                left = IrTerm.Constant(1),
                right = IrTerm.None,
                op = IrOp.None
            )
        ),
        expected = """
            global _start
            section .data
            section .text
            _start:
            push rbp
            mov rbp, rsp
            sub rsp, 32
            mov rax, 1
            mov [rsp-8], rax
        """.trimIndent()
    ),
    AsmGeneratorTestCase(
        // "int x = 1; if (x == 2) { int y = 3; }",
        name = "if condition with equiv",
        source = listOf(
            IrItem.Assign(
                lhs = IrTerm.Identifier("x"),
                left = IrTerm.Constant(1),
                right = IrTerm.None,
                op = IrOp.None
            ),
            IrItem.Assign(
                lhs = IrTerm.Temp(0),
                left = IrTerm.Identifier("x"),
                right = IrTerm.Constant(2),
                op = IrOp.Equiv,
            ),
            IrItem.Jump.NotEqual(
                left = IrTerm.Temp(0),
                right = IrTerm.Label(0),
            ),
            IrItem.Assign(
                lhs = IrTerm.Identifier("y"),
                left = IrTerm.Constant(3),
                right = IrTerm.None,
                op = IrOp.None
            ),
            IrItem.Label(
                value = IrTerm.Label(0)
            )
        ),
        expected = """
            global _start
            section .data
            section .text
            _start:
            push rbp
            mov rbp, rsp
            sub rsp, 32
            mov rax, 1
            mov [rsp-8], rax
            mov rax, 2
            cmp rax, [rsp-8]
            jne L0
            mov rax, 3
            mov [rsp-16], rax
            L0:
        """.trimIndent()
    ),
    AsmGeneratorTestCase(
        // "int x = 1 + 2 + 3 + 4",
        name = "variable declaration with expr tail",
        source = listOf(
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
        ),
        expected = """
           global _start
           section .data
           section .text
           _start:
           push rbp
           mov rbp, rsp
           sub rsp, 32
           mov rax, 4
           add rax, 3
           mov [rsp-8], rax
           mov rax, [rsp-8]
           add rax, 2
           mov [rsp-16], rax
           mov rax, [rsp-16]
           add rax, 1
           mov [rsp-24], rax
           mov rax, [rsp-24]
           mov [rsp-32], rax
        """.trimIndent()
    ),
    AsmGeneratorTestCase(
        // "void add(int x, int y) { int z = y; }",
        name = "function declaration",
        source = listOf(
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
                IrTerm.Identifier("y"),
                IrTerm.None,
                IrOp.None
            )
        ),
        expected = """
            global _start
            section .data
            section .text
            _start:
            push rbp
            mov rbp, rsp
            sub rsp, 32
            add:
            mov [rsp-8], rdi
            mov [rsp-16], rsi
            mov rax, [rsp-16]
            mov [rsp-24], rax
        """.trimIndent()
    ),
    AsmGeneratorTestCase(
        // "void add(int x, int y) { int z = 1; int a = 12; }",
        name = "function declaration body with multiple lines",
        source = listOf(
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
                IrTerm.Identifier("y"),
                IrTerm.None,
                IrOp.None
            ),
            IrItem.Assign(
                IrTerm.Identifier("a"),
                IrTerm.Constant(12),
                IrTerm.None,
                IrOp.None
            )
        ),
        expected = """
            global _start
            section .data
            section .text
            _start:
            push rbp
            mov rbp, rsp
            sub rsp, 32
            add:
            mov [rsp-8], rdi
            mov [rsp-16], rsi
            mov rax, [rsp-16]
            mov [rsp-24], rax
            mov rax, 12
            mov [rsp-32], rax
        """.trimIndent()
    ),
    AsmGeneratorTestCase(
        // "int add(int x, int y) { int z = 12; return z + y; }",
        name = "function declaration with return type using resolved identifiers",
        source = listOf(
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
        ),
        expected = """
            global _start
            section .data
            section .text
            _start:
            push rbp
            mov rbp, rsp
            sub rsp, 32
            add:
            mov [rsp-8], rdi
            mov [rsp-16], rsi
            mov rax, 12
            mov [rsp-24], rax
            mov rax, [rsp-16]
            add rax, [rsp-24]
            mov [rsp-32], rax
            mov rax, [rsp-32]
            ret
        """.trimIndent()
    ),
    AsmGeneratorTestCase(
        name = "call function with constant parameters",
        /*
            void add(int x, int y) {
                return x + y;
            }
            add(1, 2);
         */
        source = listOf(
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
                name = IrTerm.Identifier("add")
            ),
        ),
        expected = """
            global _start
            section .data
            section .text
            _start:
            push rbp
            mov rbp, rsp
            sub rsp, 32
            add:
            mov [rsp-8], rdi
            mov [rsp-16], rsi
            mov rax, [rsp-16]
            add rax, [rsp-8]
            mov [rsp-24], rax
            mov rax, [rsp-24]
            ret
            mov rdi, 1
            mov rsi, 2
            call add
        """.trimIndent()
    ),
    AsmGeneratorTestCase(
        name = "call function with constant parameters",
        /*
            void add(int x, int y) {
                add(1, 2);
            }
            add(3, 4);
            add(5, 6);
         */
        source = listOf(
            IrItem.FunctionName(
                name = IrTerm.Identifier("add"),
            ),
            IrItem.Params(
                params = listOf(
                    IrTerm.Identifier("x"),
                    IrTerm.Identifier("y"),
                )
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
            IrItem.Return.Void,
            IrItem.Args(
                args = listOf(
                    IrTerm.Constant(3),
                    IrTerm.Constant(4),
                )
            ),
            IrItem.FunctionCall(
                name = IrTerm.Identifier("add")
            ),
            IrItem.Args(
                args = listOf(
                    IrTerm.Constant(5),
                    IrTerm.Constant(6),
                )
            ),
            IrItem.FunctionCall(
                name = IrTerm.Identifier("add")
            ),
        ),
        expected = """
            global _start
            section .data
            section .text
            _start:
            push rbp
            mov rbp, rsp
            sub rsp, 32
            add:
            mov [rsp-8], rdi
            mov [rsp-16], rsi
            mov rdi, 1
            mov rsi, 2
            call add
            ret
            mov rdi, 3
            mov rsi, 4
            call add
            mov rdi, 5
            mov rsi, 6
            call add
        """.trimIndent()
    ),
    AsmGeneratorTestCase(
        // "int x = 1; while (x == 2) { int y = 3; }",
        name = "while condition with equiv",
        source =  listOf(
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
                right = IrTerm.Constant(2),
                op = IrOp.Equiv,
            ),
            IrItem.Jump.NotEqual(
                left = IrTerm.Temp(0),
                right = IrTerm.Label(1),
            ),
            IrItem.Assign(
                lhs = IrTerm.Identifier("y"),
                left = IrTerm.Constant(3),
                right = IrTerm.None,
                op = IrOp.None
            ),
            IrItem.Jump.Unconditional(
                to = IrTerm.Label(0)
            ),
            IrItem.Label(
                IrTerm.Label(1)
            )
        ),
        expected = """
            global _start
            section .data
            section .text
            _start:
            push rbp
            mov rbp, rsp
            sub rsp, 32
            mov rax, 1
            mov [rsp-8], rax
            L0:
            mov rax, 2
            cmp rax, [rsp-8]
            jne L1
            mov rax, 3
            mov [rsp-16], rax
            jmp L0
            L1:
        """.trimIndent()
    ),
)
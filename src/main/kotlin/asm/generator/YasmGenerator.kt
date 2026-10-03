package org.example.asm.generator

import org.example.ir.IrItem
import org.example.ir.IrOp
import org.example.ir.IrTerm
import java.io.File

class YasmGenerator: AsmGenerator {

    private var offset: Int = 8
    private var argRegister: Int = 0
    private val argRegisters = listOf(
        YasmRegister.RDI,
        YasmRegister.RSI,
        YasmRegister.RDX,
        YasmRegister.RCX,
        YasmRegister.R8,
        YasmRegister.R9
    )

    private val offsets: MutableMap<Any, Int> = mutableMapOf()
    private var file = File("output.asm")

    override fun generate(ir: List<IrItem>): String {
        file.writeText("""
            global _start
            section .data
            section .text
            _start:
            push rbp
            mov rbp, rsp
            sub rsp, 32
        """.trimIndent())

        ir.forEach { generateItem(it) }
        return file.readText()
    }

    private fun generateItem(item: IrItem) {
        when (item) {
            is IrItem.Assign -> generateAssign(item)
            is IrItem.Jump -> generateJump(item)
            is IrItem.Label -> generateLabel(item)
            is IrItem.FunctionName -> generateFunctionName(item)
            is IrItem.Params -> generateParams(item)
            is IrItem.Return -> generateReturn(item)
            is IrItem.Args -> generateFunctionArgs(item)
            is IrItem.FunctionCall -> generateFunctionCall(item)
            else -> throw Exception("unknown item type $item")
        }
    }

    private fun generateJump(jump: IrItem.Jump) {
        when (jump) {
            is IrItem.Jump.NotEqual -> generateConditional(jump)
            is IrItem.Jump.Unconditional ->
                createInstructionTermRegister(YasmInstruction.JMP, jump.to, YasmRegister.NULL)
        }
    }

    private fun generateFunctionArgs(item: IrItem.Args) {
        item.args.forEach {
            createFunctionArg(it)
        }
        argRegister = 0
    }

    private fun generateFunctionCall(item: IrItem.FunctionCall) {
        file.appendText("\ncall ${item.name.value}")
    }

    private fun generateReturn(item: IrItem.Return) {
        if (item is IrItem.Return.Data)
            createInstructionRegisterTerm(YasmInstruction.MOV, YasmRegister.RAX, item.left)

        createReturn()
    }

    private fun generateParams(item: IrItem.Params) {
        item.params.forEach { param ->
            registerTerm(param)
            createInstructionTermRegister(YasmInstruction.MOV, param, nextFreeRegister())
        }
        argRegister = 0
    }

    private fun generateFunctionName(item: IrItem.FunctionName) {
        createFunctionName(item.name)
    }

    private fun generateLabel(item: IrItem.Label) {
        createLabel(item.value)
    }

    private fun generateConditional(item: IrItem.Jump.NotEqual) {
        createInstructionTermRegister(YasmInstruction.JNE, item.right, YasmRegister.NULL)
    }

    private fun generateAssign(item: IrItem.Assign) {
        when (item.op) {
            IrOp.None -> {
                createInstructionRegisterTerm(YasmInstruction.MOV, YasmRegister.RAX, item.left)
                registerTerm(item.lhs)
                createInstructionTermRegister(YasmInstruction.MOV, item.lhs, YasmRegister.RAX)
            }
            IrOp.Add -> {
                createInstructionRegisterTerm(YasmInstruction.MOV, YasmRegister.RAX, item.right)
                createInstructionRegisterTerm(YasmInstruction.ADD, YasmRegister.RAX, item.left)
                registerTerm(item.lhs)
                createInstructionTermRegister(YasmInstruction.MOV, item.lhs, YasmRegister.RAX)
            }

            IrOp.Equiv -> {
                createInstructionRegisterTerm(YasmInstruction.MOV, YasmRegister.RAX, item.right)
                createInstructionRegisterTerm(YasmInstruction.CMP, YasmRegister.RAX, item.left)
            }
            else -> {}
        }

    }

    private fun registerTerm(term: IrTerm) {
        when (term) {
            is IrTerm.Temp -> {
                if (!offsets.containsKey(term.value))
                offsets[term.value] = offset
                offset += 8
            }
            is IrTerm.Identifier -> {
                if (!offsets.containsKey(term.value))
                offsets[term.value] = offset
                offset += 8
            }
            else -> {}
        }
    }

    private fun createInstructionRegisterTerm(
        instruction: YasmInstruction,
        register: YasmRegister,
        term: IrTerm
    ) {
        file.appendText("\n${instruction.value} ${register.value}, ${termToRegister(term)}")
    }

    private fun createInstructionTermRegister(
        instruction: YasmInstruction,
        term: IrTerm,
        register: YasmRegister,
    ) {
        file.appendText("\n${instruction.value} ${termToRegister(term)}")
        if (register != YasmRegister.NULL) file.appendText(", ${register.value}")
    }

    private fun createLabel(label: IrTerm.Label) {
        file.appendText("\nL${label.value}:")
    }

    private fun createFunctionName(name: IrTerm.Identifier) {
        file.appendText("\n${name.value}:")
    }

    private fun createReturn() {
        file.appendText("\nret")
    }

    private fun createFunctionArg(arg: IrTerm) {
        createInstructionRegisterTerm(YasmInstruction.MOV, nextFreeRegister(), arg)
    }

    private fun termToRegister(term: IrTerm): String {
        return when (term) {
            is IrTerm.Identifier -> "[rsp-${offsets[term.value]}]"
            is IrTerm.Temp -> "[rsp-${offsets[term.value]}]"
            is IrTerm.Constant -> "${term.value}"
            is IrTerm.Label -> "L${term.value}"
            else -> throw Exception("unknown term type $term")
        }
    }

    private fun nextFreeRegister(): YasmRegister {
        return argRegisters[argRegister++]
    }
}

enum class YasmInstruction(val value: String) {
    MOV("mov"),
    ADD("add"),
    CMP("cmp"),
    JNE("jne"),
    JMP("jmp"),
    NULL("");
}

enum class YasmRegister(val value: String) {
    NULL(""),
    RAX("rax"),
    RDI("rdi"),
    RSI("rsi"),
    RDX("rdx"),
    RCX("rcx"),
    R8("r8"),
    R9("r9")
}
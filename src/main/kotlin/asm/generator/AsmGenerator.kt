package org.example.asm.generator

import org.example.ir.IrItem

interface AsmGenerator {

    fun generate(ir: List<IrItem>): String

}
package org.example.ir

import org.example.parser.*

class Ir {

    private var temp = 0
    private var label = 0
    private val items: MutableList<IrItem> = mutableListOf()

    fun generate(lines: List<AstLine>): List<IrItem> {
        println("---\n")
        lines.forEach { irLine(it) }

        return items
    }

    private fun irLine(line: AstLine) {
        line as AstLine.Data<*>

        when (line.value) {
            is AstVariableDeclaration -> irVariableDeclaration(line.value)
            is AstIfStmt -> irIfStatement(line.value)
            is AstFunctionDeclaration -> irFunctionDeclaration(line.value)
            is AstReturn -> irReturn(line.value)
            is AstFuncCall -> irFunctionCall(line.value)
            is AstWhileLoop -> irWhileLoop(line.value)
            else -> throw Exception("ir line does not handle ${line.value::class}")
        }
    }

    private fun irFunctionCall(call: AstFuncCall) {
        items.add(IrItem.Args(
            argsIdsOf(call.args).map { it.toIr() }
        ))

        items.add(IrItem.FunctionCall(
            name = call.id.toIr()
        ))
    }

    private fun argsIdsOf(args: AstArg): List<AstTerm> {
        if (args is AstArg.None) return emptyList()

        args as AstArg.Data

        return buildList {
            add(args.term)
            addAll(argTailIdsOf(args.tail))
        }
    }

    private fun argTailIdsOf(tail: AstArgTail): List<AstTerm> {
        if (tail is AstArgTail.None) return emptyList()

        tail as AstArgTail.Data

        return buildList {
            add(tail.term)
            addAll(argTailIdsOf(tail.next))
        }
    }

    private fun irReturn(ret: AstReturn) {
        val exprTerm = irExpression(ret.expr)

        val item = IrItem.Return.Data(
            exprTerm,
            IrTerm.None,
            IrOp.None
        )
        items.add(item)
    }

    private fun irFunctionDeclaration(function: AstFunctionDeclaration) {
        function as AstFunctionDeclaration.Data

        val name = IrItem.FunctionName(function.id.toIr())
        items.add(name)

        val paramsItem = IrItem.Params(
            paramIdsOf(function.params).map { it.toIr() }
        )

        items.add(paramsItem)

        function.body as AstBody.Data
        function.body.lines.forEach { irLine(it) }

        if (function.returnType == AstType.VOID)
            items.add(IrItem.Return.Void)
    }

    private fun paramIdsOf(params: AstParam): List<AstId> {
        if (params is AstParam.None) return emptyList()

        params as AstParam.Data

        return buildList {
            add(params.id)
            addAll(paramTailIdsOf(params.tail))
        }
    }

    private fun paramTailIdsOf(tail: AstParamTail): List<AstId> {
        if (tail is AstParamTail.None) return emptyList()

        tail as AstParamTail.Data

        return buildList {
            add(tail.id)
            addAll(paramTailIdsOf(tail.next))
        }
    }

    private fun irIfStatement(ifStatement: AstIfStmt) {
        val conditionTemp = irCondition(ifStatement.condition)

        val label = IrTerm.Label(label++)

        val item = IrItem.Jump.NotEqual(
            left = conditionTemp,
            right = label,
        )
        items.add(item)

        ifStatement.body as AstBody.Data
        ifStatement.body.lines.forEach { irLine(it) }

        irCreateLabel(label)
    }

    private fun irWhileLoop(loop: AstWhileLoop) {
        val unconditional = IrItem.Label(IrTerm.Label(label++))
        items.add(unconditional)

        val conditionTemp = irCondition(loop.condition)

        val label = IrTerm.Label(label++)

        val item = IrItem.Jump.NotEqual(
            left = conditionTemp,
            right = label,
        )
        items.add(item)

        loop.body as AstBody.Data
        loop.body.lines.forEach { irLine(it) }

        items.add(IrItem.Jump.Unconditional(unconditional.value))

        irCreateLabel(label)
    }

    private fun irCondition(condition: AstCondition): IrTerm {
        val localTemp = IrTerm.Temp(temp++)

        val item = IrItem.Assign(
            localTemp,
            condition.leftTerm.toIr(),
            condition.rightTerm.toIr(),
            condition.op.toIr()
        )
        items.add(item)

        return localTemp
    }

    private fun irVariableDeclaration(variable: AstVariableDeclaration) {
        val exprTerm = irExpression(variable.expr)

        val item = IrItem.Assign(
            variable.id.toIr(),
            exprTerm,
            IrTerm.None,
            IrOp.None
        )
        items.add(item)

    }

    private fun irExpression(expr: AstExpr): IrTerm {
        expr as AstExpr.Data

        if (expr.tail != AstExprTail.EndOfTail) {
            val tailTemp = irExpressionTail(expr.tail)
            val localTemp = IrTerm.Temp(temp++)
            val item = IrItem.Assign(
                localTemp,
                expr.term.toIr(),
                tailTemp,
                (expr.tail as AstExprTail.Data).op.toIr()
            )
            items.add(item)

            return localTemp
        } else {
            return expr.term.toIr()
        }
    }

    private fun irExpressionTail(tail: AstExprTail): IrTerm {
        if (tail is AstExprTail.EndOfTail) return IrTerm.None

        tail as AstExprTail.Data

        if (tail.next is AstExprTail.EndOfTail) {
            return tail.term.toIr()
        }

        val tailTerm = irExpressionTail(tail.next)

        val tempVariable = IrTerm.Temp(temp++)

        val item = IrItem.Assign(
            tempVariable,
            tail.term.toIr(),
            tailTerm,
            tail.op.toIr()
        )
        items.add(item)

        return tempVariable
    }

    private fun irCreateLabel(label: IrTerm.Label) {
        items.add(
            IrItem.Label(
                label,
            )
        )
    }

    private fun AstTerm.toIr(): IrTerm {
        this as AstTerm.Data<*>

        return when (this.value) {
            is AstId -> {
                IrTerm.Identifier(
                    (this.value as AstId.Data).text
                )
            }
            is AstConstant  -> {
                IrTerm.Constant(
                    (this.value as AstConstant.Data).value
                )
            }
            else -> throw Exception("Unknown mapping of ${this.value::class} to IrTerm")
        }
    }

    private fun AstOpType.toIr(): IrOp {
        return when (this) {
            AstOpType.AstOpEquiv -> IrOp.Equiv
            AstOpType.AstOpLessThan -> IrOp.LessThan
            AstOpType.AstOpGreaterThan -> IrOp.GreaterThan
            AstOpType.AstOpAdd -> IrOp.Add
        }
    }

    private fun AstId.toIr() = IrTerm.Identifier((this as AstId.Data).text)
}
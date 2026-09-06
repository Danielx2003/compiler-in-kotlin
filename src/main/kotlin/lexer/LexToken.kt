package org.example.lexer

sealed interface LexToken {
    fun handle(stringBuilder: StringBuilder, tokens: MutableList<LexToken>) {
        if (stringBuilder.toString().isNotBlank()) {
            val token = fromStringOrNull(stringBuilder.toString())
            if (token != null) tokens.add(token)
        }
        stringBuilder.clear()
        tokens.add(this)
    }

    data class IdentifierToken(val value: String) : LexToken {
        override fun handle(stringBuilder: StringBuilder, tokens: MutableList<LexToken>) {
            stringBuilder.append(value)
        }
    }

    data class TypeToken(val value: String): LexToken
    data class EqualToken(val value: String = "="): LexToken
    data class ConstantToken(val value: String): LexToken
    data class AddToken(val value: String = "+"): LexToken
    data class IfToken(val value: String = "if"): LexToken
    data class EquivToken(val value: String = "=="): LexToken
    data class EOFToken(val value: String = "EOF"): LexToken


    sealed interface PunctuatorToken : LexToken {
        data class SemiColonToken(val value: String = ";") : PunctuatorToken
        data class OpenBracketToken(val value: String = "(") : PunctuatorToken
        data class CloseBracketToken(val value: String = ")") : PunctuatorToken
        data class OpenScopeToken(val value: String = "{") : PunctuatorToken
        data class CloseScopeToken(val value: String = "}") : PunctuatorToken

        data class WhitespaceToken(val value: String = " "): PunctuatorToken {
            override fun handle(stringBuilder: StringBuilder, tokens: MutableList<LexToken>) {
                if (stringBuilder.toString().isNotBlank()) {
                    val token = LexToken.fromStringOrNull(stringBuilder.toString())
                    if (token != null) tokens.add(token)
                }
                stringBuilder.clear()
            }
        }

        data class NewLineToken(val value: String = "\n") : PunctuatorToken {
            override fun handle(stringBuilder: StringBuilder, tokens: MutableList<LexToken>) {
                if (stringBuilder.toString().isNotBlank()) {
                    val token = LexToken.fromStringOrNull(stringBuilder.toString())
                    if (token != null) tokens.add(token)
                }
                stringBuilder.clear()
            }
        }

        companion object {
            fun fromStringOrNull(value: String): PunctuatorToken? {
                return when (value) {
                    ";" -> SemiColonToken()
                    "(" -> OpenBracketToken()
                    ")" -> CloseBracketToken()
                    "{" -> OpenScopeToken()
                    "}" -> CloseScopeToken()
                    "\n" -> NewLineToken()
                    " " -> WhitespaceToken()
                    else -> null
                }
            }
        }
    }

    companion object {
        fun fromStringOrNull(value: String): LexToken? {
            return when (value) {
                "int" -> TypeToken("int")
                "+" -> AddToken()
                "if" -> IfToken()
                "=" -> EqualToken()
                "==" -> EquivToken()
                in "0".."9" -> ConstantToken(value)
                else -> IdentifierToken(value)
            }
        }
    }
}
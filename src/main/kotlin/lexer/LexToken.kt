package org.example.lexer

enum class LexTokenType {
    LEX_TOKEN_IDENTIFIER,
    LEX_TOKEN_TYPE,
    LEX_TOKEN_EQUAL,
    LEX_TOKEN_CONSTANT,
    LEX_TOKEN_ADD,
    LEX_TOKEN_IF,
    LEX_TOKEN_EQUIV,
    LEX_TOKEN_EOF,
    LEX_TOKEN_SEMI_COLON,
    LEX_TOKEN_OPEN_BRACKET,
    LEX_TOKEN_CLOSE_BRACKET,
    LEX_TOKEN_OPEN_SCOPE,
    LEX_TOKEN_CLOSE_SCOPE,
    LEX_TOKEN_WHITESPACE,
    LEX_TOKEN_NEW_LINE,
    LEX_TOKEN_COMMA
}

sealed interface LexToken {
    val type: LexTokenType

    fun handle(stringBuilder: StringBuilder, tokens: MutableList<LexToken>) {
        if (stringBuilder.toString().isNotBlank()) {
            val token = fromStringOrNull(stringBuilder.toString())
            if (token != null) tokens.add(token)
        }
        stringBuilder.clear()
        tokens.add(this)
    }

    data class IdentifierToken(val value: String) : LexToken {
        override val type: LexTokenType = LexTokenType.LEX_TOKEN_IDENTIFIER

        override fun handle(stringBuilder: StringBuilder, tokens: MutableList<LexToken>) {
            stringBuilder.append(value)
        }
    }

    data class TypeToken(val value: String): LexToken {
        override val type: LexTokenType = LexTokenType.LEX_TOKEN_TYPE
    }
    data class EqualToken(val value: String = "="): LexToken {
        override val type: LexTokenType = LexTokenType.LEX_TOKEN_EQUAL
    }
    data class ConstantToken(val value: String): LexToken {
        override val type: LexTokenType = LexTokenType.LEX_TOKEN_CONSTANT
    }
    data class AddToken(val value: String = "+"): LexToken {
        override val type: LexTokenType = LexTokenType.LEX_TOKEN_ADD
    }
    data class IfToken(val value: String = "if"): LexToken {
        override val type: LexTokenType = LexTokenType.LEX_TOKEN_IF
    }
    data class EquivToken(val value: String = "=="): LexToken {
        override val type: LexTokenType = LexTokenType.LEX_TOKEN_EQUIV
    }
    data class EOFToken(val value: String = "EOF"): LexToken {
        override val type: LexTokenType = LexTokenType.LEX_TOKEN_EOF
    }


    sealed interface PunctuatorToken : LexToken {
        data class SemiColonToken(val value: String = ";") : PunctuatorToken {
            override val type: LexTokenType = LexTokenType.LEX_TOKEN_SEMI_COLON
        }
        data class OpenBracketToken(val value: String = "(") : PunctuatorToken {
            override val type: LexTokenType = LexTokenType.LEX_TOKEN_OPEN_BRACKET
        }
        data class CloseBracketToken(val value: String = ")") : PunctuatorToken {
            override val type: LexTokenType = LexTokenType.LEX_TOKEN_CLOSE_BRACKET
        }
        data class OpenScopeToken(val value: String = "{") : PunctuatorToken {
            override val type: LexTokenType = LexTokenType.LEX_TOKEN_OPEN_SCOPE
        }
        data class CloseScopeToken(val value: String = "}") : PunctuatorToken {
            override val type: LexTokenType = LexTokenType.LEX_TOKEN_CLOSE_SCOPE
        }
        data class CommaToken(val value: String = ","): PunctuatorToken {
            override val type: LexTokenType = LexTokenType.LEX_TOKEN_COMMA
        }

        data class WhitespaceToken(val value: String = " "): PunctuatorToken {
            override val type: LexTokenType = LexTokenType.LEX_TOKEN_WHITESPACE

            override fun handle(stringBuilder: StringBuilder, tokens: MutableList<LexToken>) {
                if (stringBuilder.toString().isNotBlank()) {
                    val token = LexToken.fromStringOrNull(stringBuilder.toString())
                    if (token != null) tokens.add(token)
                }
                stringBuilder.clear()
            }
        }

        data class NewLineToken(val value: String = "\n") : PunctuatorToken {
            override val type: LexTokenType = LexTokenType.LEX_TOKEN_NEW_LINE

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
                    "," -> CommaToken()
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
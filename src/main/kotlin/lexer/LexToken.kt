package org.example.lexer

import java.util.Stack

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
    LEX_TOKEN_COMMA,
    LEX_TOKEN_RETURN,
    LEX_TOKEN_WHILE,
}

sealed interface LexToken {
    val type: LexTokenType

    fun handle(stringBuilder: StringBuilder, tokens: MutableList<LexToken>, scopes: Stack<Scope>) {
        if (stringBuilder.toString().isNotBlank()) {
            val token = fromStringOrNull(stringBuilder.toString())
            if (token != null) {
                tokens.add(token)
                scopes.peek().numTokens++
            }
        }
        stringBuilder.clear()
        tokens.add(this)
        scopes.peek().numTokens++
    }

    data class IdentifierToken(val value: String) : LexToken {
        override val type: LexTokenType = LexTokenType.LEX_TOKEN_IDENTIFIER

        override fun handle(stringBuilder: StringBuilder, tokens: MutableList<LexToken>, scopes: Stack<Scope>) {
            stringBuilder.append(value)
        }
    }

    data class ReturnToken(val value: String = "return"): LexToken {
        override val type: LexTokenType = LexTokenType.LEX_TOKEN_RETURN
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
    data class WhileToken(val value: String = "while"): LexToken {
        override val type: LexTokenType = LexTokenType.LEX_TOKEN_WHILE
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

            override fun handle(stringBuilder: StringBuilder, tokens: MutableList<LexToken>, scopes: Stack<Scope>) {
                super.handle(stringBuilder, tokens, scopes)
                scopes.peek().numLines++
            }
        }
        data class OpenBracketToken(val value: String = "(") : PunctuatorToken {
            override val type: LexTokenType = LexTokenType.LEX_TOKEN_OPEN_BRACKET
        }
        data class CloseBracketToken(val value: String = ")") : PunctuatorToken {
            override val type: LexTokenType = LexTokenType.LEX_TOKEN_CLOSE_BRACKET
        }
        data class OpenScopeToken(val value: String = "{") : PunctuatorToken {
            override val type: LexTokenType = LexTokenType.LEX_TOKEN_OPEN_SCOPE
            var numLines: Int = 0

            override fun handle(stringBuilder: StringBuilder, tokens: MutableList<LexToken>, scopes: Stack<Scope>) {
                if (stringBuilder.toString().isNotBlank()) {
                    val token = LexToken.fromStringOrNull(stringBuilder.toString())
                    if (token != null) {
                        tokens.add(token)
                        scopes.peek().numTokens++
                    }
                }
                stringBuilder.clear()
                tokens.add(this)

                scopes.add(Scope())
                scopes.peek().numTokens++
            }
        }
        data class CloseScopeToken(val value: String = "}") : PunctuatorToken {
            override val type: LexTokenType = LexTokenType.LEX_TOKEN_CLOSE_SCOPE

            override fun handle(stringBuilder: StringBuilder, tokens: MutableList<LexToken>, scopes: Stack<Scope>) {
                super.handle(stringBuilder, tokens, scopes)

                val openScopeToken: OpenScopeToken = tokens.get(tokens.size - scopes.peek().numTokens) as OpenScopeToken
                openScopeToken.numLines = scopes.peek().numLines
                scopes.pop()
            }
        }
        data class CommaToken(val value: String = ","): PunctuatorToken {
            override val type: LexTokenType = LexTokenType.LEX_TOKEN_COMMA
        }

        data class WhitespaceToken(val value: String = " "): PunctuatorToken {
            override val type: LexTokenType = LexTokenType.LEX_TOKEN_WHITESPACE

            override fun handle(stringBuilder: StringBuilder, tokens: MutableList<LexToken>, scopes: Stack<Scope>) {
                if (stringBuilder.toString().isNotBlank()) {
                    val token = LexToken.fromStringOrNull(stringBuilder.toString())
                    if (token != null) {
                        scopes.peek().numTokens++
                        tokens.add(token)
                    }
                }
                stringBuilder.clear()
            }
        }

        data class NewLineToken(val value: String = "\n") : PunctuatorToken {
            override val type: LexTokenType = LexTokenType.LEX_TOKEN_NEW_LINE

            override fun handle(stringBuilder: StringBuilder, tokens: MutableList<LexToken>, scopes: Stack<Scope>) {
                if (stringBuilder.toString().isNotBlank()) {
                    val token = LexToken.fromStringOrNull(stringBuilder.toString())
                    if (token != null) {
                        scopes.peek().numTokens++
                        tokens.add(token)
                    }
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
                "void" -> TypeToken("void")
                "return" -> ReturnToken()
                "+" -> AddToken()
                "if" -> IfToken()
                "=" -> EqualToken()
                "==" -> EquivToken()
                "while" -> WhileToken()
                in "0".."9" -> ConstantToken(value)
                else -> IdentifierToken(value)
            }
        }
    }
}
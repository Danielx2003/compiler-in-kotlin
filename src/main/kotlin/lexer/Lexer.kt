package org.example.lexer

import org.example.reader.Reader
import java.util.Stack

data class Scope(
    var numLines: Int = 0,
    var numTokens: Int = 0
)

class Lexer {
    val tokens = mutableListOf<LexToken>()
    val str = StringBuilder()
    val scopes = Stack<Scope>()

    fun lex(reader: Reader): List<LexToken> {
        scopes.push(Scope())

        do {
            val c = reader.next() ?: break
            val token = LexToken.PunctuatorToken.fromStringOrNull(c.toString())
            if (token != null)
                token.handle(str, tokens, scopes)
            else
                str.append(c)
        } while (true)

        tokens.add(LexToken.EOFToken())
        return tokens
    }
}
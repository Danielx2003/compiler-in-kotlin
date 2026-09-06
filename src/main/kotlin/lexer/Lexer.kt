package org.example.lexer

import org.example.reader.Reader

class Lexer {
    val tokens = mutableListOf<LexToken>()
    val str = StringBuilder()

    fun lex(reader: Reader): List<LexToken> {
        do {
            val c = reader.next() ?: break
            val token = LexToken.PunctuatorToken.fromStringOrNull(c.toString())
            if (token != null)
                token.handle(str, tokens)
            else
                str.append(c)
        } while (true)

        tokens.add(LexToken.EOFToken())
        return tokens
    }
}
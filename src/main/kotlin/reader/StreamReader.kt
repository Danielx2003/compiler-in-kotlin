package org.example.reader

class StreamReader(
    input: String
): Reader {
    private val iterator = input.iterator()
    override fun next(): Char? = if (iterator.hasNext()) iterator.next() else null
}
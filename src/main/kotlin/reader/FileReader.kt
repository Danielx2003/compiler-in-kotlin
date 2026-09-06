package org.example.reader

import java.io.File

class FileReader(
    fileName: String
): Reader {
    private val fileIterator = File(fileName).readText(Charsets.UTF_8).iterator()

    override fun next(): Char? = if (fileIterator.hasNext()) fileIterator.nextChar() else null
}
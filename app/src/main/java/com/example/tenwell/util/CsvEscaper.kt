package com.example.tenwell.util

object CsvEscaper {
    fun row(values: Iterable<Any?>): String {
        return values.joinToString(separator = ",") { escape(it?.toString().orEmpty()) }
    }

    fun row(vararg values: Any?): String = row(values.asIterable())

    fun escape(value: String): String {
        val normalized = value.replace("\r\n", "\n").replace("\r", "\n")
        val escaped = normalized.replace("\"", "\"\"")
        val mustQuote = escaped.any { it == ',' || it == '"' || it == '\n' }
        return if (mustQuote) "\"$escaped\"" else escaped
    }
}

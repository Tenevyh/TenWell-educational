package com.example.tenwell

import com.example.tenwell.util.CsvEscaper
import org.junit.Assert.assertEquals
import org.junit.Test

class CsvEscaperTest {
    @Test
    fun row_quotesCommasQuotesAndLineBreaks() {
        val row = CsvEscaper.row("Иван Иванов", "Комментарий, срочно", "Он сказал \"да\"", "line1\nline2")

        assertEquals(
            "Иван Иванов,\"Комментарий, срочно\",\"Он сказал \"\"да\"\"\",\"line1\nline2\"",
            row
        )
    }

    @Test
    fun row_convertsNullToEmptyCell() {
        assertEquals("order-1,,250.0", CsvEscaper.row("order-1", null, 250.0))
    }
}

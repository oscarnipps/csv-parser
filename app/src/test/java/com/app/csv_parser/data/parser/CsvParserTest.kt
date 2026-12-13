package com.app.csv_parser.data.parser

import com.app.csv_parser.TestData
import com.app.csv_parser.domain.model.CsvRow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.io.StringReader
import java.time.LocalDate


class CsvParserTest {

    @Test
    fun `parses the csv file into their correct values`() = runTest {
        val (result, rows) = parse(TestData.VALID_CSV)

        assertEquals(ParserResult(imported = 3, skipped = 0), result)

        assertEquals(
            CsvRow(
                id = 2,
                firstName = "Theo",
                surname = "Jansen",
                issueCount = 5,
                dateOfBirth = LocalDate.of(1978, 1, 2),
                avatarUrl = "https://api.multiavatar.com/2cdf5db9b4dee297b7.png",
            ),
            rows[0],
        )
    }

    @Test
    fun `quoted values keep commas and escaped quotes`() = runTest {
        val (_, rows) = parse(TestData.QUOTED_VALUES_CSV)

        assertEquals("Theo \"T\"", rows[0].firstName)

        assertEquals("de Vries, Jr", rows[0].surname)
    }

    @Test
    fun `skips broken rows, counts them, and keeps the good ones`() = runTest {
        val (result, rows) = parse(TestData.BROKEN_ROWS_CSV)

        assertEquals(ParserResult(imported = 2, skipped = 9), result)

        assertEquals(listOf(2L, 12L), rows.map { it.id })

        assertNull(rows[1].avatarUrl)
    }

    @Test
    fun `semicolon file, BOM, CRLF and blank lines`() = runTest {
        val (result, rows) = parse(TestData.SEMICOLON_FILE_MARKER_CRLF_CSV)

        assertEquals(ParserResult(imported = 2, skipped = 0), result)

        assertEquals(
            CsvRow(
                id = 2,
                firstName = "Theo",
                surname = "de Vries, Jr",
                issueCount = 5,
                dateOfBirth = LocalDate.of(1978, 1, 2),
                avatarUrl = null,
            ),
            rows[0],
        )

        assertEquals(4L, rows[1].id)
    }

    @Test
    fun `quoted value with line breaks is one row`() = runTest {
        val (result, rows) = parse(TestData.MULTI_LINE_CSV)

        assertEquals(ParserResult(imported = 3, skipped = 0), result)

        assertEquals("Bakker\nSmit", rows[0].surname)

        assertEquals("Boer\n\nsma", rows[2].surname)

        assertEquals(listOf(2L, 4L, 5L), rows.map { it.id }) // id = line where the row starts
    }

    @Test
    fun `missing closing quote costs only that row, the next rows are still read`() = runTest {
        val (result, rows) = parse(TestData.MISSING_CLOSING_QUOTE_CSV)

        assertEquals(ParserResult(imported = 2, skipped = 1), result)

        assertEquals(listOf("Anna", "Petra"), rows.map { it.firstName })

        assertEquals(listOf(3L, 5L), rows.map { it.id })
    }

    @Test
    fun `quote never closed until the end of the file`() = runTest {
        val (result, rows) = parse(TestData.UNCLOSED_QUOTE_AT_END_CSV)

        assertEquals(ParserResult(imported = 1, skipped = 1), result)

        assertEquals("Fiona", rows.single().firstName)
    }

    @Test
    fun `value spanning more lines than MAX_EXTRA_LINES is skipped, the next row still imports`() =
        runTest {
            val (result, rows) = parse(TestData.TOO_MANY_LINES_CSV)

            assertEquals(listOf("Fiona"), rows.map { it.firstName })

            assertEquals(1, result.imported)
        }

    @Test(expected = InvalidCsvException::class)
    fun `empty file is invalid`() = runTest {
        parse(TestData.EMPTY_CSV)
    }

    @Test
    fun `columns in a different order, with an extra column`() = runTest {
        val (result, rows) = parse(TestData.REORDERED_COLUMNS_CSV)

        assertEquals(ParserResult(imported = 1, skipped = 0), result)

        assertEquals(
            CsvRow(
                id = 2,
                firstName = "Theo",
                surname = "Jansen",
                issueCount = 5,
                dateOfBirth = LocalDate.of(1978, 1, 2),
                avatarUrl = null,
            ),
            rows[0],
        )
    }

    @Test(expected = InvalidCsvException::class)
    fun `missing required column is invalid`() = runTest {
        parse(TestData.MISSING_COLUMNS_CSV)
    }

    @Test
    fun `header only gives zero rows`() = runTest {
        val (result, _) = parse(TestData.HEADER)

        assertEquals(ParserResult(imported = 0, skipped = 0), result)
    }

    @Test
    fun `hands rows over in batches`() = runTest {
        val sizes = mutableListOf<Int>()

        CsvParser().parse(
            reader = StringReader(TestData.FIVE_ROWS_CSV),
            batchSize = 2
        ) { sizes += it.size }

        assertEquals(listOf(2, 2, 1), sizes)
    }

    private suspend fun parse(csv: String, batchSize: Int = 500): Pair<ParserResult, List<CsvRow>> {
        val rows = mutableListOf<CsvRow>()
        val result =
            CsvParser().parse(reader = StringReader(csv), batchSize = batchSize) { rows += it }
        return result to rows
    }
}
package com.app.csv_parser.data.parser

import com.app.csv_parser.domain.model.CsvRow
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import java.io.Reader
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeParseException
import javax.inject.Inject

//todo: move to separate error class
class InvalidCsvException(message: String) : Exception(message)

class CsvParser @Inject constructor() {

    suspend fun parse(
        reader: Reader,
        batchSize : Int = BATCH_SIZE,
        onBatchReady: suspend (List<CsvRow>) -> Unit,
    ): ParserResult {
        var importedRows = 0

        var skippedRows = 0

        val batch = ArrayList<CsvRow>(batchSize)

        reader.useLines { lines ->
            val iterator = lines.iterator()

            if (!iterator.hasNext()) throw InvalidCsvException("The file is empty")

            val headerLine = iterator.next().removePrefix(FILE_MARK)

            val columnSeparator =
                if (headerLine.count { it == ';' } > headerLine.count { it == ',' }) ';' else ','

            val columnHeaders =
                splitLine(headerLine, columnSeparator)?.map { it.trim().lowercase() }
                    ?: throw InvalidCsvException("The header is malformed")

            val columns =
                CsvColumn.entries.associateWith { column -> columnHeaders.indexOf(column.header.lowercase()) }

            val missingColumns = columns.filterValues { it < 0 }.keys

            if (missingColumns.isNotEmpty()) throw InvalidCsvException("Missing columns: $missingColumns")

            val linesAlreadyRead = mutableListOf<Pair<Long, String>>()

            var nextLineNumber = 2L

            fun nextLine(): Pair<Long, String>? =
                linesAlreadyRead.removeFirstOrNull() ?: if (iterator.hasNext()) {
                    val number = nextLineNumber
                    nextLineNumber += 1
                    number to iterator.next()
                } else {
                    null
                }


            while (true) {
                currentCoroutineContext().ensureActive()

                val (lineNumber, firstLine) = nextLine() ?: break

                if (firstLine.isBlank()) continue

                var row = firstLine

                var quoteCount = firstLine.count { it == '"' }

                val joinedLines = mutableListOf<Pair<Long, String>>()

                while (quoteCount % 2 == 1 && joinedLines.size < MAX_EXTRA_LINES) {
                    val next = nextLine() ?: break

                    joinedLines += next

                    row += "\n" + next.second

                    quoteCount += next.second.count { it == '"' }
                }

                val csvRow = toCsvRow(
                    lineNumber,
                    row,
                    columnSeparator,
                    columnHeaders.size,
                    columns
                )

                if (csvRow == null) {
                    skippedRows++

                    linesAlreadyRead.addAll(0, joinedLines)

                    continue
                }

                batch += csvRow

                if (batch.size == batchSize) {
                    onBatchReady(batch.toList())

                    importedRows += batch.size

                    batch.clear()
                }
            }
        }

        if (batch.isNotEmpty()) {
            onBatchReady(batch.toList())
            importedRows += batch.size
        }

        return ParserResult(importedRows, skippedRows)
    }

    private fun toCsvRow(
        lineNumber: Long,
        row: String,
        columnSeparator: Char,
        headerSize: Int,
        columns: Map<CsvColumn, Int>,
    ): CsvRow? {
        val fields = splitLine(row, columnSeparator)?.map { it.trim() } ?: return null

        if (fields.size != headerSize) return null

        fun enumValue(column: CsvColumn) = fields[columns.getValue(column)]

        return CsvRow(
            id = lineNumber,
            firstName = enumValue(CsvColumn.FIRST_NAME).ifBlank { return null },
            surname = enumValue(CsvColumn.SUR_NAME).ifBlank { return null },
            issueCount = enumValue(CsvColumn.ISSUE_COUNT).toIntOrNull()?.takeIf { it >= 0 }
                ?: return null,
            dateOfBirth = parseDate(enumValue(CsvColumn.DATE_OF_BIRTH)) ?: return null,
            avatarUrl = enumValue(CsvColumn.AVATAR).takeIf { it.startsWith("https://") }
        )
    }

    internal fun splitLine(line: String, columnSeparator: Char): List<String>? {
        val fields = mutableListOf<String>()

        val current = StringBuilder()

        var inQuotes = false

        var charIndex = 0

        while (charIndex < line.length) {
            val currentChar = line[charIndex]

            when {
                //escaped quotes inside a quote i.e "Theo ""T"" de Vries"
                inQuotes && currentChar == '"' && line.getOrNull(charIndex + 1) == '"' -> {
                    current.append('"')
                    charIndex++
                }

                //closing quote as the next char has to be the separator or nothing
                inQuotes && currentChar == '"' -> {
                    inQuotes = false
                    val nextChar = line.getOrNull(charIndex + 1)
                    if (nextChar != null && nextChar != columnSeparator) return null
                }

                inQuotes -> current.append(currentChar)

                //opening quote
                currentChar == '"' && current.isBlank() -> {
                    current.clear()
                    inQuotes = true
                }

                // stray quote
                currentChar == '"' -> return null

                currentChar == columnSeparator -> {
                    fields += current.toString()
                    current.clear()
                }

                else -> current.append(currentChar)
            }

            charIndex++
        }

        if (inQuotes) return null

        fields += current.toString()

        return fields
    }

    private fun parseDate(text: String): LocalDate? = try {
        LocalDateTime.parse(text).toLocalDate()
    } catch (e: DateTimeParseException) {
        try {
            LocalDate.parse(text)
        } catch (e: DateTimeParseException) {
            null
        }
    }

    companion object {
        const val BATCH_SIZE = 50
        const val MAX_EXTRA_LINES = 3
        const val FILE_MARK = "\uFEFF"
    }
}

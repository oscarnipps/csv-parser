package com.app.csv_parser.ui

import com.app.csv_parser.domain.model.CsvRow
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

data class CsvUiModel(
    val id: Long,
    val fullName: String,
    val dateOfBirth: String,
    val issueCount: Int,
    val imageUrl: String?,
)

private val DISPLAY_DATE_FORMAT: DateTimeFormatter = DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM)

fun CsvRow.toUiModel(dateFormatter: DateTimeFormatter = DISPLAY_DATE_FORMAT) = CsvUiModel(
    id = id,
    fullName = "$firstName $surname",
    dateOfBirth = dateOfBirth.format(dateFormatter),
    issueCount = issueCount,
    imageUrl = avatarUrl,
)
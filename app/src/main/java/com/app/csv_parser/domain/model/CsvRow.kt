package com.app.csv_parser.domain.model

import java.time.LocalDate

data class CsvRow(
    val id: Long,
    val firstName: String,
    val surname: String,
    val issueCount: Int,
    val dateOfBirth: LocalDate,
    val avatarUrl: String?,
)
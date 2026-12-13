package com.app.csv_parser.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.app.csv_parser.domain.model.CsvRow
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Entity(tableName = "csv")
data class CsvRowEntity(
    @PrimaryKey val id: Long,
    val firstName: String,
    val surname: String,
    val issueCount: Int,
    val dateOfBirth: String,
    val avatarUrl: String?,
)

private val DATE_OF_BIRTH_FORMAT: DateTimeFormatter = DateTimeFormatter.ofPattern("MM-dd-yyyy")

fun CsvRow.toEntity() = CsvRowEntity(
    id = id,
    firstName = firstName,
    surname = surname,
    issueCount = issueCount,
    dateOfBirth = dateOfBirth.format(DATE_OF_BIRTH_FORMAT),
    avatarUrl = avatarUrl,
)

fun CsvRowEntity.toDomain() = CsvRow(
    id = id,
    firstName = firstName,
    surname = surname,
    issueCount = issueCount,
    dateOfBirth = LocalDate.parse(dateOfBirth, DATE_OF_BIRTH_FORMAT),
    avatarUrl = avatarUrl,
)
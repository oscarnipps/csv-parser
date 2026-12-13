package com.app.csv_parser.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

const val DATABASE_NAME = "CsvParser.db"

@Database(entities = [CsvRowEntity::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun csvEntityDao(): CsvEntityDao
}

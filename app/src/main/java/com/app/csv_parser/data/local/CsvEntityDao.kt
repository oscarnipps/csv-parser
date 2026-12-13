package com.app.csv_parser.data.local

import androidx.paging.PagingSource
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface CsvEntityDao {

    @Query("SELECT * FROM csv ORDER BY id")
    fun getCsvRowSource(): PagingSource<Int, CsvRowEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(csvRows: List<CsvRowEntity>)

    @Query("DELETE FROM csv")
    suspend fun deleteAll()
}
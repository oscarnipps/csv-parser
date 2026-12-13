package com.app.csv_parser.data.local

import androidx.paging.PagingSource
import com.app.csv_parser.domain.model.CsvRow

interface CsvLocalDataSource {
    fun getCsvSource(): PagingSource<Int, CsvRowEntity>

    suspend fun insertAll(csvRows: List<CsvRow>)

    suspend fun deleteAll()
}

class CsvLocalDataSourceImpl(private val csvEntityDao: CsvEntityDao) : CsvLocalDataSource {

    override fun getCsvSource(): PagingSource<Int, CsvRowEntity> = csvEntityDao.getCsvRowSource()

    override suspend fun insertAll(csvRows: List<CsvRow>) = csvEntityDao.insertAll(csvRows.map { it.toEntity() })

    override suspend fun deleteAll() = csvEntityDao.deleteAll()
}
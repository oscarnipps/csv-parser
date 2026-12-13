package com.app.csv_parser.data.local

import androidx.paging.PagingSource
import com.app.csv_parser.domain.model.CsvRow

interface CsvLocalDataSource {
    fun getCsvSource(): PagingSource<Int, CsvRowEntity>

    suspend fun insertAll(issues: List<CsvRow>)

    suspend fun deleteAll()
}

class CsvLocalDataSourceImpl(private val issueDao: CsvEntityDao) : CsvLocalDataSource {

    override fun getCsvSource(): PagingSource<Int, CsvRowEntity> = issueDao.getCsvRowSource()

    override suspend fun insertAll(issues: List<CsvRow>) = issueDao.insertAll(issues.map { it.toEntity() })

    override suspend fun deleteAll() = issueDao.deleteAll()
}
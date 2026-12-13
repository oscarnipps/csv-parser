package com.app.csv_parser.domain

import androidx.paging.PagingData
import com.app.csv_parser.domain.model.CsvRow
import com.app.csv_parser.domain.model.SyncState
import kotlinx.coroutines.flow.Flow


interface CsvRepository {
    fun getCsvRows(): Flow<PagingData<CsvRow>>

    fun observeCsvSyncState(): Flow<SyncState>

    fun startCsvDownloadSync()
}
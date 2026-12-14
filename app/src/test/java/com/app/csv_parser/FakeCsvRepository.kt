package com.app.csv_parser

import androidx.paging.PagingData
import com.app.csv_parser.domain.CsvRepository
import com.app.csv_parser.domain.model.CsvRow
import com.app.csv_parser.domain.model.SyncState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf

class FakeCsvRepository : CsvRepository {
    val syncState = MutableStateFlow<SyncState>(SyncState.Idle)
    var startSyncCalls = 0

    override fun getCsvRows(): Flow<PagingData<CsvRow>> = flowOf(PagingData.empty())

    override fun observeCsvSyncState(): Flow<SyncState> = syncState

    override fun startCsvDownloadSync() {
        startSyncCalls++
    }
}
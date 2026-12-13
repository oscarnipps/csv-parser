package com.app.csv_parser.data.repository

import androidx.paging.PagingData
import androidx.work.WorkManager
import com.app.csv_parser.data.local.CsvLocalDataSource
import com.app.csv_parser.domain.CsvRepository
import com.app.csv_parser.domain.model.CsvRow
import com.app.csv_parser.domain.model.SyncState
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class CsvRepositoryImpl  @Inject constructor(
    private val localDataSource: CsvLocalDataSource,
    private val workManager: WorkManager,
) : CsvRepository {

    override fun getCsvRows(): Flow<PagingData<CsvRow>> {
        TODO("Not yet implemented")
    }

    override fun observeCsvSyncState(): Flow<SyncState> {
        TODO("Not yet implemented")
    }

    override fun startCsvDownloadSync() {
        TODO("Not yet implemented")
    }
}
package com.app.csv_parser.data.repository

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.map
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkInfo
import androidx.work.WorkManager
import com.app.csv_parser.data.local.CsvLocalDataSource
import com.app.csv_parser.data.local.toDomain
import com.app.csv_parser.data.sync.CsvSyncWorker
import com.app.csv_parser.domain.CsvRepository
import com.app.csv_parser.domain.model.CsvRow
import com.app.csv_parser.domain.model.SyncError
import com.app.csv_parser.domain.model.SyncState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class CsvRepositoryImpl @Inject constructor(
    private val localDataSource: CsvLocalDataSource,
    private val workManager: WorkManager,
) : CsvRepository {

    override fun getCsvRows(): Flow<PagingData<CsvRow>> {
        return Pager(
            config = PagingConfig(
                pageSize = 20,
                enablePlaceholders = false
            )
        ) { localDataSource.getCsvSource() }
            .flow
            .map { pagingData -> pagingData.map { it.toDomain() } }
    }

    override fun observeCsvSyncState(): Flow<SyncState> =
        workManager.getWorkInfosForUniqueWorkFlow(CsvSyncWorker.WORK_NAME)
            .map { workInfos -> workInfos.firstOrNull().toSyncState() }

    override fun startCsvDownloadSync() {
        val request = OneTimeWorkRequestBuilder<CsvSyncWorker>().build()
        workManager.enqueueUniqueWork(CsvSyncWorker.WORK_NAME, ExistingWorkPolicy.KEEP, request)
    }

    private fun WorkInfo?.toSyncState(): SyncState = when (this?.state) {
        null, WorkInfo.State.CANCELLED -> SyncState.Idle

        WorkInfo.State.ENQUEUED, WorkInfo.State.BLOCKED -> SyncState.Running(importedRows = 0)

        WorkInfo.State.RUNNING -> SyncState.Running(
            importedRows = progress.getInt(
                CsvSyncWorker.KEY_PROGRESS,
                0
            )
        )

        WorkInfo.State.SUCCEEDED -> SyncState.Completed(
            importedRows = outputData.getInt(CsvSyncWorker.KEY_IMPORTED, 0),
            skippedRows = outputData.getInt(CsvSyncWorker.KEY_SKIPPED, 0),
        )

        WorkInfo.State.FAILED -> SyncState.Failed(
            error = outputData.getString(CsvSyncWorker.KEY_ERROR)
                ?.let { name -> SyncError.entries.firstOrNull { it.name == name } }
                ?: SyncError.UNKNOWN,
        )
    }
}
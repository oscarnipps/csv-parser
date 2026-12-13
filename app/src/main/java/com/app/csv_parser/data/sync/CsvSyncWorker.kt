package com.app.csv_parser.data.sync

import android.content.Context
import android.database.sqlite.SQLiteException
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.ForegroundInfo
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import com.app.csv_parser.data.local.CsvLocalDataSource
import com.app.csv_parser.data.parser.CsvParser
import com.app.csv_parser.data.parser.InvalidCsvException
import com.app.csv_parser.data.parser.ParserResult
import com.app.csv_parser.data.remote.CsvApi
import com.app.csv_parser.di.DispatcherProvider
import com.app.csv_parser.domain.model.SyncError
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.withContext
import java.io.IOException
import kotlin.coroutines.cancellation.CancellationException

@HiltWorker
class CsvSyncWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val api: CsvApi,
    private val localDataSource: CsvLocalDataSource,
    private val parser: CsvParser,
    private val notifications: SyncNotifications,
    private val dispatcherProvider: DispatcherProvider,
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        runInForeground(importedRows = 0)

        return try {
            val result = withContext(dispatcherProvider.io) { downloadAndSave() }

            notifications.showFinished(result.imported, result.skipped)

            Result.success(
                workDataOf(
                    KEY_IMPORTED to result.imported,
                    KEY_SKIPPED to result.skipped
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val error = e.toSyncError()

            notifications.showFailed(error)

            Result.failure(workDataOf(KEY_ERROR to error.name))
        }
    }

    private suspend fun downloadAndSave(): ParserResult {
        val response = api.downloadCsv()

        if (!response.isSuccessful) {
            response.errorBody()?.close()
            throw HttpException(response.code())
        }

        val body = response.body() ?: throw IOException("Empty response body")

        return body.use {
            var oldRowsDeleted = false

            var savedRows = 0

            val result = parser.parse(it.charStream()) { batch ->

                if (!oldRowsDeleted) {
                    localDataSource.deleteAll()
                    oldRowsDeleted = true
                }

                localDataSource.insertAll(batch)

                savedRows += batch.size

                setProgress(workDataOf(KEY_PROGRESS to savedRows))

                runInForeground(savedRows)
            }

            if (!oldRowsDeleted) localDataSource.deleteAll()

            result
        }
    }

    private fun Exception.toSyncError(): SyncError = when (this) {
        is InvalidCsvException -> SyncError.INVALID_FILE

        is HttpException -> SyncError.SERVER

        is IOException -> SyncError.NETWORK

        is SQLiteException -> SyncError.STORAGE

        else -> SyncError.UNKNOWN
    }


    private suspend fun runInForeground(importedRows: Int) {
        try {
            setForeground(notifications.progress(importedRows))
        } catch (e: IllegalStateException) {
        }
    }

    override suspend fun getForegroundInfo(): ForegroundInfo =
        notifications.progress(importedRows = 0)

    class HttpException(code: Int) : IOException("HTTP $code")

    companion object {
        const val WORK_NAME = "csv-sync"
        const val KEY_PROGRESS = "progress"
        const val KEY_IMPORTED = "imported"
        const val KEY_SKIPPED = "skipped"
        const val KEY_ERROR = "error"
    }
}
package com.app.csv_parser.ui

import app.cash.turbine.test
import com.app.csv_parser.FakeCsvRepository
import com.app.csv_parser.MainDispatcherRule
import com.app.csv_parser.domain.model.CsvRow
import com.app.csv_parser.domain.model.SyncError
import com.app.csv_parser.domain.model.SyncState
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import java.time.LocalDate
import java.time.format.DateTimeFormatter

class CsvViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = FakeCsvRepository()

    private val viewModel by lazy { CsvViewModel(repository = repository) }

    @Test
    fun `initial state is Idle`() = runTest {
        viewModel.uiState.test {
            assertEquals(UiState.Idle, awaitItem())
        }
    }

    @Test
    fun `sync running is Loading`() = runTest {
        viewModel.uiState.test {
            assertEquals(UiState.Idle, awaitItem())

            repository.syncState.value = SyncState.Running(importedRows = 50)

            assertEquals(UiState.Loading, awaitItem())
        }
    }

    @Test
    fun `sync completed is Content with the skipped rows`() = runTest {
        viewModel.uiState.test {
            assertEquals(UiState.Idle, awaitItem())

            repository.syncState.value = SyncState.Completed(importedRows = 1190, skippedRows = 10)

            assertEquals(UiState.Content(skippedRows = 10), awaitItem())
        }
    }

    @Test
    fun `sync completed without valid rows is an INVALID_FILE error`() = runTest {
        viewModel.uiState.test {
            assertEquals(UiState.Idle, awaitItem())

            repository.syncState.value = SyncState.Completed(importedRows = 0, skippedRows = 3)

            assertEquals(UiState.Error(error = SyncError.INVALID_FILE), awaitItem())
        }
    }

    @Test
    fun `sync failed is an Error with the reason`() = runTest {
        viewModel.uiState.test {
            assertEquals(UiState.Idle, awaitItem())

            repository.syncState.value = SyncState.Failed(error = SyncError.NETWORK)

            assertEquals(UiState.Error(error = SyncError.NETWORK), awaitItem())
        }
    }

    @Test
    fun `state follows the sync from start to finish`() = runTest {
        viewModel.uiState.test {
            assertEquals(UiState.Idle, awaitItem())

            repository.syncState.value = SyncState.Running(importedRows = 0)
            assertEquals(UiState.Loading, awaitItem())

            repository.syncState.value = SyncState.Completed(importedRows = 3, skippedRows = 0)
            assertEquals(UiState.Content(skippedRows = 0), awaitItem())
        }
    }

    @Test
    fun `FetchContent starts a sync`() = runTest {
        viewModel.onEvent(UiEvent.FetchContent)

        assertEquals(1, repository.startSyncCalls)
    }

    @Test
    fun `Retry starts a sync`() = runTest {
        viewModel.onEvent(UiEvent.Retry)

        assertEquals(1, repository.startSyncCalls)
    }

    @Test
    fun `a row is mapped to a ui model`() {
        val row = CsvRow(
            id = 2,
            firstName = "Theo",
            surname = "Jansen",
            issueCount = 5,
            dateOfBirth = LocalDate.of(1978, 1, 2),
            avatarUrl = "https://api.multiavatar.com/2cdf5db9b4dee297b7.png",
        )

        val uiModel = row.toUiModel(dateFormatter = DateTimeFormatter.ofPattern("dd-MM-yyyy"))

        assertEquals(
            CsvUiModel(
                id = 2,
                fullName = "Theo Jansen",
                dateOfBirth = "02-01-1978",
                issueCount = 5,
                imageUrl = "https://api.multiavatar.com/2cdf5db9b4dee297b7.png",
            ),
            uiModel,
        )
    }
}
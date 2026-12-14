package com.app.csv_parser.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import androidx.paging.map
import com.app.csv_parser.domain.CsvRepository
import com.app.csv_parser.domain.model.SyncError
import com.app.csv_parser.domain.model.SyncState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class CsvViewModel @Inject constructor(
    private val repository: CsvRepository,
) : ViewModel() {

    val items: Flow<PagingData<CsvUiModel>> = repository.getCsvRows()
        .map { pagingData -> pagingData.map { row -> row.toUiModel() } }
        .cachedIn(viewModelScope)


    val uiState: StateFlow<UiState> = repository.observeCsvSyncState()
        .map { syncState -> syncState.toUiState() }
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            UiState.Idle
        )

    fun onEvent(event: UiEvent) {
        when (event) {
            UiEvent.FetchContent, UiEvent.Retry -> repository.startCsvDownloadSync()
        }
    }

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}

internal fun SyncState.toUiState(): UiState = when (this) {
    is SyncState.Idle -> UiState.Idle

    is SyncState.Running -> UiState.Loading

    is SyncState.Completed ->
        if (importedRows == 0) UiState.Error(SyncError.INVALID_FILE) else UiState.Content(
            skippedRows
        )

    is SyncState.Failed -> UiState.Error(error)
}
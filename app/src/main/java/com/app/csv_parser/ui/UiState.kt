package com.app.csv_parser.ui

import com.app.csv_parser.domain.model.SyncError

sealed interface UiState {
    data object Idle : UiState

    data object Loading : UiState

    data class Content(val skippedRows: Int) : UiState

    data class Error(val error: SyncError) : UiState
}
package com.app.csv_parser.domain.model

sealed interface SyncState {
    data object Idle : SyncState

    data class Running(val importedRows: Int) : SyncState

    data class Completed(val importedRows: Int, val skippedRows: Int) : SyncState

    data class Failed(val error: SyncError) : SyncState
}

enum class SyncError {
    NETWORK,
    SERVER,
    INVALID_FILE,
    STORAGE,
    UNKNOWN,
}
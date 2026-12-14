package com.app.csv_parser.ui

sealed interface UiEvent {
    data object FetchContent : UiEvent
    data object Retry : UiEvent
}
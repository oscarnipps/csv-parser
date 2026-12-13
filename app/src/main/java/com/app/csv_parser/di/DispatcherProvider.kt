package com.app.csv_parser.di

import kotlinx.coroutines.CoroutineDispatcher

interface DispatcherProvider {
    val io : CoroutineDispatcher
    val main : CoroutineDispatcher
}
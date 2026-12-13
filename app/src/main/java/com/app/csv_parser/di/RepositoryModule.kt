package com.app.csv_parser.di

import android.content.Context
import androidx.work.WorkManager
import com.app.csv_parser.data.repository.CsvRepositoryImpl
import com.app.csv_parser.domain.CsvRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class CsvRepositoryModule {

    @Binds
    @Singleton
    abstract fun bindCsvRepository(impl: CsvRepositoryImpl): CsvRepository

    companion object {
        @Provides
        @Singleton
        fun provideWorkManager(@ApplicationContext context: Context): WorkManager =
            WorkManager.getInstance(context)
    }
}
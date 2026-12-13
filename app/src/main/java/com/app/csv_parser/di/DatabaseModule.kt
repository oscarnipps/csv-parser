package com.app.csv_parser.di

import android.content.Context
import androidx.room.Room
import com.app.csv_parser.data.local.AppDatabase
import com.app.csv_parser.data.local.CsvEntityDao
import com.app.csv_parser.data.local.CsvLocalDataSource
import com.app.csv_parser.data.local.CsvLocalDataSourceImpl
import com.app.csv_parser.data.local.DATABASE_NAME

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase =
        Room.databaseBuilder(context, AppDatabase::class.java, DATABASE_NAME).build()

    @Provides
    fun provideCsvDao(database: AppDatabase): CsvEntityDao = database.csvEntityDao()

    @Provides
    @Singleton
    fun provideCsvLocalDataSource(csvEntityDao: CsvEntityDao): CsvLocalDataSource =
        CsvLocalDataSourceImpl(csvEntityDao)
}
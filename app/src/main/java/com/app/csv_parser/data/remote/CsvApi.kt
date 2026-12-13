package com.app.csv_parser.data.remote

import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Streaming

interface CsvApi {

    @Streaming
    @GET("RabobankDev/AssignmentCSV/main/issues.csv")
    suspend fun downloadCsv(): Response<ResponseBody>

    companion object {
        const val BASE_URL = "https://raw.githubusercontent.com/"
    }
}
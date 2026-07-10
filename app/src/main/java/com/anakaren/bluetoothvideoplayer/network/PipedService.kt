package com.anakaren.bluetoothvideoplayer.network

import retrofit2.Call
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface PipedService {

    @GET("search")
    fun searchVideos(
        @Query("q") query: String,
        @Query("filter") filter: String = "videos"
    ): Call<List<PipedVideoResult>>

    @GET("streams/{videoId}")
    fun getStreams(
        @Path("videoId") videoId: String
    ): Call<PipedStreamResponse>
}
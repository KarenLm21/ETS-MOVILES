package com.anakaren.bluetoothvideoplayer.network

import retrofit2.Call
import retrofit2.http.GET
import retrofit2.http.Query

interface YouTubeService {

    @GET("youtube/v3/search")
    fun searchVideos(

        @Query("part")
        part: String = "snippet",

        @Query("q")
        query: String,

        @Query("type")
        type: String = "video",

        @Query("maxResults")
        maxResults: Int = 5,

        @Query("key")
        apiKey: String

    ): Call<SearchResponse>

}
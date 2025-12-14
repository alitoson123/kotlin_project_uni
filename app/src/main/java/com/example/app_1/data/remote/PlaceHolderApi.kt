package com.example.app_1.data.remote

import retrofit2.http.GET

interface PlaceHolderApi {
    @GET("posts")
    suspend fun getPosts(): PostResponse
}

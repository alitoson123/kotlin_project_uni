package com.example.app_1.data.remote

import com.google.gson.annotations.SerializedName

data class RemoteNote(
    val id: Int,
    val title: String,
    val body: String,
    val userId: Int
)

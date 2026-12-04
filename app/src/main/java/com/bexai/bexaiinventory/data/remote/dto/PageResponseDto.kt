package com.bexai.bexaiinventory.data.remote.dto

import com.google.gson.annotations.SerializedName

data class PageResponseDto<T>(
    @SerializedName("content") val content: List<T> = emptyList(),
    @SerializedName("page") val page: Int = 0,
    @SerializedName("size") val size: Int = 20,
    @SerializedName("totalElements") val totalElements: Long = 0,
    @SerializedName("totalPages") val totalPages: Int = 0
)

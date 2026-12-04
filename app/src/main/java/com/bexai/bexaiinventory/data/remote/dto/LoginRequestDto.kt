package com.bexai.bexaiinventory.data.remote.dto

import com.google.gson.annotations.SerializedName

data class LoginRequestDto(
    @SerializedName("codigo") val codigo: String,
    @SerializedName("pin") val pin: String
)

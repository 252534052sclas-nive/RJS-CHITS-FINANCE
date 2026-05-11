package com.rjschits.finance.models

import com.google.gson.annotations.SerializedName

data class LoginResponse(
    @SerializedName("status") val status: String,
    @SerializedName("message") val message: String,
    @SerializedName("user_id") val userId: String?,
    @SerializedName("full_name") val fullName: String?,
    @SerializedName("role") val role: String?
)

data class RegistrationResponse(
    @SerializedName("status") val status: String,
    @SerializedName("message") val message: String,
    @SerializedName("user_id") val userId: Int?
)

data class GenericResponse(
    @SerializedName("status") val status: String,
    @SerializedName("message") val message: String
)

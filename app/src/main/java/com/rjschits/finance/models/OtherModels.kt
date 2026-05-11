package com.rjschits.finance.models

import com.google.gson.annotations.SerializedName

data class User(
    @SerializedName("id") val id: String,
    @SerializedName("full_name") val fullName: String,
    @SerializedName("email") val email: String,
    @SerializedName("phone") val phone: String,
    @SerializedName("bank_name") val bankName: String?,
    @SerializedName("account_number") val accountNumber: String?,
    @SerializedName("ifsc_code") val ifscCode: String?,
    @SerializedName("created_at") val createdAt: String
)

data class ProfileResponse(
    @SerializedName("status") val status: String,
    @SerializedName("message") val message: String?,
    @SerializedName("user") val user: User?
)

data class Notification(
    @SerializedName("id") val id: String,
    @SerializedName("user_id") val userId: String,
    @SerializedName("title") val title: String,
    @SerializedName("message") val message: String,
    @SerializedName("is_read") val isRead: String,
    @SerializedName("created_at") val createdAt: String
)

data class NotificationsResponse(
    @SerializedName("status") val status: String,
    @SerializedName("message") val message: String?,
    @SerializedName("data") val data: List<Notification>
)

data class PaymentResponse(
    @SerializedName("success") val success: Boolean
)

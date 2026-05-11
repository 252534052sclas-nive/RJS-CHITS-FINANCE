package com.rjschits.finance.models

import com.google.gson.annotations.SerializedName

data class Transaction(
    @SerializedName("id") val id: String,
    @SerializedName("user_id") val userId: String,
    @SerializedName("type") val type: String,
    @SerializedName("amount") val amount: Double,
    @SerializedName("description") val description: String,
    @SerializedName("date") val date: String
)

data class HomeDataResponse(
    @SerializedName("status") val status: String,
    @SerializedName("message") val message: String?,
    @SerializedName("total_balance") val totalBalance: Double,
    @SerializedName("income") val income: Double,
    @SerializedName("expense") val expense: Double,
    @SerializedName("recent_activity") val recentActivity: List<Transaction>
)

package com.rjschits.finance.network

import com.rjschits.finance.models.*
import retrofit2.Response
import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.POST

interface ApiService {

    @FormUrlEncoded
    @POST("register.php")
    suspend fun register(
        @Field("full_name") fullName: String,
        @Field("email") email: String,
        @Field("phone") phone: String,
        @Field("password") password: String
    ): Response<RegistrationResponse>

    @FormUrlEncoded
    @POST("login.php")
    suspend fun login(
        @Field("email") email: String, 
        @Field("password") password: String
    ): Response<LoginResponse>

    @FormUrlEncoded
    @POST("get_home_data.php")
    suspend fun getHomeData(
        @Field("user_id") userId: String
    ): Response<HomeDataResponse>

    @FormUrlEncoded
    @POST("get_profile.php")
    suspend fun getProfile(
        @Field("user_id") userId: String
    ): Response<ProfileResponse>

    @FormUrlEncoded
    @POST("update_profile.php")
    suspend fun updateProfile(
        @Field("user_id") userId: String,
        @Field("full_name") fullName: String,
        @Field("email") email: String,
        @Field("phone") phone: String,
        @Field("bank_name") bankName: String,
        @Field("account_number") accountNumber: String,
        @Field("ifsc_code") ifscCode: String,
        @Field("password") password: String
    ): Response<GenericResponse>

    @FormUrlEncoded
    @POST("get_chits.php")
    suspend fun getChits(
        @Field("user_id") userId: String
    ): Response<ChitsResponse>

    @FormUrlEncoded
    @POST("add_chit.php")
    suspend fun addChit(
        @Field("user_id") userId: String,
        @Field("name") name: String,
        @Field("amount") amount: String,
        @Field("status") status: String
    ): Response<GenericResponse>

    @FormUrlEncoded
    @POST("get_expenses.php")
    suspend fun getExpenses(
        @Field("user_id") userId: String
    ): Response<ExpensesResponse>

    @FormUrlEncoded
    @POST("add_expense.php")
    suspend fun addExpense(
        @Field("user_id") userId: String,
        @Field("title") title: String,
        @Field("amount") amount: String,
        @Field("category") category: String
    ): Response<GenericResponse>
    
    @FormUrlEncoded
    @POST("get_notifications.php")
    suspend fun getNotifications(
        @Field("user_id") userId: String
    ): Response<NotificationsResponse>

    @FormUrlEncoded
    @POST("get_goals.php")
    suspend fun getGoals(
        @Field("user_id") userId: String
    ): Response<GoalsResponse>

    @FormUrlEncoded
    @POST("get_investments.php")
    suspend fun getInvestments(
        @Field("user_id") userId: String
    ): Response<InvestmentsResponse>

    @FormUrlEncoded
    @POST("get_savings.php")
    suspend fun getSavings(
        @Field("user_id") userId: String
    ): Response<SavingsResponse>

    @FormUrlEncoded
    @POST("save_payment.php")
    suspend fun savePayment(
        @Field("user_id") userId: String,
        @Field("payment_id") paymentId: String,
        @Field("order_id") orderId: String,
        @Field("amount") amount: String,
        @Field("status") status: String
    ): Response<PaymentResponse>
}

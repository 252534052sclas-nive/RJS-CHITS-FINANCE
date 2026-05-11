package com.rjschits.finance

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Navigation()
        }
    }
}

@Composable
fun Navigation() {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = "splash") {
        composable("splash") {
            SplashScreen(navController = navController)
        }
        composable("login") {
            LoginScreen(navController = navController)
        }
        composable("adminHome") {
            AdminHomeScreen(navController = navController)
        }
        composable("signup") {
            SignUpScreen(navController = navController)
        }
        composable("forgotPassword") {
            ForgotPasswordScreen(navController = navController)
        }
        composable("permission") {
            PermissionScreen(navController = navController)
        }
        composable("home") {
            HomeScreen(navController = navController)
        }
        composable("notifications") {
            NotificationScreen(navController = navController)
        }
        composable("chitOverview") {
            ChitOverviewScreen(navController = navController)
        }
        composable("addChit") {
            AddChitScreen(navController = navController)
        }
        composable(
            "quickPayment?chitName={chitName}&amount={amount}",
            arguments = listOf(
                navArgument("chitName") { type = NavType.StringType; nullable = true },
                navArgument("amount") { type = NavType.StringType; nullable = true }
            )
        ) {
            QuickPaymentScreen(
                navController = navController, 
                chitName = it.arguments?.getString("chitName"), 
                amount = it.arguments?.getString("amount")
            )
        }
        composable("quickExpenses") {
            QuickExpensesScreen(navController = navController)
        }
        composable("dailyExpenses") {
            DailyExpensesScreen(navController = navController)
        }
        composable("expenses") {
            ExpensesScreen(navController = navController)
        }
        composable("investments") {
            InvestmentsScreen(navController = navController)
        }
        composable("goals") {
            GoalsScreen(navController = navController)
        }
        composable("savings") {
            SavingsScreen(navController = navController)
        }
        composable("aiSuggestion") {
            AiSuggestionScreen(navController = navController)
        }
        composable("billGeneration") {
            BillGenerationScreen(navController = navController)
        }
        composable("chits") {
            ChitsScreen(navController = navController)
        }
        composable("payment") {
            PaymentScreen(navController = navController)
        }
        composable(
            "paymentSuccess/{paymentId}",
            arguments = listOf(navArgument("paymentId") { type = NavType.StringType })
        ) {
            PaymentSuccessScreen(navController = navController, it.arguments?.getString("paymentId"))
        }
        composable("profile") {
            ProfileScreen(navController = navController)
        }
        composable("aiResponse") {
            AiResponseScreen(navController = navController)
        }
        composable("chat") {
            ChatScreen(navController = navController)
        }
        composable(
            "memberPaymentDetails/{memberName}",
            arguments = listOf(navArgument("memberName") { type = NavType.StringType })
        ) {
            MemberPaymentDetailsScreen(navController = navController, it.arguments?.getString("memberName"))
        }
        composable("subscription") {
            SubscriptionScreen(navController = navController)
        }
    }
}

package com.rjschits.finance

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.rjschits.finance.ui.theme.RJSCHITSFINANCETheme

import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import com.rjschits.finance.network.RetrofitClient
import com.rjschits.finance.utils.UserSession

@Composable
fun PaymentSuccessScreen(navController: NavController, paymentId: String?) {
    val context = LocalContext.current
    val userSession = remember { UserSession(context) }
    val userId = userSession.getUserId() ?: ""

    LaunchedEffect(paymentId) {
        if (paymentId != null) {
            try {
                // Mocking orderId and amount for now as they are not passed
                RetrofitClient.instance.savePayment(
                    userId = userId,
                    paymentId = paymentId,
                    orderId = "ORDER_${System.currentTimeMillis()}",
                    amount = "5000", // This should ideally be passed in
                    status = "Success"
                )
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF2E3192), Color(0xFF1B1464))))
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Default.CheckCircle,
            contentDescription = "Success",
            tint = Color.Green,
            modifier = Modifier.size(128.dp)
        )
        Spacer(modifier = Modifier.height(32.dp))
        @Suppress("DEPRECATION")
        Text(
            text = "Payment Successful!",
            color = Color.White,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(8.dp))
        if (paymentId != null) {
            Text(
                text = "Your payment ID is: $paymentId",
                color = Color.White.copy(alpha = 0.8f),
                fontSize = 16.sp,
                textAlign = TextAlign.Center
            )
        }
        Spacer(modifier = Modifier.height(32.dp))
        Button(onClick = { navController.navigate("home") {
            popUpTo("home") { inclusive = true }
        } }) {
            Text(text = "Go to Home")
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PaymentSuccessScreenPreview() {
    RJSCHITSFINANCETheme {
        PaymentSuccessScreen(rememberNavController(), "pay_mock_id_12345")
    }
}

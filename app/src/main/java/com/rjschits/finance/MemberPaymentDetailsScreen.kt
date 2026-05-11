package com.rjschits.finance

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MemberPaymentDetailsScreen(navController: NavController, memberName: String?) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = memberName ?: "Member Details", color = Color.White, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
            )
        },
        containerColor = Color.Transparent
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(Color(0xFF2E3192), Color(0xFF6A3DE8))))
                .padding(it)
                .padding(16.dp)
        ) {
            Text("Payment History for $memberName", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(16.dp))
            PaymentDetailsTable()
        }
    }
}

@Composable
fun PaymentDetailsTable() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.1f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Date & Time", color = Color.White, fontWeight = FontWeight.Bold)
                Text("Amount Paid", color = Color.White, fontWeight = FontWeight.Bold)
                Text("Pending", color = Color.White, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(8.dp))
            // Dummy Data Rows
            PaymentDetailsRow("14 Sep 2023, 10:30 AM", "₹5,000", "₹0")
            PaymentDetailsRow("12 Aug 2023, 11:00 AM", "₹5,000", "₹0")
            PaymentDetailsRow("10 Jul 2023, 09:45 AM", "₹5,000", "₹0")
            PaymentDetailsRow("15 Oct 2023, 10:00 AM", "₹0", "₹5,000")
        }
    }
}

@Composable
fun PaymentDetailsRow(dateTime: String, amountPaid: String, pending: String) {
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(dateTime, color = Color.White.copy(alpha = 0.8f))
        Text(amountPaid, color = Color.Green)
        Text(pending, color = Color.Red)
    }
}

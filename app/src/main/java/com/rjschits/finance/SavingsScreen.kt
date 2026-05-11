package com.rjschits.finance

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.rjschits.finance.ui.theme.RJSCHITSFINANCETheme

import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import com.rjschits.finance.models.Saving
import com.rjschits.finance.network.RetrofitClient
import com.rjschits.finance.utils.UserSession

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SavingsScreen(navController: NavController) {
    val context = LocalContext.current
    val userSession = remember { UserSession(context) }
    val userId = userSession.getUserId() ?: ""
    val savings = remember { mutableStateListOf<Saving>() }

    LaunchedEffect(Unit) {
        try {
            val response = RetrofitClient.instance.getSavings(userId)
            if (response.isSuccessful && response.body()?.status == "success") {
                response.body()?.data?.let {
                    savings.clear()
                    savings.addAll(it)
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Little Savings", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 24.sp)
                        Text("Small steps towards big wealth.", color = Color.White.copy(alpha = 0.7f), fontSize = 14.sp)
                    }
                },
                actions = {
                    IconButton(onClick = { /*TODO*/ }) {
                        Icon(Icons.Default.NightsStay, contentDescription = "Theme", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = Color.Transparent)
            )
        },
        containerColor = Color.Transparent
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(Color(0xFF2E3192), Color(0xFF1B1464))))
                .padding(it)
                .padding(16.dp)
        ) {
            item {
                AccumulatedAssetsCard(savings)
                Spacer(modifier = Modifier.height(16.dp))
                Text("Start Saving", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
            }
            item {
                GoldSavingsCard()
                Spacer(modifier = Modifier.height(8.dp))
                SilverSavingsCard()
                Spacer(modifier = Modifier.height(8.dp))
                RJSMonthlyChitCard()
            }
        }
    }
}

@Composable
fun AccumulatedAssetsCard(savings: List<Saving>) {
    val totalBalance = savings.sumOf { it.balance }
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.1f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Accumulated Assets", color = Color.White.copy(alpha = 0.7f))
                Spacer(modifier = Modifier.weight(1f))
                Text("LIVE VALUE", color = Color.Green, fontSize = 10.sp, modifier = Modifier.background(Color.Green.copy(alpha = 0.2f), RoundedCornerShape(4.dp)).padding(horizontal = 4.dp, vertical = 2.dp))
            }
            Text("₹ ${totalBalance.toInt()}", color = Color.White, fontSize = 36.sp, fontWeight = FontWeight.Bold)
            Row {
                savings.forEach { saving ->
                    Column(modifier = Modifier.weight(1f)) {
                        Text(saving.accountType.uppercase(), color = Color.White.copy(alpha = 0.7f), fontSize = 12.sp)
                        Text("₹${saving.balance.toInt()}", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun GoldSavingsCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.1f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.size(40.dp).clip(RoundedCornerShape(8.dp)).background(Color(0xFFFFD700)), contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.ArrowUpward, contentDescription = "Gold", tint = Color.White)
                }
                Spacer(modifier = Modifier.padding(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("Gold Savings", color = Color.White, fontWeight = FontWeight.Bold)
                    Text("Buy 24K Pure Gold", color = Color.White.copy(alpha = 0.7f), fontSize = 12.sp)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("TODAY'S RATE", color = Color.White.copy(alpha = 0.7f), fontSize = 10.sp)
                    Text("₹ 6,240 / g", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Row {
                    Box(modifier = Modifier.size(24.dp).clip(CircleShape).background(Color.Blue), contentAlignment = Alignment.Center) { Text("JD", color = Color.White, fontSize = 10.sp) }
                    Box(modifier = Modifier.size(24.dp).clip(CircleShape).background(Color.Magenta), contentAlignment = Alignment.Center) { Text("MK", color = Color.White, fontSize = 10.sp) }
                    Box(modifier = Modifier.size(24.dp).clip(CircleShape).background(Color.Gray), contentAlignment = Alignment.Center) { Text("+12", color = Color.White, fontSize = 10.sp) }
                }
                Spacer(modifier = Modifier.weight(1f))
                Button(onClick = { /*TODO*/ }, shape = RoundedCornerShape(8.dp)) {
                    Text("Save Now")
                }
            }
        }
    }
}

@Composable
fun SilverSavingsCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.1f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.size(40.dp).clip(RoundedCornerShape(8.dp)).background(Color.Gray), contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.ArrowUpward, contentDescription = "Silver", tint = Color.White)
                }
                Spacer(modifier = Modifier.padding(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("Silver Savings", color = Color.White, fontWeight = FontWeight.Bold)
                    Text("999 Pure Silver", color = Color.White.copy(alpha = 0.7f), fontSize = 12.sp)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("TODAY'S RATE", color = Color.White.copy(alpha = 0.7f), fontSize = 10.sp)
                    Text("₹ 78.50 / g", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Minimum ₹ 100/-", color = Color.White.copy(alpha = 0.7f))
                Spacer(modifier = Modifier.weight(1f))
                Button(onClick = { /*TODO*/ }, shape = RoundedCornerShape(8.dp)) {
                    Text("Save Now")
                }
            }
        }
    }
}

@Composable
fun RJSMonthlyChitCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.1f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.size(40.dp).clip(RoundedCornerShape(8.dp)).background(Color.White), contentAlignment = Alignment.Center) {
                    Text("₹", color = Color.Blue, fontWeight = FontWeight.Bold, fontSize = 24.sp)
                }
                Spacer(modifier = Modifier.padding(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("RJS Monthly Chit", color = Color.White, fontWeight = FontWeight.Bold)
                    Text("Fixed returns & loan facility", color = Color.White.copy(alpha = 0.7f), fontSize = 12.sp)
                }
                Text("POPULAR", color = Color.Cyan, fontSize = 10.sp, modifier = Modifier.background(Color.Cyan.copy(alpha = 0.2f), RoundedCornerShape(4.dp)).padding(horizontal = 4.dp, vertical = 2.dp))
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Verified, contentDescription = "Verified", tint = Color.Green, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.padding(4.dp))
                Text("Govt. Regd Chits", color = Color.White.copy(alpha = 0.7f))
                Spacer(modifier = Modifier.weight(1f))
                Button(onClick = { /*TODO*/ }, shape = RoundedCornerShape(8.dp)) {
                    Text("Explore")
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun SavingsScreenPreview() {
    RJSCHITSFINANCETheme {
        SavingsScreen(rememberNavController())
    }
}

package com.rjschits.finance

import android.os.Parcelable
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.People
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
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
import kotlinx.parcelize.Parcelize
import java.net.URLEncoder
import androidx.compose.ui.platform.LocalContext
import com.rjschits.finance.models.Chit
import com.rjschits.finance.network.RetrofitClient
import com.rjschits.finance.utils.UserSession

@Parcelize
data class ChitGroup(
    val name: String,
    val totalAmount: String,
    val members: Int,
    val currentMonth: Int,
    val totalMonths: Int,
    val progress: Float,
    val nextPayment: String,
    val dueDate: String,
    val isPaid: Boolean = false
) : Parcelable

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChitOverviewScreen(navController: NavController) {
    val context = LocalContext.current
    val userSession = remember { UserSession(context) }
    val userId = userSession.getUserId() ?: ""
    val chits = remember { mutableStateListOf<Chit>() }

    LaunchedEffect(Unit) {
        try {
            val response = RetrofitClient.instance.getChits(userId)
            if (response.isSuccessful && response.body()?.status == "success") {
                response.body()?.data?.let {
                    chits.clear()
                    chits.addAll(it)
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    val newChit = navController.currentBackStackEntry
        ?.savedStateHandle
        ?.get<ChitGroup>("newChit")

    LaunchedEffect(newChit) {
        if (newChit != null) {
            // Refetch chits from server instead of local add
            try {
                val response = RetrofitClient.instance.getChits(userId)
                if (response.isSuccessful && response.body()?.status == "success") {
                    response.body()?.data?.let {
                        chits.clear()
                        chits.addAll(it)
                    }
                }
            } catch (e: Exception) {}
            navController.currentBackStackEntry
                ?.savedStateHandle
                ?.remove<ChitGroup>("newChit")
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Chit Overview", color = Color.White, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = Color.Transparent)
            )
        },
        containerColor = Color.Transparent
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(Color(0xFF2E3192), Color(0xFF1B1464))))
                .padding(it)
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Your Chit Groups", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Button(onClick = { navController.navigate("addChit") }) {
                    Text(text = "New Chit")
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            LazyColumn(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                items(chits) { chit ->
                    ChitCard(chit = chit, navController = navController)
                }
            }
        }
    }
}

@Composable
fun ChitCard(chit: Chit, navController: NavController) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.1f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(chit.name, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp, modifier = Modifier.weight(1f))
                Text(chit.status, color = if (chit.status == "Active") Color.Green else Color.Gray, modifier = Modifier.background((if (chit.status == "Active") Color.Green else Color.Gray).copy(alpha = 0.2f), RoundedCornerShape(8.dp)).padding(horizontal = 8.dp, vertical = 4.dp))
            }
            Text("₹${chit.amount} Total", color = Color.White.copy(alpha = 0.7f))
            Spacer(modifier = Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.People, contentDescription = "Members", tint = Color.White.copy(alpha = 0.7f))
                    Spacer(modifier = Modifier.padding(4.dp))
                    Text("20 Members", color = Color.White.copy(alpha = 0.7f))
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.CalendarToday, contentDescription = "Months", tint = Color.White.copy(alpha = 0.7f))
                    Spacer(modifier = Modifier.padding(4.dp))
                    Text("8/20 Months", color = Color.White.copy(alpha = 0.7f))
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Payment Progress", color = Color.White.copy(alpha = 0.7f), modifier = Modifier.weight(1f))
                Text("40%", color = Color.White)
            }
            LinearProgressIndicator(progress = { 0.4f }, modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)))
            Spacer(modifier = Modifier.height(16.dp))
            Row {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Amount", color = Color.White.copy(alpha = 0.7f))
                    Text("₹${chit.amount}", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                }
                Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.End) {
                    Text("Date", color = Color.White.copy(alpha = 0.7f))
                    Text(chit.createdAt, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = {
                    val amount = chit.amount.toString()
                    val encodedName = URLEncoder.encode(chit.name, "UTF-8")
                    navController.navigate("quickPayment?chitName=$encodedName&amount=$amount")
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Pay Now")
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ChitOverviewScreenPreview() {
    RJSCHITSFINANCETheme {
        ChitOverviewScreen(rememberNavController())
    }
}

package com.rjschits.finance

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.AddCard
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material.icons.filled.TrackChanges
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FabPosition
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.rjschits.finance.models.HomeDataResponse
import com.rjschits.finance.models.Transaction
import com.rjschits.finance.network.RetrofitClient
import com.rjschits.finance.ui.theme.RJSCHITSFINANCETheme
import com.rjschits.finance.utils.UserSession
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(navController: NavController) {
    val context = LocalContext.current
    val userSession = remember { UserSession(context) }
    val userId = userSession.getUserId()
    val userName = userSession.getUserName() ?: "User"

    var homeData by remember { mutableStateOf<HomeDataResponse?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(userId) {
        if (userId == null) {
            navController.navigate("login") {
                popUpTo("home") { inclusive = true }
            }
        } else {
            scope.launch {
                try {
                    val response = RetrofitClient.instance.getHomeData(userId)
                    if (response.isSuccessful && response.body()?.status == "success") {
                        homeData = response.body()
                    } else {
                        Toast.makeText(context, response.body()?.message ?: "Failed to load data", Toast.LENGTH_SHORT).show()
                    }
                } catch (e: Exception) {
                    Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                } finally {
                    isLoading = false
                }
            }
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Welcome Back, $userName!", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        Text("Manage your finances easily", color = Color.White.copy(alpha = 0.7f), fontSize = 12.sp)
                    }
                },
                actions = {
                    BadgedBox(badge = { Badge { Text("3") } }) {
                        IconButton(onClick = { navController.navigate("notifications") }) {
                            Icon(Icons.Default.Notifications, contentDescription = "Notifications", tint = Color.White)
                        }
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = Color.Transparent)
            )
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(selected = true, onClick = { /*TODO*/ }, icon = { Icon(Icons.Default.Home, contentDescription = "Home") }, label = { Text("Home") })
                NavigationBarItem(selected = false, onClick = { navController.navigate("chits") }, icon = { Icon(Icons.Default.Style, contentDescription = "Chits") }, label = { Text("Chits") })
                NavigationBarItem(selected = false, onClick = { navController.navigate("payment") }, icon = { Icon(Icons.Default.AccountBalanceWallet, contentDescription = "Payments") }, label = { Text("Payments") })
                NavigationBarItem(selected = false, onClick = { navController.navigate("profile") }, icon = { Icon(Icons.Default.AccountCircle, contentDescription = "Profile") }, label = { Text("Profile") })
            }
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { navController.navigate("aiSuggestion") },
                modifier = Modifier.padding(bottom = 90.dp, end = 10.dp)
            ) {
                Icon(Icons.Default.SupportAgent, contentDescription = "AI Assistant")
            }
        },
        floatingActionButtonPosition = FabPosition.End,
        containerColor = Color.Transparent
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(Color(0xFF2E3192), Color(0xFF1B1464))))
                .padding(it)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = Color.White)
                }
            } else {
                BalanceCard(homeData)
                Spacer(modifier = Modifier.height(16.dp))
                QuickActions(navController = navController)
                Spacer(modifier = Modifier.height(16.dp))
                RecentActivity(homeData?.recentActivity ?: emptyList())
            }
        }
    }
}

@Composable
fun BalanceCard(data: HomeDataResponse?) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.1f))
    ) {
        Column(modifier = Modifier.padding(24.dp)) {
            Text("Total Balance", color = Color.White.copy(alpha = 0.7f))
            Text("₹${data?.totalBalance ?: "0.0"}", color = Color.White, fontSize = 40.sp, fontWeight = FontWeight.Bold)
            Row {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Daily Expenses", color = Color.White.copy(alpha = 0.7f))
                    Text("- ₹${data?.expense ?: "0.0"}", color = Color.Red)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text("Income Gains", color = Color.White.copy(alpha = 0.7f))
                    Text("+ ₹${data?.income ?: "0.0"}", color = Color.Green)
                }
            }
        }
    }
}

@Composable
fun QuickActions(navController: NavController) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text("Quick Actions", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(8.dp))
        LazyVerticalGrid(columns = GridCells.Fixed(4), modifier = Modifier.height(200.dp)) {
            item { QuickActionItem(icon = Icons.Default.Style, text = "Chit Overview", onClick = { navController.navigate("chitOverview") }) }
            item { QuickActionItem(icon = Icons.Default.AddCard, text = "Quick Payment", onClick = { navController.navigate("quickPayment") }) }
            item { QuickActionItem(icon = Icons.Default.MonetizationOn, text = "Daily Expenses", onClick = { navController.navigate("dailyExpenses") }) }
            item { QuickActionItem(icon = Icons.Default.Analytics, text = "Investments", onClick = { navController.navigate("investments") }) }
            item { QuickActionItem(icon = Icons.Default.TrackChanges, text = "Goals", onClick = { navController.navigate("goals") }) }
            item { QuickActionItem(icon = Icons.Default.Savings, text = "Savings", onClick = { navController.navigate("savings") }) }
            item { QuickActionItem(icon = Icons.Default.SupportAgent, text = "AI Assistant", onClick = { navController.navigate("aiSuggestion") }) }
            item { QuickActionItem(icon = Icons.Default.MonetizationOn, text = "Bills", onClick = { navController.navigate("billGeneration") }) }
        }
    }
}

@Composable
fun QuickActionItem(icon: ImageVector, text: String, onClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .padding(vertical = 8.dp)
            .clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier
                .size(60.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Color.White.copy(alpha = 0.1f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = text, tint = Color.White)
        }
        Text(text, color = Color.White.copy(alpha = 0.7f), fontSize = 12.sp, textAlign = TextAlign.Center)
    }
}

@Composable
fun RecentActivity(activities: List<Transaction>) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text("Recent Activity", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(8.dp))
        if(activities.isEmpty()) {
             Text("No recent transactions", color = Color.White.copy(alpha = 0.7f))
        } else {
            activities.forEach { transaction ->
                val amountColor = if (transaction.type == "credit") Color.Green else Color.Red
                val prefix = if (transaction.type == "credit") "+" else "-"
                
                Card(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.1f))
                ) {
                    Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(transaction.description, color = Color.White, fontWeight = FontWeight.Bold)
                            Text(transaction.date, color = Color.White.copy(alpha = 0.7f), fontSize = 12.sp)
                        }
                        Text("$prefix₹${transaction.amount}", color = amountColor, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun HomeScreenPreview() {
    RJSCHITSFINANCETheme {
        HomeScreen(rememberNavController())
    }
}

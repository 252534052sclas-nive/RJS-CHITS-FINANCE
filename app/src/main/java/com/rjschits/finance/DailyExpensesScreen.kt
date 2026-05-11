package com.rjschits.finance

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController

import androidx.compose.ui.platform.LocalContext
import com.rjschits.finance.models.Expense
import com.rjschits.finance.network.RetrofitClient
import com.rjschits.finance.utils.UserSession
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DailyExpensesScreen(navController: NavController) {
    val context = LocalContext.current
    val userSession = remember { UserSession(context) }
    val userId = userSession.getUserId() ?: ""
    val coroutineScope = rememberCoroutineScope()
    
    val expenses = remember { mutableStateListOf<Expense>() }

    LaunchedEffect(Unit) {
        try {
            val response = RetrofitClient.instance.getExpenses(userId)
            if (response.isSuccessful && response.body()?.status == "success") {
                response.body()?.data?.let {
                    expenses.clear()
                    expenses.addAll(it)
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    val totalSpent = expenses.sumOf { it.amount }.toFloat()

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Daily Expenses", color = Color.White, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = Color.Transparent)
            )
        },
        containerColor = Color.Transparent
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(Color(0xFF2E3192), Color(0xFF1B1464))))
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            ExpenseSummary(totalSpent)
            Spacer(modifier = Modifier.height(16.dp))
            
            var showAddDialog by remember { mutableStateOf(false) }
            Button(onClick = { showAddDialog = true }, modifier = Modifier.fillMaxWidth()) {
                Text("Add Expense")
            }
            
            if (showAddDialog) {
                AddExpenseDialog(
                    onDismiss = { showAddDialog = false },
                    onSave = { title, amount, category ->
                        coroutineScope.launch {
                            try {
                                val response = RetrofitClient.instance.addExpense(userId, title, amount, category)
                                if (response.isSuccessful && response.body()?.status == "success") {
                                    // Refresh list
                                    val refreshResponse = RetrofitClient.instance.getExpenses(userId)
                                    if (refreshResponse.isSuccessful && refreshResponse.body()?.status == "success") {
                                        refreshResponse.body()?.data?.let {
                                            expenses.clear()
                                            expenses.addAll(it)
                                        }
                                    }
                                }
                            } catch (e: Exception) {
                                e.printStackTrace()
                            }
                        }
                        showAddDialog = false
                    }
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(expenses) { expense ->
                    ExpenseRow(expense)
                }
            }
        }
    }
}

@Composable
fun AddExpenseDialog(onDismiss: () -> Unit, onSave: (String, String, String) -> Unit) {
    var title by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("General") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Expense") },
        text = {
            Column {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title") })
                OutlinedTextField(value = amount, onValueChange = { amount = it }, label = { Text("Amount") })
                OutlinedTextField(value = category, onValueChange = { category = it }, label = { Text("Category") })
            }
        },
        confirmButton = {
            Button(onClick = { onSave(title, amount, category) }) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
private fun ExpenseSummary(totalSpent: Float) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.1f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Total Spent", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Text("₹%.2f".format(totalSpent), color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun ExpenseRow(expense: Expense) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.1f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = expense.title, color = Color.White, fontSize = 16.sp)
                Text(text = expense.category, color = Color.White.copy(alpha = 0.7f), fontSize = 12.sp)
            }
            Text(text = "₹${expense.amount}", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }
    }
}

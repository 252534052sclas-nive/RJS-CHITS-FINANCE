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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.rjschits.finance.ui.theme.RJSCHITSFINANCETheme

data class Expense(val description: String, val amount: String)

object ExpensesRepo {
    val expenses = mutableStateListOf<Expense>()
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuickExpensesScreen(navController: NavController) {
    val newExpenses = remember { mutableStateListOf(Expense("", "")) }
    val savedExpenses = ExpensesRepo.expenses

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Quick Expenses", color = Color.White, fontWeight = FontWeight.Bold) },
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
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (savedExpenses.isNotEmpty()) {
                Text("Saved Expenses", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                LazyColumn(modifier = Modifier.weight(1f)) {
                    items(savedExpenses) { expense ->
                        ExpenseRow(expense)
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }

            Text("Add New Expense", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))
            LazyColumn(modifier = Modifier.weight(1f)) {
                itemsIndexed(newExpenses) { index, expense ->
                    ExpenseItem(
                        expense = expense,
                        onExpenseChange = { updatedExpense ->
                            newExpenses[index] = updatedExpense
                        }
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Button(onClick = { newExpenses.add(Expense("", "")) }) {
                    Icon(Icons.Default.Add, contentDescription = "Add Expense")
                    Text("Add Another")
                }
                Button(
                    onClick = {
                        val validNewExpenses = newExpenses.filter { it.description.isNotBlank() && it.amount.isNotBlank() }
                        ExpensesRepo.expenses.addAll(validNewExpenses)
                        newExpenses.clear()
                        newExpenses.add(Expense("", ""))
                    },
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("Save Expenses")
                }
            }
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
            Text(text = expense.description, color = Color.White, fontSize = 16.sp)
            Text(text = "₹${expense.amount}", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }
    }
    Spacer(modifier = Modifier.height(8.dp))
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ExpenseItem(expense: Expense, onExpenseChange: (Expense) -> Unit) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
            value = expense.description,
            onValueChange = { onExpenseChange(expense.copy(description = it)) },
            label = { Text("Expense Description") },
            modifier = Modifier.weight(1f),
            colors = textFieldColors(),
            textStyle = TextStyle(color = Color.White)
        )
        OutlinedTextField(
            value = expense.amount,
            onValueChange = { onExpenseChange(expense.copy(amount = it)) },
            label = { Text("Amount") },
            modifier = Modifier.weight(0.5f),
            colors = textFieldColors(),
            textStyle = TextStyle(color = Color.White)
        )
    }
    Spacer(modifier = Modifier.height(8.dp))
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun textFieldColors() = OutlinedTextFieldDefaults.colors(
    cursorColor = Color.White,
    focusedBorderColor = Color.White,
    unfocusedBorderColor = Color.White.copy(alpha = 0.7f),
    focusedLabelColor = Color.White,
    unfocusedLabelColor = Color.White.copy(alpha = 0.7f)
)

@Preview(showBackground = true)
@Composable
fun QuickExpensesScreenPreview() {
    RJSCHITSFINANCETheme {
        QuickExpensesScreen(rememberNavController())
    }
}

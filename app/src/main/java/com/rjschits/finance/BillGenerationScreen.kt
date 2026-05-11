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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController

data class Bill(val name: String, val amount: String, val dueDate: String, var isPaid: Boolean = false)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BillGenerationScreen(navController: NavController) {
    val bills = remember {
        mutableStateListOf(
            Bill("House Rent", "12,000", "15 Oct, 2023", isPaid = true),
            Bill("Electricity Bill", "1,500", "20 Oct, 2023", isPaid = false)
        )
    }
    var billName by remember { mutableStateOf("") }
    var billAmount by remember { mutableStateOf("") }
    var billDueDate by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Monthly Bills", color = Color.White, fontWeight = FontWeight.Bold) },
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
            LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(bills) { bill ->
                    BillItem(bill = bill, onPayClick = {
                        val index = bills.indexOf(bill)
                        if (index != -1) {
                            bills[index] = bill.copy(isPaid = true)
                        }
                    })
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            AddBillSection(
                billName = billName,
                onBillNameChange = { billName = it },
                billAmount = billAmount,
                onBillAmountChange = { billAmount = it },
                billDueDate = billDueDate,
                onBillDueDateChange = { billDueDate = it },
                onSaveClick = {
                    if (billName.isNotBlank() && billAmount.isNotBlank() && billDueDate.isNotBlank()) {
                        bills.add(Bill(billName, billAmount, billDueDate))
                        billName = ""
                        billAmount = ""
                        billDueDate = ""
                    }
                }
            )
        }
    }
}

@Composable
private fun BillItem(bill: Bill, onPayClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.1f))
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(bill.name, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Text("Due: ${bill.dueDate}", color = Color.White.copy(alpha = 0.7f), fontSize = 14.sp)
                Text("Amount: ₹${bill.amount}", color = Color.White.copy(alpha = 0.9f), fontSize = 16.sp)
            }
            if (bill.isPaid) {
                Text("Paid", color = Color.Green, fontWeight = FontWeight.Bold)
            } else {
                Button(onClick = onPayClick) {
                    Text("Pay")
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddBillSection(
    billName: String,
    onBillNameChange: (String) -> Unit,
    billAmount: String,
    onBillAmountChange: (String) -> Unit,
    billDueDate: String,
    onBillDueDateChange: (String) -> Unit,
    onSaveClick: () -> Unit
) {
    val textFieldColors = OutlinedTextFieldDefaults.colors(
        focusedTextColor = Color.White,
        unfocusedTextColor = Color.White,
        focusedBorderColor = Color.White,
        unfocusedBorderColor = Color.White.copy(alpha = 0.7f),
        focusedLabelColor = Color.White,
        unfocusedLabelColor = Color.White.copy(alpha = 0.7f),
        cursorColor = Color.White
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.Black.copy(alpha = 0.3f), RoundedCornerShape(16.dp))
            .padding(16.dp)
    ) {
        Text("Add New Bill", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp)
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = billName,
            onValueChange = onBillNameChange,
            label = { Text("Bill Name") },
            modifier = Modifier.fillMaxWidth(),
            colors = textFieldColors,
            textStyle = TextStyle(color = Color.White)
        )
        Spacer(modifier = Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = billAmount,
                onValueChange = onBillAmountChange,
                label = { Text("Amount") },
                modifier = Modifier.weight(1f),
                colors = textFieldColors,
                textStyle = TextStyle(color = Color.White)
            )
            OutlinedTextField(
                value = billDueDate,
                onValueChange = onBillDueDateChange,
                label = { Text("Due Date") },
                modifier = Modifier.weight(1f),
                colors = textFieldColors,
                textStyle = TextStyle(color = Color.White)
            )
        }
        Spacer(modifier = Modifier.height(16.dp))
        Button(
            onClick = onSaveClick,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.8f), contentColor = Color.Black)
        ) {
            Text("Save Bill")
        }
    }
}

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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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

import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import com.rjschits.finance.models.Goal as ApiGoal
import com.rjschits.finance.network.RetrofitClient
import com.rjschits.finance.utils.UserSession
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GoalsScreen(navController: NavController) {
    val context = LocalContext.current
    val userSession = remember { UserSession(context) }
    val userId = userSession.getUserId() ?: ""
    val coroutineScope = rememberCoroutineScope()

    val sheetState = rememberModalBottomSheetState()
    var showBottomSheet by remember { mutableStateOf(false) }

    val goals = remember { mutableStateListOf<ApiGoal>() }

    LaunchedEffect(Unit) {
        try {
            val response = RetrofitClient.instance.getGoals(userId)
            if (response.isSuccessful && response.body()?.status == "success") {
                response.body()?.data?.let {
                    goals.clear()
                    goals.addAll(it)
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Financial Goals", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 24.sp) },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = Color.Transparent)
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showBottomSheet = true }) {
                Icon(Icons.Default.Add, contentDescription = "Add Goal")
            }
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
            val totalSaved = goals.sumOf { it.savedAmount }
            val totalTarget = goals.sumOf { it.targetAmount }
            TotalSavedCard(totalSaved, totalTarget)
            Spacer(modifier = Modifier.height(16.dp))
            Row {
                Text("Active Goals", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.weight(1f))
                Text(goals.size.toString(), color = Color.White, modifier = Modifier.background(Color.White.copy(alpha = 0.2f), RoundedCornerShape(8.dp)).padding(horizontal = 8.dp))
            }
            Spacer(modifier = Modifier.height(8.dp))
            LazyColumn(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                items(goals) { goal ->
                    GoalItem(goal)
                }
            }
        }
        if (showBottomSheet) {
            ModalBottomSheet(
                onDismissRequest = { showBottomSheet = false },
                sheetState = sheetState
            ) {
                // For now, new goals added locally, can add API call here too if desired
                NewSavingsGoalContent(
                    onSave = { newGoal ->
                        // goals.add(newGoal) // Should actually call an addGoal API if it exists
                        showBottomSheet = false
                    },
                    onDismiss = { showBottomSheet = false }
                )
            }
        }
    }
}

@Composable
fun TotalSavedCard(saved: Double, target: Double) {
    val progress = if (target > 0) (saved / target).toFloat() else 0f
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.1f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Total Saved", color = Color.White.copy(alpha = 0.7f))
            Text("₹${saved.toInt()}", color = Color.White, fontSize = 36.sp, fontWeight = FontWeight.Bold)
            LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth())
            Row {
                Text("${(progress * 100).toInt()}% OF TOTAL TARGET", color = Color.White.copy(alpha = 0.7f), fontSize = 12.sp)
                Spacer(modifier = Modifier.weight(1f))
                Text("₹${target.toInt()}", color = Color.White.copy(alpha = 0.7f), fontSize = 12.sp)
            }
        }
    }
}

@Composable
fun GoalItem(goal: ApiGoal) {
    val progress = if (goal.targetAmount > 0) (goal.savedAmount / goal.targetAmount).toFloat() else 0f
    val amountToGo = goal.targetAmount - goal.savedAmount

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.1f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(goal.title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                Spacer(modifier = Modifier.weight(1f))
                Text("₹${goal.savedAmount.toInt()}", color = Color.White, fontWeight = FontWeight.Bold)
                Text("/₹${goal.targetAmount.toInt()}", color = Color.White.copy(alpha = 0.7f))
            }
            Text("Target: ${goal.deadline}", color = Color.White.copy(alpha = 0.7f), fontSize = 12.sp)
            Spacer(modifier = Modifier.height(8.dp))
            LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth())
            Row {
                Text("${(progress * 100).toInt()}% SAVED", color = Color.White.copy(alpha = 0.7f), fontSize = 12.sp)
                Spacer(modifier = Modifier.weight(1f))
                Text("₹${amountToGo.toInt()} TO GO", color = Color.White.copy(alpha = 0.7f), fontSize = 12.sp)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewSavingsGoalContent(onSave: (ApiGoal) -> Unit, onDismiss: () -> Unit) {
    var goalName by remember { mutableStateOf("") }
    var targetAmount by remember { mutableStateOf("") }
    var targetDate by remember { mutableStateOf("") }

    val textFieldColors = OutlinedTextFieldDefaults.colors(
        focusedTextColor = Color.White,
        unfocusedTextColor = Color.White,
        focusedBorderColor = Color.White,
        unfocusedBorderColor = Color.White.copy(alpha = 0.7f),
        focusedLabelColor = Color.White,
        unfocusedLabelColor = Color.White.copy(alpha = 0.7f),
        cursorColor = Color.White,
        focusedContainerColor = Color.Black,
        unfocusedContainerColor = Color.Black
    )

    Column(modifier = Modifier.padding(16.dp).background(Color.Black)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("New Savings Goal", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White)
            Spacer(modifier = Modifier.weight(1f))
            IconButton(onClick = onDismiss) {
                Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White)
            }
        }
        OutlinedTextField(
            value = goalName,
            onValueChange = { goalName = it },
            label = { Text("e.g. Dream House") },
            modifier = Modifier.fillMaxWidth(),
            colors = textFieldColors,
            textStyle = TextStyle(color = Color.White)
        )
        Spacer(modifier = Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = targetAmount,
                onValueChange = { targetAmount = it },
                label = { Text("Target Amount") },
                modifier = Modifier.weight(1f),
                colors = textFieldColors,
                textStyle = TextStyle(color = Color.White)
            )
            OutlinedTextField(
                value = targetDate,
                onValueChange = { targetDate = it },
                label = { Text("Target Date") },
                modifier = Modifier.weight(1f),
                colors = textFieldColors,
                textStyle = TextStyle(color = Color.White)
            )
        }
        Spacer(modifier = Modifier.height(16.dp))
        Button(
            onClick = {
                val newGoal = ApiGoal(
                    id = "",
                    userId = "",
                    title = goalName,
                    targetAmount = targetAmount.toDoubleOrNull() ?: 0.0,
                    savedAmount = 0.0,
                    deadline = targetDate
                )
                onSave(newGoal)
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Save Goal")
        }
    }
}

@Preview(showBackground = true)
@Composable
fun GoalsScreenPreview() {
    RJSCHITSFINANCETheme {
        GoalsScreen(rememberNavController())
    }
}

package com.rjschits.finance

import android.media.MediaPlayer
import android.widget.Toast
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.rjschits.finance.ui.theme.RJSCHITSFINANCETheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuickPaymentScreen(
    navController: NavController,
    chitName: String?,
    amount: String?
) {
    var selectedChitGroup by remember { mutableStateOf(chitName ?: "Chit Group A") }
    var paymentAmount by remember { mutableStateOf(amount ?: "5000") }
    var paymentSuccess by remember { mutableStateOf(false) }
    val context = LocalContext.current

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Make Payment", color = Color.White, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = Color.Transparent)
            )
        },
        bottomBar = {
            if (!paymentSuccess) {
                Button(
                    onClick = {
                        Toast.makeText(context, "Payment of ₹$paymentAmount for $selectedChitGroup successful", Toast.LENGTH_LONG).show()
                        paymentSuccess = true
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(text = "Pay Now")
                }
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
            if (paymentSuccess) {
                PaymentSuccessMessage()
            } else {
                Text("Select Chit Group", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                ChitGroupSelector(selectedChitGroup = selectedChitGroup, onSelectionChange = { selectedChitGroup = it })
                Spacer(modifier = Modifier.height(16.dp))
                Text("Payment Amount", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                OutlinedTextField(
                    value = paymentAmount,
                    onValueChange = { paymentAmount = it },
                    leadingIcon = { Text("₹", fontSize = 24.sp, color = Color.White) },
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = TextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        cursorColor = Color.White,
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        focusedIndicatorColor = Color.White,
                        unfocusedIndicatorColor = Color.White.copy(alpha = 0.7f),
                        focusedLabelColor = Color.White,
                        unfocusedLabelColor = Color.White.copy(alpha = 0.7f)
                    )
                )
                Spacer(modifier = Modifier.height(16.dp))
                PaymentSummary(paymentAmount)
                Spacer(modifier = Modifier.height(16.dp))
                PaymentMethod()
            }
        }
    }
}

@Composable
fun PaymentSuccessMessage() {
    val context = LocalContext.current
    val strokeWidth = 10.dp
    val checkMarkProgress = remember { Animatable(0f) }
    val path = remember { Path() }

    LaunchedEffect(Unit) {
        try {
            val mediaPlayer = MediaPlayer.create(context, R.raw.payment_success)
            mediaPlayer?.let { mp ->
                mp.start()
                mp.setOnCompletionListener { 
                    it.release() 
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        checkMarkProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 1000)
        )
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Canvas(
            modifier = Modifier.size(100.dp)
        ) {
            path.reset()
            path.moveTo(size.width * 0.2f, size.height * 0.5f)
            path.lineTo(size.width * 0.45f, size.height * 0.7f)
            path.lineTo(size.width * 0.8f, size.height * 0.3f)
            drawPath(
                path,
                color = Color.White,
                style = Stroke(width = strokeWidth.toPx() * checkMarkProgress.value)
            )
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text("Payment Successful!", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun ChitGroupSelector(selectedChitGroup: String, onSelectionChange: (String) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onSelectionChange("Chit Group A") },
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = if (selectedChitGroup == "Chit Group A") Color.White.copy(alpha = 0.2f) else Color.White.copy(alpha = 0.1f))
        ) {
            Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Chit Group A", color = Color.White, fontWeight = FontWeight.Bold)
                    Text("Due: ₹5,000", color = Color.White.copy(alpha = 0.7f))
                }
                RadioButton(selected = selectedChitGroup == "Chit Group A", onClick = { onSelectionChange("Chit Group A") })
            }
        }
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onSelectionChange("Chit Group B") },
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = if (selectedChitGroup == "Chit Group B") Color.White.copy(alpha = 0.2f) else Color.White.copy(alpha = 0.1f))
        ) {
            Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Chit Group B", color = Color.White, fontWeight = FontWeight.Bold)
                    Text("Due: ₹5,000", color = Color.White.copy(alpha = 0.7f))
                }
                RadioButton(selected = selectedChitGroup == "Chit Group B", onClick = { onSelectionChange("Chit Group B") })
            }
        }
    }
}

@Composable
fun PaymentSummary(amount: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.1f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Payment Summary", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp)
            Spacer(modifier = Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth()) {
                Text("Payment Amount", color = Color.White.copy(alpha = 0.7f), modifier = Modifier.weight(1f))
                Text("₹$amount", color = Color.White)
            }
            Row(modifier = Modifier.fillMaxWidth()) {
                Text("Processing Fee", color = Color.White.copy(alpha = 0.7f), modifier = Modifier.weight(1f))
                Text("₹0", color = Color.White)
            }
            Row(modifier = Modifier.fillMaxWidth()) {
                Text("Total Amount", color = Color.White, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                Text("₹$amount", color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun PaymentMethod() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.1f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Payment Method", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp)
            Spacer(modifier = Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.CreditCard, contentDescription = "Payment method", tint = Color.White)
                Spacer(modifier = Modifier.padding(8.dp))
                Column {
                    Text("Razorpay", color = Color.White, fontWeight = FontWeight.Bold)
                    Text("UPI, Cards, Net Banking & More", color = Color.White.copy(alpha = 0.7f))
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun QuickPaymentScreenPreview() {
    RJSCHITSFINANCETheme {
        QuickPaymentScreen(rememberNavController(), "Chit Group A", "5000")
    }
}

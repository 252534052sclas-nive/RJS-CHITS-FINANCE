package com.rjschits.finance

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavController
import com.rjschits.finance.utils.UserSession
import androidx.compose.ui.unit.dp

@Composable
fun AdminHomeScreen(navController: NavController) {
    val context = LocalContext.current
    val userSession = UserSession(context)
    
    Scaffold(
        containerColor = Color.White
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(text = "Welcome Admin")
                androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(16.dp))
                Button(onClick = { navController.navigate("chitOverview") }) {
                    Text(text = "Manage Chits")
                }
                androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(8.dp))
                Button(onClick = {
                    userSession.logout()
                    navController.navigate("login") {
                        popUpTo("adminHome") { inclusive = true }
                    }
                }) {
                    Text(text = "Logout")
                }
            }
        }
    }
}

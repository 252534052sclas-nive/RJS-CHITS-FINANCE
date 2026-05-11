
package com.rjschits.finance

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CurrencyRupee
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.rjschits.finance.ui.theme.RJSCHITSFINANCETheme
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(navController: NavController) {
    var startAnimation by remember { mutableStateOf(false) }
    val alphaAnim = animateFloatAsState(
        targetValue = if (startAnimation) 1f else 0f,
        animationSpec = tween(
            durationMillis = 3000
        ),
        label = ""
    )

    val context = androidx.compose.ui.platform.LocalContext.current
    val userSession = remember { com.rjschits.finance.utils.UserSession(context) }

    LaunchedEffect(key1 = true) {
        startAnimation = true
        delay(4000)
        navController.popBackStack()
        
        if (userSession.isLoggedIn()) {
            val role = userSession.getUserRole()
            if (role == "admin") {
                navController.navigate("adminHome")
            } else {
                navController.navigate("home")
            }
        } else {
            navController.navigate("login")
        }
    }

    Splash(alpha = alphaAnim.value)
}

@Composable
fun Splash(alpha: Float) {
    Column(
        modifier = Modifier
            .background(Brush.verticalGradient(listOf(Color(0xFF2E3192), Color(0xFF6A3DE8))))
            .fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(80.dp)
                .background(Color.White, RoundedCornerShape(16.dp))
                .padding(16.dp)
                .alpha(alpha),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.CurrencyRupee,
                contentDescription = "Logo",
                tint = Color(0xFF2E3192),
                modifier = Modifier.fillMaxSize()
            )
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "RJS CHITS",
            modifier = Modifier.alpha(alpha),
            color = Color.White
        )
        Text(
            text = "& FINANCE",
            modifier = Modifier.alpha(alpha),
            color = Color.White
        )
        Spacer(modifier = Modifier.height(32.dp))
        CircularProgressIndicator(
            color = Color.White,
            modifier = Modifier.alpha(alpha)
        )
    }
}

@Preview
@Composable
fun SplashScreenPreview() {
    RJSCHITSFINANCETheme {
        Splash(1f)
    }
}

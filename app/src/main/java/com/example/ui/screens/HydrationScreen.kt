package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.viewmodels.MainViewModel

@Composable
fun HydrationScreen(viewModel: MainViewModel) {
    val todayHydration by viewModel.todayHydration.collectAsState()
    val dailyGoal = 2500 // 2.5L default goal
    val progress = ((todayHydration ?: 0).toFloat() / dailyGoal).coerceIn(0f, 1f)
    val animatedProgress by animateFloatAsState(targetValue = progress, label = "WaterProgress")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(32.dp))
        Text("Hydration", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(32.dp))

        // Water Glass Visualization
        Box(
            modifier = Modifier
                .size(200.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.BottomCenter
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(animatedProgress)
                    .background(Color(0xFF29B6F6))
            )
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    "${todayHydration ?: 0} ml",
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.Bold,
                    color = if (animatedProgress > 0.5f) Color.White else MaterialTheme.colorScheme.onSurface
                )
                Text(
                    "/ $dailyGoal ml",
                    style = MaterialTheme.typography.bodyLarge,
                    color = if (animatedProgress > 0.5f) Color.White.copy(alpha = 0.8f) else Color.Gray
                )
            }
        }

        Spacer(modifier = Modifier.height(48.dp))

        // Buttons
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            HydrationButton("+250ml") { viewModel.addHydration(250) }
            HydrationButton("+500ml") { viewModel.addHydration(500) }
        }
        Spacer(modifier = Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            HydrationButton("+750ml") { viewModel.addHydration(750) }
            HydrationButton("+1000ml") { viewModel.addHydration(1000) }
        }
        
        Spacer(modifier = Modifier.weight(1f))
        TextButton(onClick = { viewModel.resetHydration() }) {
            Text("Reset Today's Intake", color = MaterialTheme.colorScheme.error)
        }
    }
}

@Composable
fun HydrationButton(label: String, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .width(120.dp)
            .height(56.dp)
    ) {
        Text(label, style = MaterialTheme.typography.titleMedium)
    }
}

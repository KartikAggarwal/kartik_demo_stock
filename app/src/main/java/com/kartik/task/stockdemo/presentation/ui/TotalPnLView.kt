package com.kartik.task.stockdemo.presentation.ui

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kartik.task.stockdemo.presentation.HoldingUIState
import com.kartik.task.stockdemo.presentation.viewmodel.HoldingViewModel


@Composable
fun TotalPnLView(userHoldingState: HoldingUIState.Success, onToggle: () -> Unit) {

    val rotation by animateFloatAsState(
        targetValue = if (userHoldingState.isSummaryExpanded) 180f else 0f,
        animationSpec = tween(durationMillis = 300)
    )

    Card(
        modifier = Modifier
            .clickable { onToggle() }
            .animateContentSize(),
        colors = CardDefaults.cardColors(Color(0xFFF5F5F5)),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
            if (userHoldingState.isSummaryExpanded) {
                Spacer(modifier = Modifier.height(10.dp))

                ItemRow(
                    title = "Current Value*",
                    value = "₹ ${"%.2f".format(userHoldingState.summary.currentValue)}",
                    titleColor = Color.DarkGray,
                    valueColor = Color.DarkGray
                )

                Spacer(modifier = Modifier.height(16.dp))

                ItemRow(
                    title = "Total Investment*",
                    value = "₹ ${"%.2f".format(userHoldingState.summary.totalInvestment)}",
                    titleColor = Color.DarkGray,
                    valueColor = Color.DarkGray
                )

                Spacer(modifier = Modifier.height(16.dp))

                ItemRow(
                    title = "Today's Profit & Loss*",
                    value = "₹ ${"%.2f".format(userHoldingState.summary.todayPNL)}",
                    titleColor = Color.DarkGray,
                    valueColor = if (userHoldingState.summary.todayPNL >= 0) Color(0xFF4CAF50) else Color.Red
                )

                Spacer(modifier = Modifier.height(16.dp))

                HorizontalDivider()

                Spacer(modifier = Modifier.height(16.dp))
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Profit & Loss*",
                        color = Color.DarkGray,
                        fontSize = 14.sp
                    )

                    Icon(
                        imageVector = Icons.Default.KeyboardArrowUp,
                        contentDescription = "Expand Arrow",
                        tint = Color.DarkGray,
                        modifier = Modifier
                            .padding(start = 12.dp)
                            .size(16.dp)
                            .graphicsLayer { rotationZ = rotation }
                    )
                }

                Text(
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Normal,
                    fontSize = 14.sp,
                    color = if (userHoldingState.summary.totalPNL >= 0) Color(0xFF4CAF50) else Color.Red,
                    text = userHoldingState.totalPnL
                )
            }
        }
    }
}

@Composable
fun ItemRow(
    title: String,
    value: String,
    titleColor: Color,
    valueColor: Color
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = title,
            color = titleColor,
            fontSize = 14.sp
        )

        Text(
            style = MaterialTheme.typography.bodyMedium,
            fontSize = 14.sp,
            color = valueColor,
            text = value
        )
    }
}
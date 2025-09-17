package com.kartik.task.stockdemo.presentation.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kartik.task.stockdemo.domain.model.UserHoldingModel

@Composable
fun HoldingListItem(holding: UserHoldingModel) {
    Column(modifier = Modifier.padding(vertical = 12.dp, horizontal = 16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = holding.symbol,
                fontWeight = FontWeight.Medium,
                style = MaterialTheme.typography.bodyMedium
            )
            Text(
                style = MaterialTheme.typography.bodyMedium,
                text = buildAnnotatedString {
                    withStyle(style = SpanStyle(fontSize = 12.sp, color = Color.Gray)) {
                        append("LTP: ")
                    }
                    withStyle(
                        style = SpanStyle(
                            fontSize = MaterialTheme.typography.bodyMedium.fontSize,
                            fontWeight = MaterialTheme.typography.bodyMedium.fontWeight,
                            fontFamily = MaterialTheme.typography.bodyMedium.fontFamily,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    ) {
                        append("₹ ${"%.2f".format(holding.ltp)}")
                    }
                }
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {

            Text(
                style = MaterialTheme.typography.bodyMedium,
                text = buildAnnotatedString {
                    withStyle(style = SpanStyle(fontSize = 12.sp, color = Color.Gray)) {
                        append("Net Qty: ")
                    }
                    withStyle(
                        style = SpanStyle(
                            fontSize = MaterialTheme.typography.bodyMedium.fontSize,
                            fontWeight = MaterialTheme.typography.bodyMedium.fontWeight,
                            fontFamily = MaterialTheme.typography.bodyMedium.fontFamily,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    ) {
                        append("₹ ${"%.2f".format(holding.quantity.toDouble())}")
                    }
                }
            )

            val pnl = (holding.ltp - holding.avgPrice) * holding.quantity.toDouble()
            val pnlColor = if (pnl >= 0) Color(0xFF4CAF50) else Color.Red

            Text(
                style = MaterialTheme.typography.bodyMedium,
                text = buildAnnotatedString {
                    withStyle(style = SpanStyle(fontSize = 12.sp, color = Color.Gray)) {
                        append("P&L: ")
                    }
                    withStyle(
                        style = SpanStyle(
                            color = pnlColor,
                            fontSize = MaterialTheme.typography.bodyMedium.fontSize,
                            fontWeight = MaterialTheme.typography.bodyMedium.fontWeight,
                            fontFamily = MaterialTheme.typography.bodyMedium.fontFamily
                        )
                    ) {
                        append("₹ ${"%.2f".format(pnl)}")
                    }
                }
            )
        }
    }
}

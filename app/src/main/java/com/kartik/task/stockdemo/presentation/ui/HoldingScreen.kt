package com.kartik.task.stockdemo.presentation.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.kartik.task.stockdemo.presentation.viewmodel.HoldingViewModel

@Composable
fun HoldingScreen(modifier: Modifier = Modifier, viewModel: HoldingViewModel) {
    val holdings by viewModel.userHoldings.collectAsState()
    val isConnected by viewModel.isNetworkConnected.collectAsState()
    val isDataAvailable by viewModel.isDataAvailable.collectAsState()

    Column(
        modifier = modifier
            .fillMaxSize()
    ) {
        AnimatedVisibility(!isConnected) {
            NoInternetBanner()
        }
        Box {
            if (!isDataAvailable) {
                NoDataView(onRefresh = { viewModel.fetchUserHoldings() })
            } else {
                Box(
                    modifier = Modifier.padding(vertical = 16.dp)
                ) {
                    LazyColumn(
                        contentPadding = PaddingValues(bottom = 40.dp)
                    ) {
                        items(holdings) { holding ->
                            HoldingListItem(holding)
                            HorizontalDivider(Modifier.height(0.5.dp))
                        }
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .align(Alignment.BottomCenter)
                    ) {
                        TotalPnLView(viewModel)
                    }
                }
            }
        }
    }
}

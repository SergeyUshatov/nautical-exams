package com.sergius.exam.presentation.store

import android.app.Activity
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sergius.billing.data.model.ProductInfo
import com.sergius.billing.data.model.SubscriptionsDataState
import com.sergius.core.presentation.designsystem.NauticalExamsTheme
import com.sergius.core.presentation.designsystem.components.NauticalExamsScaffold
import org.koin.androidx.compose.koinViewModel

@Composable
fun SubscribeScreenRoot(
    viewModel: StoreViewModel = koinViewModel(),
    onPurchaseInitiated: (ProductInfo, Activity) -> Unit
) {

    val activity = LocalActivity.current as Activity
    val state by viewModel.state.collectAsStateWithLifecycle()

    when (val dataState = state.subscriptionsDataState) {
        is SubscriptionsDataState.Success -> {

            SubscribeScreen(
                products = state.products,
                onAction = { action ->
                    when (action) {
                        SubscribeScreenAction.OnSubscribeFor1MonthClick -> {
                            viewModel.subscribe(activity, "1-month")
                        }

                        SubscribeScreenAction.OnSubscribeFor3MonthClick -> {
                            viewModel.subscribe(activity, "3-month")
                        }

                    }
                }
            )

        }

        is SubscriptionsDataState.Error -> {
            SubscribeScreenError(
                message = dataState.message,
                onAction = { action ->
                    when (action) {
                        SubscribeScreenAction.OnQuerySubscriptionsTryAgainClick -> {
                            viewModel.queryProducts()
                        }

                    }
                }
            )
        }

        else -> {
            CircularProgressIndicator()
        }
    }
}

@Composable
private fun SubscribeScreen(
    products: List<ProductInfo>,
    onAction: (SubscribeScreenAction) -> Unit,
) {
    NauticalExamsScaffold(
        bottomBar = {}
    ) { innerPadding ->
        Spacer(Modifier.height(16.dp))
        LazyColumn(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(products, key = { it.id }) { productInfo ->
                SubscriptionCard(
                    productInfo = productInfo,
                    modifier = Modifier.fillMaxWidth(),
                    onAction = { onAction(SubscribeScreenAction.OnSubscribeClick(productInfo)) },
                )
            }
        }
    }
}

@Composable
private fun SubscriptionCard(
    productInfo: ProductInfo,
    modifier: Modifier = Modifier,
    onAction: () -> Unit,
) {
    Card(
        modifier = Modifier
            .padding(horizontal = 16.dp)
            .fillMaxWidth()
            .clickable(onClick = onAction),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            // Заголовок и Цена (Выделяем самое главное)
            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = productInfo.title,
                    style = MaterialTheme.typography.headlineMedium
                )
                Text(
                    text = productInfo.price,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Spacer(Modifier.height(8.dp))

            // Период и Описание (Подробности)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Star, contentDescription = "Premium", tint = MaterialTheme.colorScheme.secondary)
                Spacer(Modifier.width(8.dp))
                Text(
                    text = productInfo.description,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            Spacer(Modifier.height(4.dp))
            Text(
                text = "Period: ${productInfo.description}",
                style = MaterialTheme.typography.bodySmall,
                color = Color.Gray
            )
        }
    }
}

@Composable
private fun SubscribeScreenError(
    message: String,
    onAction: (SubscribeScreenAction) -> Unit,
) {
    NauticalExamsScaffold(
        modifier = Modifier,
        bottomBar = {}
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = message,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.error
            )

            Button(
                onClick = {
                    onAction(SubscribeScreenAction.OnQuerySubscriptionsTryAgainClick)
                }) {
                Text("Try again")
            }
        }
    }
}

@Preview
@Composable
fun SubscribeScreenPreview() {
    val products = listOf(
        ProductInfo(
            id = "1",
            title = "Pro 1 month",
            description = "Access to all features for 1 month",
            price = "$35.99",
            offerToken = "token"
        ),
        ProductInfo(
            id = "2",
            title = "Pro 3 month",
            description = "Access to all features for 3 month",
            price = "$85.99",
            offerToken = "token"
        )
    )
    NauticalExamsTheme {
        SubscribeScreen(
            products = products,
            onAction = { },
        )
    }
}

@Preview
@Composable
fun SubscribeScreenErrorPreview() {
    NauticalExamsTheme {
        SubscribeScreenError(
            message = "Failed to load subscriptions. Please try again.",
            onAction = { }
        )
    }
}
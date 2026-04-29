package com.sergius.exam.presentation.store

import android.app.Activity
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sergius.billing.data.model.ProductInfo
import com.sergius.billing.data.model.SubscriptionsDataState
import com.sergius.core.presentation.designsystem.NauticalExamsGoldDark
import com.sergius.core.presentation.designsystem.NauticalExamsGoldLight
import com.sergius.core.presentation.designsystem.NauticalExamsGoldMid
import com.sergius.core.presentation.designsystem.NauticalExamsTheme
import com.sergius.core.presentation.designsystem.NauticalExamsWhite
import com.sergius.core.presentation.designsystem.SubscribeIcon
import com.sergius.core.presentation.designsystem.components.NauticalExamsScaffold
import com.sergius.exam.presentation.R
import org.koin.androidx.compose.koinViewModel

@Composable
fun SubscribeScreenRoot(
    viewModel: StoreViewModel = koinViewModel(),
) {

    val activity = LocalActivity.current as Activity
    val state by viewModel.state.collectAsStateWithLifecycle()
    val isPremiumUser by viewModel.isPremiumUser.collectAsStateWithLifecycle()

    when (val dataState = state.subscriptionsDataState) {
        is SubscriptionsDataState.Success -> {

            SubscribeScreen(
                isPremiumUser = isPremiumUser,
                products = dataState.products,
                onAction = { action ->
                    when (action) {
                        is SubscribeScreenAction.OnSubscribeClick -> {
                            viewModel.subscribe(activity, action.productInfo)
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
    isPremiumUser: Boolean,
    products: List<ProductInfo>,
    onAction: (SubscribeScreenAction) -> Unit,
) {
    NauticalExamsScaffold(
        bottomBar = {}
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = if (isPremiumUser) {
                    stringResource(R.string.you_are_a_premium_user)
                } else {
                    stringResource(R.string.you_are_not_a_premium_user)
                },
                style = MaterialTheme.typography.headlineMedium,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .padding(
                        horizontal = 16.dp,
                        vertical = 16.dp
                    )
                    .fillMaxWidth(),
            )

            Spacer(Modifier.height(16.dp))
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize(),
                verticalArrangement = Arrangement.Top
            ) {
                items(products, key = { it.id }) { productInfo ->
                    SubscriptionCard(
                        productInfo = productInfo,
                        modifier = Modifier
                            .fillMaxWidth(),
                        onAction = { onAction(SubscribeScreenAction.OnSubscribeClick(productInfo)) },
                    )
                }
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
    val roundCornerSize = 20.dp
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp)
            .shadow(
                elevation = 8.dp,
                shape = RoundedCornerShape(roundCornerSize)
            ),
        colors = CardDefaults.cardColors(
            containerColor = NauticalExamsWhite,
        ),
    ) {
        Card(
            modifier = modifier
                .fillMaxSize()
                .clickable(onClick = onAction)
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            NauticalExamsGoldDark,
                            NauticalExamsGoldMid,
                            NauticalExamsGoldLight,
                        )
                    ),
                    shape = RoundedCornerShape(roundCornerSize)
                )
                .border(
                    width = 2.dp,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            NauticalExamsGoldDark,
                            NauticalExamsGoldLight,
                            NauticalExamsGoldMid
                        )
                    ),
                    shape = RoundedCornerShape(roundCornerSize)
                ),
            colors = CardDefaults.cardColors(
                containerColor = Color.Transparent,
            ),
        ) {
            SubscribeCardContent(productInfo)
        }
    }
}

@Composable
private fun SubscribeCardContent(productInfo: ProductInfo) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {

        Column(
            modifier = Modifier
                .weight(3f),
            horizontalAlignment = Alignment.Start
        ) {
            Row(
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(
                    SubscribeIcon,
                    contentDescription = "Premium",
                    tint = MaterialTheme.colorScheme.onPrimary
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = productInfo.name,
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onPrimary
                )
            }

            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = productInfo.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onPrimary
                )
            }
        }

        VerticalDivider(
            modifier = Modifier
                .padding(horizontal = 8.dp)
                .fillMaxHeight(),
            thickness = 1.dp,
            color = MaterialTheme.colorScheme.onPrimary
        )

        Text(
            text = productInfo.price,
            style = MaterialTheme.typography.titleLarge,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .weight(1f),
            color = MaterialTheme.colorScheme.onPrimary
        )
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
                .padding(horizontal = 16.dp)
                .fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = message,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.error
            )

            Spacer(Modifier.height(16.dp))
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
            name = "Pro 1 month",
            title = "this is the title",
            description = "Access to all features for 1 month",
            price = "$35.99",
            offerToken = "token"
        ),
        ProductInfo(
            id = "2",
            name = "Pro 3 month",
            title = "this is the title",
            description = "Access to all features for 3 month",
            price = "$85.99",
            offerToken = "token"
        )
    )
    NauticalExamsTheme {
        SubscribeScreen(
            isPremiumUser = true,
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
            message = "Failed to load subscriptions.",
            onAction = { }
        )
    }
}
package com.sergius.exam.presentation.store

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
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Devices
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
import com.sergius.core.presentation.designsystem.TickIcon
import com.sergius.core.presentation.designsystem.components.NauticalExamsLayout
import com.sergius.core.presentation.designsystem.isLandscape
import com.sergius.exam.presentation.R
import com.sergius.exam.presentation.components.ExamsRailNavigationBar
import com.sergius.exam.presentation.components.ExamsScaffoldNavigationBar
import com.sergius.exam.presentation.components.LoadingScreen
import org.koin.androidx.compose.koinViewModel
import kotlin.collections.List

@Composable
fun SubscribeScreenRoot(
    viewModel: StoreViewModel = koinViewModel(),
    bottomBar: @Composable () -> Unit,
) {
    val activity = LocalActivity.current
    val isLandscape = isLandscape()
    if (activity == null) {
        LoadingScreen(
            navigationBar = bottomBar,
            isLandscape = isLandscape
        )
    } else {
        val state by viewModel.state.collectAsStateWithLifecycle()

        when (val dataState = state.subscriptionsDataState) {
            is SubscriptionsDataState.Success -> {

                if (state.isPremiumUser) {
                    SubscribedScreen(
                        navigationBar = bottomBar,
                        isLandscape = isLandscape,
                        purchaseStartTime = state.purchaseStartTime,
                        purchaseEndTime = state.purchaseEndTime,
                    )
                } else {
                    SubscribeScreen(
                        bottomBar = bottomBar,
                        products = dataState.products,
                        isLandscape = isLandscape,
                        onAction = { action ->
                            when (action) {
                                is SubscribeScreenAction.OnSubscribeClick -> {
                                    viewModel.subscribe(activity, action.productInfo)
                                }
                            }
                        }
                    )
                }
            }

            is SubscriptionsDataState.Error -> {
                SubscribeScreenError(
                    navigationBar = bottomBar,
                    message = dataState.message,
                    isLandscape = isLandscape,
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
                LoadingScreen(
                    navigationBar = bottomBar,
                    isLandscape = isLandscape
                )
            }
        }
    }
}

@Composable
private fun SubscribedScreen(
    purchaseStartTime: String?,
    purchaseEndTime: String?,
    isLandscape: Boolean,
    navigationBar: @Composable () -> Unit,
) {
    NauticalExamsLayout(
        navigationBar = navigationBar,
        isLandscape = isLandscape
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (isLandscape) {
                AlreadySubscribedContentLandscape(
                    purchaseStartTime = purchaseStartTime,
                    purchaseEndTime = purchaseEndTime
                )
            } else {
                AlreadySubscribedContentPortrait(
                    purchaseStartTime = purchaseStartTime,
                    purchaseEndTime = purchaseEndTime
                )
            }
        }
    }
}

@Composable
fun AlreadySubscribedContentLandscape(
    purchaseStartTime: String?,
    purchaseEndTime: String?
) {
    Row(
        modifier = Modifier
            .padding(16.dp)
            .fillMaxSize(),
        horizontalArrangement = Arrangement.Start,
        verticalAlignment = Alignment.Top
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight(),
            horizontalAlignment = Alignment.Start,
            verticalArrangement = Arrangement.Top
        ) {
            AlreadySubscribedContentPortrait(
                purchaseStartTime = purchaseStartTime,
                purchaseEndTime = purchaseEndTime
            )
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Top
        ) {

        }
    }
}

@Composable
private fun AlreadySubscribedContentPortrait(
    purchaseStartTime: String?,
    purchaseEndTime: String?
) {
    AlreadyPremiumUserText()
    SubscriptionDetailsText()

    Spacer(Modifier.height(8.dp))
    SubscriptionDetails(
        purchaseStartTime = purchaseStartTime,
        purchaseEndTime = purchaseEndTime
    )
}

@Composable
private fun SubscriptionDetails(purchaseStartTime: String?, purchaseEndTime: String?) {
    Column(
        modifier = Modifier
            .padding(horizontal = 16.dp)
            .fillMaxWidth()
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        NauticalExamsGoldDark,
                        NauticalExamsGoldLight,
                        NauticalExamsGoldMid
                    )
                ),
                shape = RoundedCornerShape(16.dp)
            ),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.Start
    ) {
        SubscriptionDetailRow(itemKey = stringResource(R.string.purchase_date), value = purchaseStartTime)
        SubscriptionDetailsHorizontalDivider()
        SubscriptionDetailRow(itemKey = stringResource(R.string.subscription_ends), value = purchaseEndTime)
    }
}

@Composable
private fun SubscriptionDetailsText() {
    Text(
        text = stringResource(R.string.subscription_details),
        style = MaterialTheme.typography.headlineSmall,
        color = MaterialTheme.colorScheme.secondary,
        textAlign = TextAlign.Center,
        modifier = Modifier
            .padding(horizontal = 16.dp)
            .fillMaxWidth(),
    )
}

@Composable
private fun AlreadyPremiumUserText() {
    Text(
        text = stringResource(R.string.you_are_a_premium_user),
        style = MaterialTheme.typography.headlineMedium,
        textAlign = TextAlign.Center,
        modifier = Modifier
            .padding(16.dp)
            .fillMaxWidth(),
    )
}

@Composable
private fun SubscriptionDetailRow(
    itemKey: String,
    value: String? = null,
) {
    Row(
        modifier = Modifier
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .fillMaxWidth()
            .height(IntrinsicSize.Min),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Start
    ) {
        Text(
            text = itemKey,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.secondary,
            textAlign = TextAlign.Start,
            modifier = Modifier
                .padding(start = 16.dp)
                .weight(2f),
        )

        SubscriptionDetailVerticalDivider()

        Text(
            text = value ?: stringResource(R.string.unknown),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.secondary,
            textAlign = TextAlign.End,
            modifier = Modifier
                .padding(end = 16.dp)
                .weight(1f),
        )
    }
}

@Composable
private fun SubscribeScreen(
    products: List<ProductInfo>,
    isLandscape: Boolean,
    onAction: (SubscribeScreenAction) -> Unit,
    bottomBar: @Composable () -> Unit,
) {
    NauticalExamsLayout(
        navigationBar = bottomBar,
        isLandscape = isLandscape
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (isLandscape) {
                SubscribeContentLandscape(
                    products = products,
                    onAction = onAction
                )
            } else {
                SubscribeContentPortrait(
                    products = products,
                    onAction = onAction
                )
            }
        }
    }
}

@Composable
fun SubscribeContentLandscape(
    products: List<ProductInfo>,
    onAction: (SubscribeScreenAction) -> Unit
) {
    Row(
        modifier = Modifier
            .padding(16.dp)
            .fillMaxSize(),
        horizontalArrangement = Arrangement.Start,
        verticalAlignment = Alignment.Top
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Top
        ) {
            NotYetSubscribedText()

            Spacer(Modifier.height(16.dp))
            SubscriptionBenefitsText()

            Spacer(Modifier.height(8.dp))
            BenefitsColumn()
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Top
        ) {
            SubscriptionProducts(
                products = products,
                onAction = onAction
            )
        }
    }
}

@Composable
private fun SubscribeContentPortrait(
    products: List<ProductInfo>,
    onAction: (SubscribeScreenAction) -> Unit
) {
    NotYetSubscribedText()

    Spacer(Modifier.height(16.dp))
    SubscriptionBenefitsText()

    Spacer(Modifier.height(8.dp))
    BenefitsColumn()

    Spacer(Modifier.height(16.dp))
    SubscriptionProducts(
        products = products,
        onAction = onAction
    )
}

@Composable
private fun SubscriptionProducts(
    products: List<ProductInfo>,
    onAction: (SubscribeScreenAction) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxWidth(),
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

@Composable
private fun BenefitsColumn() {
    LazyColumn(
        modifier = Modifier
            .padding(horizontal = 16.dp)
            .fillMaxWidth()
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        NauticalExamsGoldDark,
                        NauticalExamsGoldLight,
                        NauticalExamsGoldMid
                    )
                ),
                shape = RoundedCornerShape(16.dp)
            ),
        verticalArrangement = Arrangement.Top,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        val benefits = SubscriptionBenefit.benefits()
        items(benefits) { benefit ->
            SubscriptionBenefit(benefit)
            if (benefit != benefits.last()) {
                SubscriptionDetailsHorizontalDivider()
            }
        }
    }
}

@Composable
private fun SubscriptionBenefitsText() {
    Text(
        text = stringResource(R.string.subscription_benefits),
        style = MaterialTheme.typography.headlineSmall,
        textAlign = TextAlign.Center,
        color = MaterialTheme.colorScheme.secondary,
        modifier = Modifier
            .padding(horizontal = 16.dp)
            .fillMaxWidth(),
    )
}

@Composable
private fun NotYetSubscribedText() {
    Text(
        text = stringResource(R.string.you_are_not_a_premium_user),
        style = MaterialTheme.typography.headlineMedium,
        textAlign = TextAlign.Center,
        color = MaterialTheme.colorScheme.secondary,
        modifier = Modifier
            .padding(
                horizontal = 16.dp,
                vertical = 16.dp
            )
            .fillMaxWidth(),
    )
}

@Composable
private fun SubscriptionDetailsHorizontalDivider() {
    HorizontalDivider(
        modifier = Modifier
            .padding(vertical = 4.dp, horizontal = 8.dp)
            .fillMaxWidth(),
        thickness = 1.dp,
        color = MaterialTheme.colorScheme.secondary
    )
}

@Composable
private fun SubscriptionBenefit(description: String) {
    Row(
        modifier = Modifier
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .height(IntrinsicSize.Min),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = description,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.secondary,
            modifier = Modifier
                .padding(horizontal = 8.dp, vertical = 4.dp)
                .weight(3f),
            textAlign = TextAlign.Start
        )

        SubscriptionDetailVerticalDivider()

        Icon(
            TickIcon,
            contentDescription = "Premium",
            modifier = Modifier
                .weight(1f),
            tint = MaterialTheme.colorScheme.secondary
        )
    }
}

@Composable
private fun SubscriptionDetailVerticalDivider(
    color: Color = MaterialTheme.colorScheme.secondary
) {
    VerticalDivider(
        modifier = Modifier
            .fillMaxHeight(),
        thickness = 1.dp,
        color = color
    )
}

@Composable
private fun SubscriptionCard(
    productInfo: ProductInfo,
    modifier: Modifier = Modifier,
    onAction: () -> Unit,
) {
    val roundCornerSize = 16.dp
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
                            NauticalExamsGoldDark.copy(alpha = 0.8f),
                            NauticalExamsGoldMid.copy(alpha = 0.7f),
                            NauticalExamsGoldLight.copy(alpha = 0.7f),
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

        SubscriptionDetailVerticalDivider(color = MaterialTheme.colorScheme.onPrimary)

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
    isLandscape: Boolean,
    onAction: (SubscribeScreenAction) -> Unit,
    navigationBar: @Composable () -> Unit,
) {
    NauticalExamsLayout(
        modifier = Modifier,
        isLandscape = isLandscape,
        navigationBar = navigationBar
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

@Preview(
    showBackground = true,
    name = "Tablet Landscape",
    device = Devices.PIXEL_TABLET
)
@Composable
fun SubscribeScreenLandscapePreview() {
    val selectedItemIndex = remember { mutableIntStateOf(3) }
    val navigationBar: @Composable () -> Unit = {
        ExamsRailNavigationBar(
            selectedItemIndex = selectedItemIndex,
            onAction = { }
        )
    }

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
            products = products,
            onAction = { },
            isLandscape = true,
            bottomBar = navigationBar,
        )
    }
}

@Preview
@Composable
fun SubscribeScreenPreview() {
    val selectedItemIndex = remember { mutableIntStateOf(3) }
    val bottomBar: @Composable () -> Unit = {
        ExamsScaffoldNavigationBar(
            selectedItemIndex = selectedItemIndex, onAction = { })
    }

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
            products = products,
            onAction = { },
            isLandscape = false,
            bottomBar = bottomBar,
        )
    }
}

@Preview(
    showBackground = true,
    name = "Tablet Landscape",
    device = Devices.PIXEL_TABLET
)
@Composable
fun SubscribedScreenLandscapePreview() {
    val selectedItemIndex = remember { mutableIntStateOf(3) }
    val navigationBar: @Composable () -> Unit = {
        ExamsRailNavigationBar(
            selectedItemIndex = selectedItemIndex,
            onAction = { }
        )
    }

    NauticalExamsTheme {
        SubscribedScreen(
            purchaseStartTime = "01.01.2026",
            purchaseEndTime = "31.03.2026",
            isLandscape = true,
            navigationBar = navigationBar,
        )
    }
}

@Preview
@Composable
fun SubscribedScreenPreview() {
    val selectedItemIndex = remember { mutableIntStateOf(3) }
    val navigationBar: @Composable () -> Unit = {
        ExamsScaffoldNavigationBar(
            selectedItemIndex = selectedItemIndex, onAction = { })
    }

    NauticalExamsTheme {
        SubscribedScreen(
            purchaseStartTime = "01.01.2026",
            purchaseEndTime = "31.03.2026",
            isLandscape = false,
            navigationBar = navigationBar,
        )
    }
}

@Preview(
    showBackground = true,
    name = "Tablet Landscape",
    device = Devices.PIXEL_TABLET
)
@Composable
fun SubscribeScreenErrorLandscapePreview() {
    val selectedItemIndex = remember { mutableIntStateOf(3) }
    val navigationBar: @Composable () -> Unit = {
        ExamsRailNavigationBar(
            selectedItemIndex = selectedItemIndex,
            onAction = { }
        )
    }

    NauticalExamsTheme {
        SubscribeScreenError(
            message = "Failed to load subscriptions.",
            onAction = { },
            isLandscape = true,
            navigationBar = navigationBar,
        )
    }
}

@Preview
@Composable
fun SubscribeScreenErrorPreview() {
    val selectedItemIndex = remember { mutableIntStateOf(3) }
    val bottomBar: @Composable () -> Unit = {
        ExamsScaffoldNavigationBar(
            selectedItemIndex = selectedItemIndex, onAction = { })
    }

    NauticalExamsTheme {
        SubscribeScreenError(
            message = "Failed to load subscriptions.",
            onAction = { },
            isLandscape = false,
            navigationBar = bottomBar,
        )
    }
}

@Preview(
    showBackground = true,
    name = "Tablet Landscape",
    device = Devices.PIXEL_TABLET
)
@Composable
fun LoadingScreenLandscapePreview() {
    val selectedItemIndex = remember { mutableIntStateOf(3) }
    val navigationBar: @Composable () -> Unit = {
        ExamsRailNavigationBar(
            selectedItemIndex = selectedItemIndex,
            onAction = { }
        )
    }

    NauticalExamsTheme {
        LoadingScreen(
            navigationBar = navigationBar,
            isLandscape = true
        )
    }
}

@Preview(
    showBackground = true,
    name = "Phone Portrait",
    device = Devices.PIXEL_9_PRO
)
@Composable
fun LoadingScreenPreview() {
    val selectedItemIndex = remember { mutableIntStateOf(3) }
    val bottomBar: @Composable () -> Unit = {
        ExamsScaffoldNavigationBar(
            selectedItemIndex = selectedItemIndex, onAction = { })
    }

    NauticalExamsTheme {
        LoadingScreen(
            navigationBar = bottomBar,
            isLandscape = false
        )
    }
}
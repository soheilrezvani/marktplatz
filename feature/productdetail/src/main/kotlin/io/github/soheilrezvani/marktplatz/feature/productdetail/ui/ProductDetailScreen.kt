package io.github.soheilrezvani.marktplatz.feature.productdetail.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.core.app.NotificationCompat
import io.github.soheilrezvani.marktplatz.core.designsystem.R as DsR
import io.github.soheilrezvani.marktplatz.core.domain.error.AppError
import io.github.soheilrezvani.marktplatz.core.model.Availability
import io.github.soheilrezvani.marktplatz.core.ui.component.ErrorView
import io.github.soheilrezvani.marktplatz.core.ui.component.LoadingView
import io.github.soheilrezvani.marktplatz.core.ui.component.UserMessageEffect
import io.github.soheilrezvani.marktplatz.core.ui.error.toUiText
import io.github.soheilrezvani.marktplatz.core.ui.text.UiText
import io.github.soheilrezvani.marktplatz.designsystem.core.component.FavoriteButton
import io.github.soheilrezvani.marktplatz.designsystem.core.component.PriceText
import io.github.soheilrezvani.marktplatz.designsystem.core.component.ProductImage
import io.github.soheilrezvani.marktplatz.designsystem.core.component.RatingLabel
import io.github.soheilrezvani.marktplatz.designsystem.core.theme.MarktplatzTheme
import io.github.soheilrezvani.marktplatz.designsystem.core.theme.spacing
import io.github.soheilrezvani.marktplatz.feature.productdetail.R
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductDetailScreen(
    state: ProductDetailUiState,
    userMessage: UiText?,
    onAction: (ProductDetailAction) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val snackbarHostState = remember { SnackbarHostState() }
    UserMessageEffect(
        message = userMessage,
        snackbarHostState = snackbarHostState,
        onMessageShown = { onAction(ProductDetailAction.UserMessageShown) }
    )
    Scaffold(
        modifier = modifier,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {},
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            painter = painterResource(DsR.drawable.ic_arrow_back),
                            contentDescription = stringResource(R.string.navigate_back)
                        )
                    }
                },
                actions = {
                    if (state is ProductDetailUiState.Success) {
                        FavoriteButton(
                            isFavorite = state.product.isFavorite,
                            onToggle = { onAction(ProductDetailAction.ToggleFavorite) }
                        )
                    }
                }
            )
        }
    ) { padding ->
        val contentModifier = Modifier
            .fillMaxSize()
            .padding(padding)
        when (state) {
            ProductDetailUiState.Loading -> LoadingView(contentModifier)

            is ProductDetailUiState.Error -> ErrorView(
                message = state.message,
                onRetry = { onAction(ProductDetailAction.Retry) },
                modifier = contentModifier
            )

            is ProductDetailUiState.Success -> ProductDetailContent(product = state.product)
        }
    }
}

@Composable
private fun ProductDetailContent(product: ProductDetailUi, modifier: Modifier = Modifier) {
    Column(modifier = modifier.verticalScroll(rememberScrollState())) {
        ImageGallery(imageUrls = product.imageUrls)

        Column(
            modifier = Modifier.padding(MaterialTheme.spacing.lg),
            verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.sm)
        ) {
            product.brand?.let { brand ->
                Text(
                    text = brand.uppercase(),
                    style = MaterialTheme.typography.labelMedium
                )
            }
            Text(text = product.title, style = MaterialTheme.typography.headlineSmall)
            RatingLabel(rating = product.rating)
            PriceText(
                price = product.price,
                originalPrice = product.originalPrice,
                style = MaterialTheme.typography.headlineSmall
            )
            AvailabilityLabel(availability = product.availability)
            Spacer(Modifier.height(MaterialTheme.spacing.sm))
            Text(text = product.description, style = MaterialTheme.typography.bodyLarge)
        }
    }
}

@Composable
private fun AvailabilityLabel(availability: Availability) {
    val (textRes, color) = when (availability) {
        Availability.IN_STOCK -> R.string.availability_in_stock to MaterialTheme.colorScheme.primary
        Availability.LOW_STOCK -> R.string.availability_low_stock to MaterialTheme.colorScheme.tertiary
        Availability.OUT_OF_STOCK -> R.string.availability_out_of_stock to MaterialTheme.colorScheme.error
    }
    Text(text = stringResource(textRes), style = MaterialTheme.typography.labelLarge, color = color)
}

@Composable
fun ImageGallery(imageUrls: ImmutableList<String>, modifier: Modifier = Modifier) {
    val pagerState = rememberPagerState(pageCount = { imageUrls.size })

    Box(modifier = modifier) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .fillMaxSize()
                .aspectRatio(1f)
        ) { page ->
            ProductImage(
                url = imageUrls[page],
                contentDescription = null,
                modifier = Modifier.fillMaxSize()
            )
        }
        if (imageUrls.size > 1) {
            PagingIndicator(
                pageCount = imageUrls.size,
                currentPage = pagerState.currentPage,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(MaterialTheme.spacing.md)
            )
        }
    }
}

@Composable
fun PagingIndicator(pageCount: Int, currentPage: Int, modifier: Modifier = Modifier) {
    val description = stringResource(R.string.image_position, currentPage + 1, pageCount)
    Row(
        modifier = modifier.clearAndSetSemantics { contentDescription = description },
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        repeat(pageCount) { index ->
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(
                        if (index == currentPage) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
                        }
                    )
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun ProductDetailSuccessPreview() {
    MarktplatzTheme {
        ProductDetailScreen(
            state = ProductDetailUiState.Success(
                ProductDetailUi(
                    title = "Wireless Headphones",
                    brand = "Soundly",
                    description = "Noise-cancelling headphones with 30 hours of battery life.",
                    price = "$89.99",
                    originalPrice = "$119.99",
                    rating = 4.6f,
                    availability = Availability.LOW_STOCK,
                    imageUrls = persistentListOf("", ""),
                    isFavorite = true
                )
            ),
            userMessage = null,
            onAction = {},
            onBack = {}
        )
    }
}

@PreviewLightDark
@Composable
private fun ProductDetailErrorPreview() {
    MarktplatzTheme {
        ProductDetailScreen(
            state = ProductDetailUiState.Error(AppError.Network.toUiText()),
            userMessage = null,
            onAction = {},
            onBack = {}
        )
    }
}

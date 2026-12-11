package io.github.soheilrezvani.marktplatz.designsystem.core.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.absolutePadding
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import io.github.soheilrezvani.marktplatz.designsystem.core.theme.MarktplatzTheme
import io.github.soheilrezvani.marktplatz.designsystem.core.theme.spacing

@Composable
fun ProductCard(
    model: ProductCardModel,
    onClick: () -> Unit,
    onFavoriteClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        modifier = modifier.absolutePadding(
            0.dp,
            MaterialTheme.spacing.xs,
            0.dp,
            MaterialTheme.spacing.sm
        )
    ) {
        Box {
            ProductImage(
                url = model.imageUrl,
                contentDescription = null,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
            )
            FavoriteButton(
                isFavorite = model.isFavorite,
                onToggle = onFavoriteClick,
                modifier = Modifier.align(Alignment.TopEnd)
            )
        }
        Column(
            modifier = Modifier.padding(MaterialTheme.spacing.md),
            verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.xs)
        ) {
            Text(
                text = model.title,
                style = MaterialTheme.typography.titleSmall,
                minLines = 2,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            RatingLabel(rating = model.rating)
            PriceText(price = model.price, originalPrice = model.originalPrice)
        }
    }
}

@PreviewLightDark
@Composable
private fun ProductCardPreview() {
    MarktplatzTheme {
        ProductCard(
            model = ProductCardModel(
                title = "Wireless Headphones with Noise Cancelling",
                imageUrl = "",
                price = "$89.99",
                originalPrice = "$119.99",
                rating = 4.6f,
                isFavorite = true
            ),
            onClick = {},
            onFavoriteClick = {},
            modifier = Modifier.width(180.dp)
        )
    }
}

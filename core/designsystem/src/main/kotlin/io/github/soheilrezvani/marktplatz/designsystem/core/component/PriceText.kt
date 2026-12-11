package io.github.soheilrezvani.marktplatz.designsystem.core.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import io.github.soheilrezvani.marktplatz.core.designsystem.R
import io.github.soheilrezvani.marktplatz.designsystem.core.theme.MarktplatzTheme
import io.github.soheilrezvani.marktplatz.designsystem.core.theme.spacing

@Composable
fun PriceText(
    price: String,
    modifier: Modifier = Modifier,
    originalPrice: String? = null,
    style: TextStyle = MaterialTheme.typography.titleMedium
) {
    val description = if (originalPrice != null) {
        stringResource(R.string.price_discounted_content_description, price, originalPrice)
    } else {
        price
    }
    Row(
        modifier = modifier.clearAndSetSemantics { contentDescription = description },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.xs)
    ) {
        Text(
            text = price,
            style = style,
            fontWeight = FontWeight.Bold,
            color = if (originalPrice !=
                null
            ) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.onSurface
            }
        )
        if (originalPrice != null) {
            Text(
                text = originalPrice,
                style = MaterialTheme.typography.bodySmall,
                textDecoration = TextDecoration.LineThrough,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun PriceTextPreview() {
    MarktplatzTheme {
        Surface {
            Column(Modifier.padding(16.dp)) {
                PriceText(price = "$8.99", originalPrice = "$9.99")
                PriceText(price = "$12.50")
            }
        }
    }
}

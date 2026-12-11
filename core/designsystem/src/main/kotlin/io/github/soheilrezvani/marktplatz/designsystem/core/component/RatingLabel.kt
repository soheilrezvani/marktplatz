package io.github.soheilrezvani.marktplatz.designsystem.core.component

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import io.github.soheilrezvani.marktplatz.core.designsystem.R
import java.nio.file.WatchEvent

@Composable
fun RatingLabel(rating: Float, modifier: Modifier = Modifier) {
    val description = stringResource(R.string.rating_content_description, rating)
    Row(
        modifier = modifier.semantics(mergeDescendants = true) { contentDescription = description }
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_star),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.tertiary,
            modifier = Modifier.size(16.dp)
        )
        Text(
            text = "%.1f".format(rating),
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.clearAndSetSemantics {}

        )
    }
}

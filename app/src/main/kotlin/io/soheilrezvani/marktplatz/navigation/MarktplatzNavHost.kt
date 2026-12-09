package io.soheilrezvani.marktplatz.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import io.github.soheilrezvani.marktplatz.core.feature.navigation.ProductListKey
import io.github.soheilrezvani.marktplatz.core.feature.navigation.productListEntry

@Composable
fun MarktplatzNavHost(modifier: Modifier = Modifier) {
    val backStack = rememberNavBackStack(ProductListKey)

    NavDisplay(
        backStack = backStack,
        onBack = { backStack.removeLastOrNull() },
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator()
        ),
        entryProvider = entryProvider {
            productListEntry(onProductClick = { })
        },
        modifier = modifier
    )
}

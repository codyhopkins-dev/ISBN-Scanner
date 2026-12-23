package com.hopkins.isbnscanner.ui.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview

@Composable
fun BookActionButton(
    isBookOffer: Boolean,
    isInLibrary: Boolean,
    onAddToLibraryClick: () -> Unit,
    onCheckSellPriceClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isAdded = isBookOffer && isInLibrary

    val buttonText = when {
        !isBookOffer -> "Check sell price"
        isAdded -> "Added to Library"
        else -> "Add to Library"
    }

    Button(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.small,
        colors = ButtonDefaults.buttonColors(
            containerColor = if (isAdded) {
                MaterialTheme.colorScheme.secondaryContainer
            } else {
                MaterialTheme.colorScheme.primaryContainer
            },
            contentColor = if (isAdded) {
                MaterialTheme.colorScheme.onSecondaryContainer
            } else {
                MaterialTheme.colorScheme.onPrimaryContainer
            },
        ),
        onClick = if (isBookOffer) {
            onAddToLibraryClick
        } else {
            onCheckSellPriceClick
        },
    ) {
        Text(buttonText)
    }
}

@Preview
@Composable
fun ButtonOfferPreview() {
    BookActionButton(
        isBookOffer = true,
        isInLibrary = false,
        onAddToLibraryClick = {},
        onCheckSellPriceClick = {},
        modifier = Modifier.fillMaxWidth(),
    )
}

@Preview(showBackground = true)
@Composable
fun ButtonOfferAddedPreview() {
    BookActionButton(
        isBookOffer = true,
        isInLibrary = true,
        onAddToLibraryClick = {},
        onCheckSellPriceClick = {},
        modifier = Modifier.fillMaxWidth(),
    )
}

@Preview(showBackground = true)
@Composable
fun ButtonOfferInLibraryPreview() {
    BookActionButton(
        isBookOffer = false,
        isInLibrary = true,
        onAddToLibraryClick = {},
        onCheckSellPriceClick = {},
        modifier = Modifier.fillMaxWidth(),
    )
}
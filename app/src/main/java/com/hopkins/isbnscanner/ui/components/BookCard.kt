package com.hopkins.isbnscanner.ui.components

import android.content.res.Configuration
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import coil3.compose.AsyncImage
import com.hopkins.isbnscanner.R
import com.hopkins.isbnscanner.ui.theme.ISBNScannerTheme
import timber.log.Timber

@Composable
fun BookCard(
    modifier: Modifier = Modifier,
    isbn13: String,
    isbn10: String,
    bookImageUrl: String,
    bookTitle: String,
    isBookOffer: Boolean = false,
    isInLibrary: Boolean = false,
    price: String? = null,
    authors: List<String> = emptyList(),
    onCheckSellPriceClick: () -> Unit,
    onDeleteClick: () -> Unit,
    onAddToLibraryClick: () -> Unit = {},
) {
    Card(
        modifier = modifier,
        border = BorderStroke(
            2.dp,
            color = MaterialTheme.colorScheme.outlineVariant
        )
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            AsyncImage(
                modifier = Modifier
                    .weight(0.25f)
                    .aspectRatio(2f / 3f)
                    .clip(RoundedCornerShape(8.dp)),
                model = bookImageUrl,
                contentDescription = "Book cover",
                placeholder = painterResource(R.drawable.book_ribbon),
                fallback = painterResource(R.drawable.book_ribbon),
                error = painterResource(R.drawable.book_ribbon),
                contentScale = ContentScale.Crop,
                onError = {
                    Timber.i("Error loading image: ${it.result.throwable}")
                }
            )

            Column(
                modifier = Modifier.weight(0.75f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = bookTitle,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                BookRow(
                    modifier = Modifier.fillMaxWidth(),
                    textType = "Author(s):",
                    textValue = authors.joinToString()
                )
                BookRow(
                    modifier = Modifier.fillMaxWidth(),
                    textType = "ISBN 13:",
                    textValue = isbn13,
                )
                BookRow(
                    modifier = Modifier.fillMaxWidth(),
                    textType = "ISBN 10:",
                    textValue = isbn10,
                )
                price?.isBlank()?.let {
                    if (!it) {
                        BookRow(
                            modifier = Modifier.fillMaxWidth(),
                            textType = "Ebay price:",
                            textValue = price,
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    BookActionButton(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        isBookOffer = isBookOffer,
                        isInLibrary = isInLibrary,
                        onAddToLibraryClick = onAddToLibraryClick,
                        onCheckSellPriceClick = onCheckSellPriceClick,
                    )
                    if (!isBookOffer) {
                        Spacer(modifier = Modifier.size(16.dp))
                        IconButton(
                            onClick = onDeleteClick,
                            colors = IconButtonDefaults.iconButtonColors(
                                contentColor = MaterialTheme.colorScheme.error
                            )
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.trash),
                                contentDescription = "Delete book"
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun BookRow(
    modifier: Modifier = Modifier,
    textType: String,
    textValue: String,
) {
    Row(modifier = modifier) {
        Text(
            text = textType,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.weight(1f))
        Text(
            text = textValue,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
@Preview(showBackground = true)
@Composable
fun BookCardPreview() {
    ISBNScannerTheme {
        BookCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            isbn13 = "9780590353403",
            bookImageUrl = "bookUrl.com",
            bookTitle = "Harry Potter",
            onDeleteClick = {},
            onCheckSellPriceClick = {},
            isbn10 = "1234567891"
        )
    }
}

@Preview(
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
fun BookCardDarkPreview() {
    ISBNScannerTheme {
        BookCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            isbn13 = "9780590353403",
            bookImageUrl = "bookUrl.com",
            bookTitle = "Harry Potterdwadk damkwd adaw",
            authors = listOf("me", "you"),
            onDeleteClick = {},
            onCheckSellPriceClick = {},
            isbn10 = "1234567891"
        )
    }
}

@Preview(showBackground = true)
@Composable
fun BookCardOffer() {
    ISBNScannerTheme {
        BookCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            isbn13 = "9780590353403",
            bookImageUrl = "bookUrl.com",
            bookTitle = "Harry Potterdwadk damkwd adaw",
            onDeleteClick = {},
            onCheckSellPriceClick = {},
            isBookOffer = true,
            isbn10 = "1234567891"
        )
    }
}

@Preview(showBackground = true)
@Composable
fun BookCardOfferAddedToLibraryPreview() {
    ISBNScannerTheme {
        BookCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            isbn13 = "9780590353403",
            bookImageUrl = "bookUrl.com",
            bookTitle = "Harry Potterdwadk damkwd adaw",
            onDeleteClick = {},
            onCheckSellPriceClick = {},
            isBookOffer = true,
            isInLibrary = true,
            isbn10 = "1234567891"
        )
    }
}
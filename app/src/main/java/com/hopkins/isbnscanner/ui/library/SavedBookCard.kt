package com.hopkins.isbnscanner.ui.library

import android.content.res.Configuration
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
fun SavedBookCard(
    modifier: Modifier = Modifier,
    isbn: String,
    bookImageUrl: String,
    bookTitle: String,
    onCheckSellPriceClick: () -> Unit,
    onDeleteClick: () -> Unit,
) {
    Card(
        modifier = modifier,
        border = BorderStroke(
            2.dp,
            color = MaterialTheme.colorScheme.outlineVariant
        )
    ) {
        Row(
            modifier = modifier
                .fillMaxSize()
                .padding(8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            AsyncImage(
                modifier = Modifier
                    .width(80.dp)
                    .fillMaxHeight()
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
                modifier = Modifier
                    .fillMaxSize()
            ) {
                Text(
                    text = bookTitle,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "ISBN $isbn",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.weight(1f))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Button(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        shape = MaterialTheme.shapes.small,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        ),
                        onClick = {},
                    ) {
                        Text("Check sell price")
                    }
                    Spacer(modifier = Modifier.size(16.dp))
                    IconButton(
                        onClick = {},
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

@Preview(showBackground = true)
@Composable
fun BookCardPreview() {
    ISBNScannerTheme {
        SavedBookCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .height(150.dp),
            isbn = "9780590353403",
            bookImageUrl = "bookUrl.com",
            bookTitle = "Harry Potter",
            onDeleteClick = {},
            onCheckSellPriceClick = {}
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
        SavedBookCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .height(170.dp),
            isbn = "9780590353403",
            bookImageUrl = "bookUrl.com",
            bookTitle = "Harry Potterdwadk damkwd adaw",
            onDeleteClick = {},
            onCheckSellPriceClick = {}
        )
    }
}
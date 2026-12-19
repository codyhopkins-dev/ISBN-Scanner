package com.hopkins.isbnscanner.ui.scan

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.hopkins.isbnscanner.ui.theme.ISBNScannerTheme

@Composable
fun IsbnTextField(
    modifier: Modifier = Modifier,
    isbn: String,
    hasErrors: Boolean,
    onChange: (String) -> Unit,
    onDone: () -> Unit,
) {
    OutlinedTextField(
        modifier = modifier,
        value = isbn,
        onValueChange = onChange,
        singleLine = true,
        isError = hasErrors,
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Number,
            imeAction = ImeAction.Done
        ),
        keyboardActions = KeyboardActions(
            onDone = { onDone() }
        ),
        placeholder = { Text("Enter ISBN...") },
    )
}

@Preview(showBackground = true)
@Composable
fun IsbnTextFieldPreview() {
    ISBNScannerTheme {
        IsbnTextField(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            isbn = "989",
            hasErrors = false,
            onChange = {},
            onDone = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
fun IsbnTextFieldErrorPreview() {
    ISBNScannerTheme {
        IsbnTextField(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            isbn = "989",
            hasErrors = true,
            onChange = {},
            onDone = {},
        )
    }
}
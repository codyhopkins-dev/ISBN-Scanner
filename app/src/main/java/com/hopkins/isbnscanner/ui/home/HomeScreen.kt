package com.hopkins.isbnscanner.ui.home

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.drawable.shapes.Shape
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.hopkins.isbnscanner.ui.components.ScannerOutline
import com.hopkins.isbnscanner.ui.theme.ISBNScannerTheme
import com.hopkins.scanner.CameraPreview

@Composable
fun HomeScreen(
    onIsbnScanned: (String) -> Unit,
    scannerEnabled: Boolean,
    viewModel: HomeScreenViewModel = hiltViewModel(),
) {
    val context = LocalContext.current
    val localFocusManager = LocalFocusManager.current
    val isbn by viewModel.isbn.collectAsStateWithLifecycle()
    val isError by viewModel.isError.collectAsStateWithLifecycle()

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA)
                    == PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCameraPermission = granted
    }

    LaunchedEffect(Unit) {
        if (!hasCameraPermission) {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Scanner(
            modifier = Modifier.fillMaxSize(),
            scannerEnabled = scannerEnabled,
            hasCameraPermission = hasCameraPermission,
            onValueScanned = onIsbnScanned
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .clip(shape = RoundedCornerShape(16.dp))
                .background(MaterialTheme.colorScheme.surfaceContainer),
            contentAlignment = Alignment.Center
        ) {
            OutlinedTextField(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                value = isbn,
                onValueChange = viewModel::onIsbnChange,
                singleLine = true,
                isError = isError,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Done
                ),
                keyboardActions = KeyboardActions(
                    onDone = {
                        if (viewModel.validateIsbn()) onIsbnScanned(isbn)
                        localFocusManager.clearFocus()
                    }
                ),
                placeholder = { Text("Enter ISBN...") }
            )
        }
    }
}

@Composable
private fun Scanner(
    modifier: Modifier = Modifier,
    scannerEnabled: Boolean,
    hasCameraPermission: Boolean,
    onValueScanned: (String) -> Unit,
) {
    if (hasCameraPermission) {
        // When the user is navigated to the Book Info screen,
        // the scanner may still be active so immediately dispose scanner
        // by recomposition if scannerEnabled is false
        if (scannerEnabled) {
            Box(modifier = modifier) {
                CameraPreview(
                    modifier = Modifier.fillMaxSize(),
                    onValueScanned = onValueScanned,
                )
                ScannerOutline(
                    modifier = Modifier.fillMaxSize()
                )
            }
        } else {
            Box(modifier = modifier, contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        }
    } else {
        Box(modifier = modifier, contentAlignment = Alignment.Center) {
            Text("Camera permission is required to scan barcodes.")
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ScannerPreview() {
    ISBNScannerTheme {
        Scanner(
            modifier = Modifier.fillMaxSize(),
            scannerEnabled = false,
            hasCameraPermission = false,
            onValueScanned = {}
        )
    }
}
package com.hopkins.isbnscanner.ui.home

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.hopkins.scanner.CameraPreview

@Composable
fun HomeScreen(
    onIsbnScanned: (String) -> Unit,
    scannerEnabled: Boolean,
    viewModel: HomeScreenViewModel = hiltViewModel(),
) {
    val context = LocalContext.current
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
        modifier = Modifier.fillMaxSize()
            .background(
                color = Color.Blue,
                shape = RectangleShape
            )
    ) {
        Scanner(
            modifier = Modifier.fillMaxWidth()
                .height(200.dp),
            scannerEnabled = scannerEnabled,
            hasCameraPermission = hasCameraPermission,
            onValueScanned = onIsbnScanned
        )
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
            CameraPreview(
                modifier = modifier,
                onValueScanned = { onValueScanned(it.toString()) },
            )
        } else {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        }
    } else {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Camera permission is required to scan barcodes.")
        }
    }
}
package com.hopkins.scanner

import androidx.camera.view.PreviewView
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.viewinterop.AndroidView

@Composable
fun CameraPreview(
    modifier: Modifier = Modifier,
    onValueScanned: (String) -> Unit,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val barcodeController = rememberBarcodeController(
        context = context,
        onBarcodeScanned = onValueScanned
    )

    DisposableEffect(barcodeController) {
        onDispose {
            barcodeController.close()
        }
    }
    // TODO: use Google's recommended approach to display camerax preview https://developer.android.com/media/camera/camerax/compose
    AndroidView(
        modifier = modifier,
        factory = { ctx ->
            PreviewView(ctx).also { previewView ->
                barcodeController.cameraController.bindToLifecycle(lifecycleOwner)
                previewView.controller = barcodeController.cameraController
            }
        }
    )
}
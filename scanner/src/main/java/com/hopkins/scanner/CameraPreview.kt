package com.hopkins.scanner

import androidx.camera.core.ImageAnalysis
import androidx.camera.mlkit.vision.MlKitAnalyzer
import androidx.camera.view.LifecycleCameraController
import androidx.camera.view.PreviewView
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.google.mlkit.vision.barcode.BarcodeScanning

@Composable
fun CameraPreview(
    modifier: Modifier = Modifier,
    onValueScanned: (String?) -> Unit,
) {
    val context = LocalContext.current
    var lastScannedValue by remember { mutableStateOf<String?>(null) }

    val cameraController = remember {
        val barcodeScanner = BarcodeScanning.getClient()

        LifecycleCameraController(context).also { controller ->
            controller.setImageAnalysisAnalyzer(
                ContextCompat.getMainExecutor(context),
                MlKitAnalyzer(
                    listOf(barcodeScanner),
                    ImageAnalysis.COORDINATE_SYSTEM_VIEW_REFERENCED,
                    ContextCompat.getMainExecutor(context)
                ) { result ->
                    val barcodes = result?.getValue(barcodeScanner)
                    val firstBarcode = barcodes?.firstOrNull()?.rawValue

                    if (firstBarcode != null && firstBarcode != lastScannedValue) {
                        lastScannedValue = firstBarcode
                        onValueScanned(firstBarcode)
                    }
                }
            )
        }
    }

    val lifecycleOwner = LocalLifecycleOwner.current

    AndroidView(
        modifier = modifier,
        factory = { ctx ->
            PreviewView(ctx).also { previewView ->
                previewView.controller = cameraController
                cameraController.bindToLifecycle(lifecycleOwner)
            }
        }
    )
}
package com.hopkins.scanner

import android.content.Context
import androidx.camera.core.ImageAnalysis
import androidx.camera.mlkit.vision.MlKitAnalyzer
import androidx.camera.view.LifecycleCameraController
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.core.content.ContextCompat
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import timber.log.Timber

@Composable
fun rememberBarcodeController(
    context: Context,
    onBarcodeScanned: (String) -> Unit,
): BarcodeController {
    val latestOnBarcode by rememberUpdatedState(onBarcodeScanned)
    return remember(context) {
        BarcodeController(
            context,
            onBarcodeScanned = { barcode ->
                latestOnBarcode(barcode)
            }
        )
    }
}

class BarcodeController(
    context: Context,
    onBarcodeScanned: (String) -> Unit,
) {
    private val appContext = context.applicationContext
    val cameraController = LifecycleCameraController(appContext)
    private val options = BarcodeScannerOptions.Builder()
        .setBarcodeFormats(Barcode.FORMAT_EAN_13)
        .build()
    private val barcodeScanner = BarcodeScanning.getClient(options)

    private var lastScannedValue: String? = null

    init {
        Timber.i("Initializing Barcode controller")
        cameraController.setImageAnalysisAnalyzer(
            ContextCompat.getMainExecutor(appContext),
            MlKitAnalyzer(
                listOf(barcodeScanner),
                ImageAnalysis.COORDINATE_SYSTEM_VIEW_REFERENCED,
                ContextCompat.getMainExecutor(appContext)
            ) { result ->
                val barcodes = result?.getValue(barcodeScanner)
                val firstBarcode = barcodes?.firstOrNull()?.rawValue
                if (firstBarcode != null && firstBarcode != lastScannedValue) {
                    Timber.d("Received new barcode value: ${firstBarcode}")
                    lastScannedValue = firstBarcode
                    onBarcodeScanned(firstBarcode)
                }
            }
        )
    }

    fun close() {
        Timber.i("Unbinding and closing barcode scanner")
        cameraController.clearImageAnalysisAnalyzer()
        cameraController.unbind()
        barcodeScanner.close()
        lastScannedValue = null
    }
}
package com.hopkins.scanner

import android.content.Context
import androidx.camera.core.ImageAnalysis
import androidx.camera.mlkit.vision.MlKitAnalyzer
import androidx.camera.view.LifecycleCameraController
import androidx.core.content.ContextCompat
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode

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
                    lastScannedValue = firstBarcode
                    onBarcodeScanned(firstBarcode)
                }
            }
        )
    }

    fun close() {
        cameraController.clearImageAnalysisAnalyzer()
        cameraController.unbind()
        barcodeScanner.close()
        lastScannedValue = null
    }
}
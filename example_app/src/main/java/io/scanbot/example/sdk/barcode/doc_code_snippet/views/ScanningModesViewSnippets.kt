package io.scanbot.example.sdk.barcode.doc_code_snippet.views

import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import io.scanbot.common.onSuccess
import io.scanbot.sdk.barcode.BarcodeItem
import io.scanbot.sdk.barcode.BarcodeScanner
import io.scanbot.sdk.barcode.ui.BarcodeScannerView
import io.scanbot.sdk.barcode.ui.IBarcodeScannerViewCallback
import io.scanbot.sdk.camera.CaptureInfo
import io.scanbot.sdk.geometry.AspectRatio
import io.scanbot.sdk.image.ImageRef

fun AppCompatActivity.singleBarcodeViewSnippet(
    barcodeScannerView: BarcodeScannerView,
    barcodeScanner: BarcodeScanner,
) {
    // @Tag("Scanning a single barcode in views")
    barcodeScannerView.initCamera()
    barcodeScannerView.initScanningBehavior(
        barcodeScanner,
        resultHandler = { result, _ ->
            result.onSuccess { data ->
                data.barcodes.firstOrNull()?.let { barcode ->
                    // Stop scanning after the first barcode. It turns on again when the camera reopens:
                    barcodeScannerView.viewController.isFrameProcessingEnabled = false
                    runOnUiThread {
                        // Handle the barcode on the main thread here, for example open a result screen:
                        Log.d("BarcodeScanner", "Scanned: ${barcode.text}")
                    }
                }
            }
            false
        },
        callback = null,
    )
    // @EndTag("Scanning a single barcode in views")
}

fun AppCompatActivity.multipleBarcodesViewSnippet(
    barcodeScannerView: BarcodeScannerView,
    barcodeScanner: BarcodeScanner,
) {
    // @Tag("Scanning multiple barcodes in views")
    val scannedBarcodes = mutableListOf<BarcodeItem>()

    barcodeScannerView.initCamera()
    // Remove the viewfinder, so that every barcode in the camera image is read:
    barcodeScannerView.finderViewController.setFinderEnabled(false)
    // Pass on the barcodes of every camera image, not only one result per second:
    barcodeScannerView.viewController.barcodeScanningInterval = 0
    barcodeScannerView.initScanningBehavior(
        barcodeScanner,
        resultHandler = { result, _ ->
            result.onSuccess { data ->
                runOnUiThread {
                    data.barcodes.forEach { barcode ->
                        // A barcode in view arrives again and again, so add only the new ones:
                        if (scannedBarcodes.none { it.text == barcode.text && it.format == barcode.format }) {
                            scannedBarcodes.add(barcode)
                        }
                    }
                }
            }
            false
        },
        callback = null,
    )
    // @EndTag("Scanning multiple barcodes in views")
}

fun batchScanningViewSnippet(barcodeScannerView: BarcodeScannerView) {
    // @Tag("Batch scanning in views")
    barcodeScannerView.initCamera()
    // Read only the barcodes inside a wide viewfinder:
    barcodeScannerView.finderViewController.setRequiredAspectRatios(listOf(AspectRatio(2.0, 1.0)))
    // Pass on the barcodes of every camera image, not only one result per second:
    barcodeScannerView.viewController.barcodeScanningInterval = 0
    // Then call initScanningBehavior() with the result handler from the example for multiple barcodes
    // @EndTag("Batch scanning in views")
}

fun tinyBarcodesViewSnippet(barcodeScannerView: BarcodeScannerView) {
    // @Tag("Scanning tiny barcodes in views")
    barcodeScannerView.initCamera()
    // Lock the focus at the shortest distance that the camera supports, before the camera opens:
    barcodeScannerView.cameraConfiguration.lockMinFocusDistance(true)
    // @EndTag("Scanning tiny barcodes in views")
}

fun distantBarcodesViewSnippet(barcodeScannerView: BarcodeScannerView, barcodeScanner: BarcodeScanner) {
    // @Tag("Scanning distant barcodes in views")
    barcodeScannerView.initCamera()
    barcodeScannerView.initScanningBehavior(
        barcodeScanner,
        resultHandler = null,
        callback = object : IBarcodeScannerViewCallback {
            override fun onCameraOpen() {
                // Zoom in. A value above the maximum zoom of the camera results in the maximum:
                barcodeScannerView.cameraConfiguration.setPhysicalZoomRatio(20.0f)
            }

            // Not needed in this example:
            override fun onPictureTaken(image: ImageRef, captureInfo: CaptureInfo) {}
            override fun onSelectionOverlayBarcodeClicked(barcodeItem: BarcodeItem) {}
        },
    )
    // @EndTag("Scanning distant barcodes in views")
}

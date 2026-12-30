package io.scanbot.example.sdk.barcode.doc_code_snippet.views

import android.graphics.Color
import android.util.Log
import io.scanbot.sdk.barcode.BarcodeFormat
import io.scanbot.sdk.barcode.BarcodeItem
import io.scanbot.sdk.barcode.BarcodeScanner
import io.scanbot.sdk.barcode.textWithExtension
import io.scanbot.sdk.barcode.ui.BarcodeScannerView
import io.scanbot.sdk.barcode.ui.IBarcodeScannerViewCallback
import io.scanbot.sdk.camera.CaptureInfo
import io.scanbot.sdk.image.ImageRef

fun arOverlayTapsViewSnippet(barcodeScannerView: BarcodeScannerView, barcodeScanner: BarcodeScanner) {
    // @Tag("AR Overlay taps in views")
    barcodeScannerView.initCamera()
    // Turn on the AR Overlay after initCamera(), because it turns the overlay off:
    barcodeScannerView.selectionOverlayController.setEnabled(true)
    // Update the outlines with every camera image, not only once per second:
    barcodeScannerView.viewController.barcodeScanningInterval = 0
    barcodeScannerView.initScanningBehavior(
        barcodeScanner,
        resultHandler = null,
        callback = object : IBarcodeScannerViewCallback {
            override fun onSelectionOverlayBarcodeClicked(barcodeItem: BarcodeItem) {
                // Handle the barcode that the user tapped here:
                Log.d("BarcodeScanner", "Tapped: ${barcodeItem.text}")
            }

            // Not needed in this example:
            override fun onCameraOpen() {}
            override fun onPictureTaken(image: ImageRef, captureInfo: CaptureInfo) {}
        },
    )
    // @EndTag("AR Overlay taps in views")
}

fun arOverlayAppearanceViewSnippet(barcodeScannerView: BarcodeScannerView) {
    // @Tag("AR Overlay appearance in views")
    barcodeScannerView.selectionOverlayController
        .setBarcodeAppearanceDelegate { barcodeItem, proposedAppearance ->
            proposedAppearance.copy(
                // Set the text of the label here, for example a product name:
                textOverride = barcodeItem.textWithExtension,
                // Set to true to highlight a barcode, for example every QR code:
                shouldHighlight = barcodeItem.format == BarcodeFormat.QR_CODE,
                // Modify the style of the outline here:
                polygonStyle = proposedAppearance.polygonStyle.copy(
                    strokeColor = Color.RED,
                    strokeHighlightedColor = Color.GREEN,
                ),
                // Modify the style of the label here:
                textStyle = proposedAppearance.textStyle.copy(
                    textColor = Color.WHITE,
                    textHighlightedColor = Color.BLACK,
                    textContainerColor = Color.RED,
                    textContainerHighlightedColor = Color.GREEN,
                ),
            )
        }
    // @EndTag("AR Overlay appearance in views")
}

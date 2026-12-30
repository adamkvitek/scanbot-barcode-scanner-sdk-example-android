package io.scanbot.example.sdk.barcode.doc_code_snippet.views

import android.graphics.Color
import android.util.Log
import android.view.View
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isInvisible
import androidx.core.view.isVisible
import io.scanbot.example.sdk.barcode.R
import io.scanbot.sdk.barcode.BarcodeFormat
import io.scanbot.sdk.barcode.BarcodeItem
import io.scanbot.sdk.barcode.BarcodeScanner
import io.scanbot.sdk.barcode.setBarcodeFormats
import io.scanbot.sdk.barcode.ui.BarcodePolygonsStaticView
import io.scanbot.sdk.barcode.ui.BarcodeScanAndCountView
import io.scanbot.sdk.barcode.ui.IBarcodeScanCountViewCallback
import io.scanbot.sdk.barcode_scanner.ScanbotBarcodeScannerSDK

fun AppCompatActivity.scanAndCountRoundViewSnippet() {
    // @Tag("Counting a round in views")
    val barcodeScanAndCountView =
        findViewById<BarcodeScanAndCountView>(R.id.barcode_scanner_view)
    val scanAndCountButton = findViewById<Button>(R.id.button_scan_and_count)
    val continueScanningButton = findViewById<Button>(R.id.button_continue_scanning)
    val barcodeScanner = ScanbotBarcodeScannerSDK(this)
        .createBarcodeScanner()
        .getOrThrow()

    barcodeScanAndCountView.initCamera()
    barcodeScanAndCountView.initScanningBehavior(
        barcodeScanner,
        callback = object : IBarcodeScanCountViewCallback {
            override fun onScanAndCountStarted() {
                scanAndCountButton.isVisible = false
            }

            override fun onScanAndCountFinished(barcodes: List<BarcodeItem>) {
                continueScanningButton.isVisible = true
                // The barcodes of this round:
                Log.d("BarcodeScanner", "This round: ${barcodes.size}")
                // The different barcodes of all rounds, with their counts:
                val countedBarcodes = barcodeScanAndCountView.countedBarcodes
                Log.d("BarcodeScanner", "All rounds: ${countedBarcodes.size}")
            }
        },
    )
    scanAndCountButton.setOnClickListener {
        barcodeScanAndCountView.viewController.scanAndCount()
    }
    // @EndTag("Counting a round in views")

    // @Tag("Starting the next round in views")
    continueScanningButton.setOnClickListener {
        // Return to the live camera image. The counts stay:
        barcodeScanAndCountView.viewController.continueScanning()
        continueScanningButton.isVisible = false
        scanAndCountButton.isVisible = true
    }
    // @EndTag("Starting the next round in views")
}

fun scanAndCountBarcodeTypesViewSnippet(barcodeScanner: BarcodeScanner) {
    // @Tag("Barcode types for counting in views")
    // Set the barcode types before you call initScanningBehavior():
    barcodeScanner.setConfiguration(
        barcodeScanner.copyCurrentConfiguration().apply {
            setBarcodeFormats(listOf(BarcodeFormat.EAN_13))
        },
    )
    // @EndTag("Barcode types for counting in views")
}

fun scanAndCountExpectedBarcodesViewSnippet(barcodeScanAndCountView: BarcodeScanAndCountView) {
    // @Tag("Accepting the barcodes on the list")
    // The barcode values that you expect, for example from your stock list:
    val expectedValues = setOf("3611234567893", "3618888888886")

    barcodeScanAndCountView.counterOverlayController
        .setBarcodeAppearanceDelegate { barcodeItem, proposedAppearance ->
            proposedAppearance.copy(
                isAccepted = barcodeItem.text in expectedValues,
                // Outline the barcodes that aren't on the list in red:
                polygonStyle = proposedAppearance.polygonStyle.copy(
                    strokeDeclinedColor = Color.RED,
                ),
            )
        }
    // @EndTag("Accepting the barcodes on the list")

    // @Tag("Checkmark only on the barcodes on the list")
    barcodeScanAndCountView.counterOverlayController.setBarcodeItemViewBinder(
        object : BarcodePolygonsStaticView.BarcodeItemViewBinder {
            override fun bindView(
                view: View,
                barcodeItem: BarcodeItem,
                isBarcodeAccepted: Boolean,
            ) {
                // `view` is the checkmark:
                view.isInvisible = !isBarcodeAccepted
            }
        },
    )
    // @EndTag("Checkmark only on the barcodes on the list")
}

fun scanAndCountOutlineStyleViewSnippet(barcodeScanAndCountView: BarcodeScanAndCountView) {
    // @Tag("Outline style for counting in views")
    barcodeScanAndCountView.counterOverlayController
        .setBarcodeAppearanceDelegate { _, proposedAppearance ->
            proposedAppearance.copy(
                // Magenta outlines with a light magenta fill:
                polygonStyle = proposedAppearance.polygonStyle.copy(
                    strokeColor = Color.MAGENTA,
                    fillColor = Color.argb(80, 255, 0, 255),
                    useFill = true,
                ),
            )
        }
    // @EndTag("Outline style for counting in views")
}

package io.scanbot.example.sdk.barcode.doc_code_snippet.views

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import io.scanbot.common.onSuccess
import io.scanbot.example.sdk.barcode.R
import io.scanbot.sdk.barcode.BarcodeItem
import io.scanbot.sdk.barcode.BarcodeScanner
import io.scanbot.sdk.barcode.ui.BarcodeScannerView
import io.scanbot.sdk.barcode.ui.IBarcodeScannerViewCallback
import io.scanbot.sdk.barcode_scanner.ScanbotBarcodeScannerSDK
import io.scanbot.sdk.camera.CameraModule
import io.scanbot.sdk.camera.CameraPreviewMode
import io.scanbot.sdk.camera.CaptureInfo
import io.scanbot.sdk.image.ImageRef

// @Tag("Minimal barcode scanner in views")
class MinimalBarcodeScannerSnippetActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.doc_snippet_views_barcode_scanner)
        val barcodeScannerView = findViewById<BarcodeScannerView>(R.id.barcode_scanner_view)
        val resultText = findViewById<TextView>(R.id.result_text)
        val barcodeScanner = ScanbotBarcodeScannerSDK(this).createBarcodeScanner().getOrThrow()

        barcodeScannerView.initCamera()
        barcodeScannerView.initScanningBehavior(
            barcodeScanner,
            resultHandler = { result, _ ->
                result.onSuccess { data ->
                    data.barcodes.firstOrNull()?.let { barcode ->
                        // This is a background thread, so change views on the main thread:
                        runOnUiThread { resultText.text = barcode.text }
                    }
                }
                false
            },
            callback = null,
        )
    }
}
// @EndTag("Minimal barcode scanner in views")

// @Tag("Camera permission in views")
class CameraPermissionSnippetActivity : AppCompatActivity() {

    private val cameraPermissionRequest =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            if (granted) {
                showBarcodeScanner()
            } else {
                // Show your own view that explains why the app needs the camera here
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val permission = ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
        if (permission == PackageManager.PERMISSION_GRANTED) {
            showBarcodeScanner()
        } else {
            cameraPermissionRequest.launch(Manifest.permission.CAMERA)
        }
    }

    // The camera doesn't start if the view exists before the user grants the permission
    private fun showBarcodeScanner() {
        setContentView(R.layout.doc_snippet_views_barcode_scanner)
        val barcodeScannerView = findViewById<BarcodeScannerView>(R.id.barcode_scanner_view)
        val barcodeScanner = ScanbotBarcodeScannerSDK(this).createBarcodeScanner().getOrThrow()
        barcodeScannerView.initCamera()
        // Pass your result handler instead of null to receive the barcodes:
        barcodeScannerView.initScanningBehavior(barcodeScanner, resultHandler = null, callback = null)
    }
}
// @EndTag("Camera permission in views")

fun cameraViewSettingsViewSnippet(barcodeScannerView: BarcodeScannerView) {
    // @Tag("Camera view settings in views")
    barcodeScannerView.initCamera()
    // Change the settings after initCamera(), because it resets the preview mode:
    barcodeScannerView.cameraConfiguration.apply {
        // Possible values: BACK, FRONT
        setCameraModule(CameraModule.BACK)
        // Possible values: FILL_IN, FIT_IN
        setCameraPreviewMode(CameraPreviewMode.FILL_IN)
        // Let the user tap the camera view to focus:
        setAutoFocusOnTouch(true)
    }
    // @EndTag("Camera view settings in views")
}

fun AppCompatActivity.flashlightAndZoomViewSnippet(
    barcodeScannerView: BarcodeScannerView,
    barcodeScanner: BarcodeScanner,
) {
    // @Tag("Flashlight and zoom buttons in views")
    var flashEnabled = false
    var zoomLevel = 1.0f

    findViewById<Button>(R.id.flash_button).setOnClickListener {
        flashEnabled = !flashEnabled
        barcodeScannerView.viewController.useFlash(flashEnabled)
    }
    findViewById<Button>(R.id.zoom_button).setOnClickListener {
        // Switch between no zoom (1.0) and a zoom level of 2.0:
        zoomLevel = if (zoomLevel == 1.0f) 2.0f else 1.0f
        barcodeScannerView.cameraConfiguration.setPhysicalZoomRatio(zoomLevel)
    }
    // @EndTag("Flashlight and zoom buttons in views")

    // @Tag("Keeping the flashlight and the zoom in views")
    barcodeScannerView.initCamera()
    barcodeScannerView.initScanningBehavior(
        barcodeScanner,
        resultHandler = null,
        callback = object : IBarcodeScannerViewCallback {
            override fun onCameraOpen() {
                // The flashlight and the zoom reset each time the camera opens, so set them again:
                barcodeScannerView.viewController.useFlash(flashEnabled)
                barcodeScannerView.cameraConfiguration.setPhysicalZoomRatio(zoomLevel)
            }

            // Not needed in this example:
            override fun onPictureTaken(image: ImageRef, captureInfo: CaptureInfo) {}
            override fun onSelectionOverlayBarcodeClicked(barcodeItem: BarcodeItem) {}
        },
    )
    // @EndTag("Keeping the flashlight and the zoom in views")
}

fun AppCompatActivity.pauseScanningViewSnippet(
    barcodeScannerView: BarcodeScannerView,
    barcodeScanner: BarcodeScanner,
) {
    // @Tag("Pause scanning in views")
    val resumeButton = findViewById<Button>(R.id.resume_button)
    var scanningPaused = false

    barcodeScannerView.initCamera()
    barcodeScannerView.initScanningBehavior(
        barcodeScanner,
        resultHandler = { result, _ ->
            result.onSuccess { data ->
                data.barcodes.firstOrNull()?.let { barcode ->
                    // Pause scanning. The camera keeps running:
                    barcodeScannerView.viewController.isFrameProcessingEnabled = false
                    runOnUiThread {
                        scanningPaused = true
                        resumeButton.text = "Scanned: ${barcode.text}. Scan next"
                        resumeButton.isVisible = true
                    }
                }
            }
            false
        },
        callback = object : IBarcodeScannerViewCallback {
            override fun onCameraOpen() {
                // Scanning turns on each time the camera opens, so keep the pause:
                barcodeScannerView.viewController.isFrameProcessingEnabled = !scanningPaused
            }

            // Not needed in this example:
            override fun onPictureTaken(image: ImageRef, captureInfo: CaptureInfo) {}
            override fun onSelectionOverlayBarcodeClicked(barcodeItem: BarcodeItem) {}
        },
    )
    // @EndTag("Pause scanning in views")

    // @Tag("Resume scanning in views")
    resumeButton.setOnClickListener {
        scanningPaused = false
        resumeButton.isVisible = false
        barcodeScannerView.viewController.isFrameProcessingEnabled = true
    }
    // @EndTag("Resume scanning in views")
}

fun cameraOffAndOnViewSnippet(barcodeScannerView: BarcodeScannerView, cameraEnabled: Boolean) {
    // @Tag("Turning the camera off and on in views")
    if (cameraEnabled) {
        // Open the camera and start scanning again:
        barcodeScannerView.viewController.startPreview()
    } else {
        // Close the camera and stop scanning. The last camera image stays on the screen:
        barcodeScannerView.viewController.stopPreview()
    }
    // @EndTag("Turning the camera off and on in views")
}

fun takePictureViewSnippet(
    barcodeScannerView: BarcodeScannerView,
    barcodeScanner: BarcodeScanner,
    pictureButton: Button,
) {
    // @Tag("Taking a picture in views")
    barcodeScannerView.initCamera()
    barcodeScannerView.initScanningBehavior(
        barcodeScanner,
        resultHandler = null,
        callback = object : IBarcodeScannerViewCallback {
            override fun onPictureTaken(image: ImageRef, captureInfo: CaptureInfo) {
                // This is a background thread. Handle the picture here, for example save it:
            }

            // Not needed in this example:
            override fun onCameraOpen() {}
            override fun onSelectionOverlayBarcodeClicked(barcodeItem: BarcodeItem) {}
        },
    )
    pictureButton.setOnClickListener {
        barcodeScannerView.viewController.takePicture(acquireFocus = false)
    }
    // @EndTag("Taking a picture in views")
}

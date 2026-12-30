package io.scanbot.example.sdk.barcode.doc_code_snippet.views

import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.view.ViewGroup.LayoutParams.WRAP_CONTENT
import android.widget.Button
import android.widget.FrameLayout
import android.widget.TextView
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import io.scanbot.example.sdk.barcode.R
import io.scanbot.sdk.barcode.BarcodeFormat
import io.scanbot.sdk.barcode.BarcodeFormats
import io.scanbot.sdk.barcode.BarcodeScanner
import io.scanbot.sdk.barcode.setBarcodeFormats
import io.scanbot.sdk.barcode.ui.BarcodeScannerView
import io.scanbot.sdk.geometry.AspectRatio

fun AppCompatActivity.viewfinderSettingsViewSnippet(barcodeScannerView: BarcodeScannerView) {
    // @Tag("Viewfinder settings in views")
    barcodeScannerView.initCamera()
    // The viewfinder takes sizes in pixels, so convert the dp values:
    val density = resources.displayMetrics.density
    // Change the settings after initCamera(), because it resets the shape:
    barcodeScannerView.finderViewController.apply {
        setRequiredAspectRatios(listOf(AspectRatio(3.0, 1.0)))
        // Keep at least 48 dp between the viewfinder and the top of the safe area:
        setFinderInset(top = (48 * density).toInt())
        // Darken the area around the viewfinder:
        setOverlayColor(Color.argb(153, 0, 0, 0))
        // Draw a yellow outline:
        setStrokeColor(Color.YELLOW)
        setStrokeWidth((4 * density).toInt())
    }
    // @EndTag("Viewfinder settings in views")
}

fun AppCompatActivity.viewfinderSafeAreaViewSnippet() {
    // @Tag("Safe area for the system bars")
    // Draw the camera view under the system bars, with light icons on the camera image:
    enableEdgeToEdge(
        statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
        navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
    )
    setContentView(R.layout.doc_snippet_views_full_screen)

    // Keep the viewfinder out of the area under the system bars:
    val barcodeScannerView = findViewById<BarcodeScannerView>(R.id.barcode_scanner_view)
    ViewCompat.setOnApplyWindowInsetsListener(barcodeScannerView) { _, insets ->
        val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
        barcodeScannerView.finderViewController.setSafeAreaInset(
            top = systemBars.top,
            bottom = systemBars.bottom,
        )
        insets
    }
    // @EndTag("Safe area for the system bars")
}

fun removeViewfinderViewSnippet(barcodeScannerView: BarcodeScannerView) {
    // @Tag("Removing the viewfinder")
    barcodeScannerView.finderViewController.setFinderEnabled(false)
    // @EndTag("Removing the viewfinder")
}

fun AppCompatActivity.contentAboveViewfinderViewSnippet(barcodeScannerView: BarcodeScannerView) {
    // @Tag("Hint above the viewfinder")
    val hint = TextView(this).apply {
        text = "Point the camera at a barcode"
        setTextColor(Color.WHITE)
        gravity = Gravity.CENTER
    }
    barcodeScannerView.finderViewController.addTopPlaceholder(hint)
    // @EndTag("Hint above the viewfinder")
}

fun AppCompatActivity.contentInsideViewfinderViewSnippet(barcodeScannerView: BarcodeScannerView) {
    // @Tag("Frame inside the viewfinder")
    val strokeWidth = (2 * resources.displayMetrics.density).toInt()
    val frame = View(this).apply {
        background = GradientDrawable().apply { setStroke(strokeWidth, Color.CYAN) }
    }
    barcodeScannerView.finderViewController.addFinderPlaceholder(frame)
    // @EndTag("Frame inside the viewfinder")
}

fun AppCompatActivity.contentBelowViewfinderViewSnippet(barcodeScannerView: BarcodeScannerView) {
    // @Tag("Button below the viewfinder")
    val button = Button(this).apply {
        text = "Enter code manually"
        setOnClickListener { /* Handle the click here */ }
    }
    // A button passed directly doesn't react to taps, so put it in a container:
    val container = FrameLayout(this).apply {
        addView(
            button,
            FrameLayout.LayoutParams(WRAP_CONTENT, WRAP_CONTENT, Gravity.CENTER),
        )
    }
    barcodeScannerView.finderViewController.addBottomPlaceholder(container)
    // @EndTag("Button below the viewfinder")
}

// @Tag("Viewfinder for the barcode type in views")
// Call this function after initCamera() and each time the barcode type changes:
fun setBarcodeType(
    barcodeScannerView: BarcodeScannerView,
    barcodeScanner: BarcodeScanner,
    scanQrCodes: Boolean,
) {
    // Accept only QR codes or only 1D barcodes:
    barcodeScanner.setConfiguration(
        barcodeScanner.copyCurrentConfiguration().apply {
            setBarcodeFormats(
                if (scanQrCodes) listOf(BarcodeFormat.QR_CODE) else BarcodeFormats.oned,
            )
        },
    )
    // Use a square viewfinder for QR codes and a wide one for 1D barcodes:
    val aspectRatio = if (scanQrCodes) AspectRatio(1.0, 1.0) else AspectRatio(3.0, 1.0)
    barcodeScannerView.finderViewController.setRequiredAspectRatios(listOf(aspectRatio))
}
// @EndTag("Viewfinder for the barcode type in views")

package com.example.mst_kokokrunch

import androidx.lifecycle.lifecycleScope
import com.example.mst_kokokrunch.data.api.SupabaseClient
import com.example.mst_kokokrunch.data.model.ProductCache
import com.example.mst_kokokrunch.data.model.ProductModel
import com.example.mst_kokokrunch.data.model.formatRupiah
import kotlinx.coroutines.launch
import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.OptIn
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.camera.core.CameraSelector
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.core.content.ContextCompat
import com.example.mst_kokokrunch.databinding.ActivityScanQrBinding
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors


class ScanQrActivity : AppCompatActivity() {

    private lateinit var binding: ActivityScanQrBinding
    private lateinit var cameraExecutor: ExecutorService
    private var lastScannedValue: String? = null

    private val scanner = BarcodeScanning.getClient(
        BarcodeScannerOptions.Builder()
            .setBarcodeFormats(Barcode.FORMAT_QR_CODE)
            .build()
    )

    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            startCamera()
        } else {
            Toast.makeText(this, "Izin kamera diperlukan untuk scan QR", Toast.LENGTH_SHORT).show()
            finish()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityScanQrBinding.inflate(layoutInflater)
        setContentView(binding.root)

        cameraExecutor = Executors.newSingleThreadExecutor()

        binding.btnBackScan.setOnClickListener { finish() }

        // Diubah: sekarang tombol memakai hasil scan untuk cek produk & buka Bottom Sheet
        binding.btnUseResult.setOnClickListener {
            lastScannedValue?.let { value ->
                handleScanResult(value)
            }
        }

        if (hasCameraPermission()) {
            startCamera()
        } else {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    private fun hasCameraPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED
    }

    @OptIn(ExperimentalGetImage::class)
    private fun startCamera() {
        val cameraProviderFuture = ProcessCameraProvider.getInstance(this)
        cameraProviderFuture.addListener({
            val cameraProvider = cameraProviderFuture.get()

            val preview = Preview.Builder().build().apply {
                setSurfaceProvider(binding.previewView.surfaceProvider)
            }

            val imageAnalyzer = ImageAnalysis.Builder()
                .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                .build()
                .apply {
                    setAnalyzer(cameraExecutor) { imageProxy ->
                        val mediaImage = imageProxy.image
                        if (mediaImage == null) {
                            imageProxy.close()
                            return@setAnalyzer
                        }

                        val image = InputImage.fromMediaImage(
                            mediaImage,
                            imageProxy.imageInfo.rotationDegrees
                        )

                        scanner.process(image)
                            .addOnSuccessListener { barcodes ->
                                if (barcodes.isNotEmpty()) {
                                    val rawValue = barcodes[0].rawValue
                                    if (!rawValue.isNullOrEmpty() && rawValue != lastScannedValue) {
                                        lastScannedValue = rawValue
                                        runOnUiThread {
                                            binding.tvScanResult.text = "Hasil: $rawValue"
                                            binding.btnUseResult.visibility = View.VISIBLE
                                        }
                                    }
                                }
                            }
                            .addOnCompleteListener { imageProxy.close() }
                    }
                }

            try {
                cameraProvider.unbindAll()
                cameraProvider.bindToLifecycle(
                    this,
                    CameraSelector.DEFAULT_BACK_CAMERA,
                    preview,
                    imageAnalyzer
                )
            } catch (e: Exception) {
                Log.e("ScanQrActivity", "Gagal membuka kamera", e)
            }
        }, ContextCompat.getMainExecutor(this))
    }

    private fun handleScanResult(qrText: String) {
        binding.btnUseResult.isEnabled = false
        binding.tvScanResult.text = "Mengecek produk: $qrText..."

        lifecycleScope.launch {
            val allProducts = try {
                val fetched = SupabaseClient.apiService.getProducts()
                ProductCache.items = fetched
                fetched
            } catch (_: Exception) {
                ProductCache.items
            }

            val clean = qrText.trim()
            val product = allProducts.firstOrNull {
                it.code.equals(clean, ignoreCase = true) ||
                        it.name.equals(clean, ignoreCase = true)
            }

            if (isFinishing || isDestroyed) return@launch
            binding.btnUseResult.isEnabled = true

            if (product != null) {
                binding.tvScanResult.text = "Ditemukan: ${product.name}"
                showProductBottomSheet(product)
            } else {
                binding.tvScanResult.text = "Kode tidak ditemukan: $qrText"
                AlertDialog.Builder(this@ScanQrActivity)
                    .setTitle("Hasil Scan QR")
                    .setMessage("Kode tidak ditemukan di katalog:\n$qrText")
                    .setPositiveButton("Tutup") { _, _ ->
                        lastScannedValue = null
                    }
                    .show()
            }
        }
    }

    private fun showProductBottomSheet(product: ProductModel) {
        val dialog = BottomSheetDialog(this)
        val sheetView = layoutInflater.inflate(R.layout.bottom_sheet_scan_product, null)

        sheetView.findViewById<TextView>(R.id.tvBsTitle).text = product.name
        sheetView.findViewById<TextView>(R.id.tvBsCode).text =
            "Kode: ${product.code} • ${product.category}"
        sheetView.findViewById<TextView>(R.id.tvBsPriceStock).text =
            "${formatRupiah(product.price)}   |   Stok: ${product.stock}"
        sheetView.findViewById<TextView>(R.id.tvBsDesc).text = product.description

        sheetView.findViewById<Button>(R.id.btnBsDetail).setOnClickListener {
            dialog.dismiss()
            val intent = Intent(this, BaseActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                putExtra("open_detail_code", product.code)
            }
            startActivity(intent)
            finish()
        }

        dialog.setOnDismissListener {
            lastScannedValue = null
        }

        dialog.setContentView(sheetView)
        dialog.show()
    }

    override fun onDestroy() {
        super.onDestroy()
        cameraExecutor.shutdown()
        scanner.close()
    }

    companion object {
        // Tetap dipertahankan agar referensi lama (jika masih ada) tidak error
        const val EXTRA_QR_RESULT = "EXTRA_QR_RESULT"
    }
}
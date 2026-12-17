package com.example.mst_kokokrunch

import android.Manifest
import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.ContentValues
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.mst_kokokrunch.data.api.SupabaseClient
import com.example.mst_kokokrunch.data.model.CartModel
import com.example.mst_kokokrunch.data.model.ReviewModel
import com.example.mst_kokokrunch.databinding.FragmentDetailProductBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.launch

class DetailProductFragment : Fragment() {

    private var _binding: FragmentDetailProductBinding? = null
    private val binding get() = _binding!!

    private val reviewList = mutableListOf<ReviewModel>()
    private lateinit var reviewAdapter: ReviewAdapter

    private var currentPhotoUri: Uri? = null

    private val cameraLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            currentPhotoUri?.let { uri ->
                _binding?.let { safeBinding ->
                    safeBinding.ivCapturedImage.visibility = View.VISIBLE
                    safeBinding.ivCapturedImage.setImageURI(uri)
                }
                context?.let { ctx ->
                    @Suppress("DEPRECATION")
                    ctx.sendBroadcast(Intent(Intent.ACTION_MEDIA_SCANNER_SCAN_FILE, uri))
                    Toast.makeText(
                        ctx,
                        "Foto tersimpan di Galeri (Pictures/BerkahPalma)",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }

    private val cameraPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            openCamera()
        } else {
            context?.let { ctx ->
                Toast.makeText(ctx, "Izin kamera diperlukan", Toast.LENGTH_SHORT).show()
            }
        }
    }

    companion object {
        private const val ARG_PRODUCT_ID = "PRODUCT_ID"

        fun newInstance(productId: String): DetailProductFragment {
            val fragment = DetailProductFragment()
            val args = Bundle()
            args.putString(ARG_PRODUCT_ID, productId)
            fragment.arguments = args
            return fragment
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDetailProductBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Tombol Kembali
        binding.btnBack.setOnClickListener {
            parentFragmentManager.popBackStack()
        }

        // Ambil data produk dari arguments (jika dikirim dari Catalog/Home)
        val productId = arguments?.getString(ARG_PRODUCT_ID)
        val selectedProduct = productId?.let { ProductData.findById(it) }

        if (selectedProduct != null) {
            val formatRupiah = java.text.NumberFormat.getCurrencyInstance(java.util.Locale("in", "ID"))

            binding.tvProductName.text = selectedProduct.name
            binding.tvProductPrice.text = formatRupiah.format(selectedProduct.price)
            binding.tvProductTag.text = selectedProduct.age
            binding.tvContentDeskripsi.text =
                "Bibit kelapa sawit unggul varietas ${selectedProduct.name} siap tanam (umur ${selectedProduct.age})."
            binding.imgDetailProduct.setImageResource(selectedProduct.imageRes)
        }

        // 1. Setup RecyclerView Ulasan (CRUD ke-2)
        reviewAdapter = ReviewAdapter(
            reviewList = reviewList,
            onEditClick = { review -> showEditReviewDialog(review) },
            onDeleteClick = { review -> deleteReviewFromSupabase(review) }
        )
        binding.rvReviews.layoutManager = LinearLayoutManager(requireContext())
        binding.rvReviews.adapter = reviewAdapter

        // 2. Listener Add to Basket (Tabel cart)
        binding.barAddToBasket.setOnClickListener {
            addItemToSupabaseCart()
        }

        // 3. Listener Ambil Foto Kamera (Camera Capture)
        binding.btnCapturePhoto.setOnClickListener {
            if (hasCameraPermission()) {
                openCamera()
            } else {
                cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
            }
        }

        // 4. Listener Kirim Ulasan (Create di tabel reviews)
        binding.btnSubmitReview.setOnClickListener {
            val reviewer = binding.etReviewerName.text.toString().trim()
            val comment = binding.etReviewComment.text.toString().trim()
            if (reviewer.isEmpty() || comment.isEmpty()) {
                Toast.makeText(requireContext(), "Nama dan ulasan tidak boleh kosong", Toast.LENGTH_SHORT).show()
            } else {
                addReviewToSupabase(reviewer, comment)
            }
        }

        // Muat daftar ulasan dari Supabase saat halaman dibuka
        loadReviewsFromSupabase()
    }

    // ================= OPERASI KAMERA (CAPTURE FOTO) =================
    private fun hasCameraPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            requireContext(),
            Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED
    }

    private fun openCamera() {
        val intent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
        val photoUri = createGalleryPhotoUri()
        if (photoUri == null) {
            Toast.makeText(
                requireContext(),
                "Gagal menyiapkan file penyimpanan foto",
                Toast.LENGTH_SHORT
            ).show()
            return
        }
        currentPhotoUri = photoUri
        intent.putExtra(MediaStore.EXTRA_OUTPUT, photoUri)
        try {
            cameraLauncher.launch(intent)
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(
                requireContext(),
                "Aplikasi kamera tidak ditemukan",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    private fun createGalleryPhotoUri(): Uri? {
        val folderName = "BerkahPalma"
        val values = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, "IMG_${System.currentTimeMillis()}.jpg")
            put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/$folderName")
            }
        }
        return requireContext().contentResolver.insert(
            MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
            values
        )
    }

    // ================= OPERASI CART (TABEL CART) =================
    private fun addItemToSupabaseCart() {
        val productId = arguments?.getString(ARG_PRODUCT_ID)
        val selectedProduct = productId?.let { ProductData.findById(it) }

        val productName = selectedProduct?.name ?: binding.tvProductName.text.toString()
        val productPrice = selectedProduct?.price ?: 35000.0
        val productImage = selectedProduct?.imageRes ?: R.drawable.bibit

        lifecycleScope.launch {
            try {
                val currentCart = SupabaseClient.apiService.getCartItems()
                val existingItem = currentCart.find { it.name.equals(productName, ignoreCase = true) }

                if (existingItem != null && existingItem.id != null) {
                    SupabaseClient.apiService.updateCartQuantity(
                        idFilter = "eq.${existingItem.id}",
                        body = mapOf("quantity" to (existingItem.quantity + 1))
                    )
                } else {
                    val newItem = CartModel(
                        name = productName,
                        price = productPrice,
                        quantity = 1,
                        image_res = productImage
                    )
                    SupabaseClient.apiService.addToCart(newItem)
                }
                Toast.makeText(requireContext(), "$productName ditambahkan ke keranjang!", Toast.LENGTH_SHORT).show()
            } catch (e: Exception) {
                Toast.makeText(requireContext(), "Gagal tambah ke keranjang: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    // ================= OPERASI REVIEWS (CRUD KE-2) =================
    private fun loadReviewsFromSupabase() {
        val currentProduct = binding.tvProductName.text.toString()
        lifecycleScope.launch {
            try {
                val allReviews = SupabaseClient.apiService.getReviews()
                val filtered = allReviews.filter { it.name.equals(currentProduct, ignoreCase = true) }
                reviewAdapter.updateData(filtered)
            } catch (e: Exception) {
                Toast.makeText(requireContext(), "Gagal memuat ulasan: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun addReviewToSupabase(reviewer: String, comment: String) {
        val currentProduct = binding.tvProductName.text.toString()
        lifecycleScope.launch {
            try {
                val newReview = ReviewModel(
                    name = currentProduct,
                    reviewer_name = reviewer,
                    comment = comment
                )
                val response = SupabaseClient.apiService.addReview(newReview)
                if (response.isSuccessful) {
                    binding.etReviewerName.text.clear()
                    binding.etReviewComment.text.clear()
                    Toast.makeText(requireContext(), "Ulasan berhasil ditambahkan!", Toast.LENGTH_SHORT).show()
                    loadReviewsFromSupabase()
                }
            } catch (e: Exception) {
                Toast.makeText(requireContext(), "Gagal mengirim ulasan: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun showEditReviewDialog(review: ReviewModel) {
        val reviewId = review.id ?: return
        val inputEdit = EditText(requireContext()).apply {
            setText(review.comment)
            setPadding(48, 32, 48, 32)
        }

        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Edit Ulasan (${review.reviewer_name})")
            .setView(inputEdit)
            .setPositiveButton("Simpan") { dialog, _ ->
                val updatedComment = inputEdit.text.toString().trim()
                if (updatedComment.isNotEmpty()) {
                    lifecycleScope.launch {
                        try {
                            SupabaseClient.apiService.updateReview(
                                idFilter = "eq.$reviewId",
                                body = mapOf("comment" to updatedComment)
                            )
                            Toast.makeText(requireContext(), "Ulasan diperbarui!", Toast.LENGTH_SHORT).show()
                            loadReviewsFromSupabase()
                        } catch (e: Exception) {
                            Toast.makeText(requireContext(), "Gagal update ulasan", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
                dialog.dismiss()
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun deleteReviewFromSupabase(review: ReviewModel) {
        val reviewId = review.id ?: return
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Hapus Ulasan")
            .setMessage("Yakin ingin menghapus ulasan dari ${review.reviewer_name}?")
            .setPositiveButton("Hapus") { dialog, _ ->
                lifecycleScope.launch {
                    try {
                        SupabaseClient.apiService.deleteReview(idFilter = "eq.$reviewId")
                        Toast.makeText(requireContext(), "Ulasan dihapus!", Toast.LENGTH_SHORT).show()
                        loadReviewsFromSupabase()
                    } catch (e: Exception) {
                        Toast.makeText(requireContext(), "Gagal menghapus ulasan", Toast.LENGTH_SHORT).show()
                    }
                }
                dialog.dismiss()
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
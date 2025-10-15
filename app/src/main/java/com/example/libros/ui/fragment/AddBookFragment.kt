package com.example.libros.ui.fragment

import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.libros.data.api.BookService
import com.example.libros.data.api.RetrofitClient
import com.example.libros.data.api.UploadService
import com.example.libros.data.model.CreateBookRequest
import com.example.libros.data.model.ImageData
import com.example.libros.databinding.FragmentAddBookBinding
import com.example.libros.ui.adapter.ImageSliderAdapter
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File

class AddBookFragment : Fragment() {
    private var _binding: FragmentAddBookBinding? = null
    private val binding get() = _binding!!
    private lateinit var bookService: BookService
    private lateinit var uploadService: UploadService
    private val uploadedImages = mutableListOf<ImageData>()
    private val selectedImageUris = mutableListOf<Uri>()

    private val imagePickerLauncher = registerForActivityResult(
        ActivityResultContracts.GetMultipleContents()
    ) { uris ->
        if (uris.isNotEmpty()) {
            selectedImageUris.clear()
            selectedImageUris.addAll(uris)
            uploadImages()
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAddBookBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val retrofit = RetrofitClient.getStoreRetrofit(requireContext())
        bookService = retrofit.create(BookService::class.java)
        uploadService = retrofit.create(UploadService::class.java)

        setupListeners()
    }

    private fun setupListeners() {
        binding.buttonSelectImages.setOnClickListener {
            imagePickerLauncher.launch("image/*")
        }

        binding.buttonCreateBook.setOnClickListener {
            createBook()
        }
    }

    private fun uploadImages() {
        binding.progressBar.visibility = View.VISIBLE
        uploadedImages.clear()

        lifecycleScope.launch {
            try {
                selectedImageUris.forEach { uri ->
                    val file = createTempFileFromUri(uri)
                    val requestFile = file.asRequestBody("image/*".toMediaTypeOrNull())
                    val body = MultipartBody.Part.createFormData("content", file.name, requestFile)

                    val response = uploadService.uploadImage(body)
                    if (response.isSuccessful && response.body() != null) {
                        uploadedImages.add(response.body()!!)
                    }

                    file.delete()
                }

                binding.progressBar.visibility = View.GONE
                updateImagePreview()
                Toast.makeText(requireContext(), "${uploadedImages.size} imágenes subidas", Toast.LENGTH_SHORT).show()
            } catch (e: Exception) {
                binding.progressBar.visibility = View.GONE
                Toast.makeText(requireContext(), "Error al subir imágenes: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun updateImagePreview() {
        binding.textViewImageCount.text = "${uploadedImages.size} imágenes seleccionadas"

        if (uploadedImages.isNotEmpty()) {
            binding.viewPagerImages.visibility = View.VISIBLE
            val adapter = ImageSliderAdapter(uploadedImages)
            binding.viewPagerImages.adapter = adapter
        }
    }

    private fun createTempFileFromUri(uri: Uri): File {
        val inputStream = requireContext().contentResolver.openInputStream(uri)
        val tempFile = File.createTempFile("upload", ".jpg", requireContext().cacheDir)
        tempFile.outputStream().use { outputStream ->
            inputStream?.copyTo(outputStream)
        }
        return tempFile
    }

    private fun createBook() {
        val title = binding.editTextTitle.text.toString()
        val author = binding.editTextAuthor.text.toString()
        val description = binding.editTextDescription.text.toString()
        val category = binding.editTextCategory.text.toString()
        val priceStr = binding.editTextPrice.text.toString()
        val stockStr = binding.editTextStock.text.toString()

        if (title.isEmpty() || author.isEmpty() || description.isEmpty() ||
            category.isEmpty() || priceStr.isEmpty() || stockStr.isEmpty()) {
            Toast.makeText(requireContext(), "Por favor completa todos los campos", Toast.LENGTH_SHORT).show()
            return
        }

        val price = priceStr.toDoubleOrNull()
        val stock = stockStr.toIntOrNull()

        if (price == null || stock == null) {
            Toast.makeText(requireContext(), "Precio y stock deben ser números válidos", Toast.LENGTH_SHORT).show()
            return
        }

        val request = CreateBookRequest(
            title = title,
            author = author,
            description = description,
            price = price,
            stock = stock,
            categoria = category,
            imagenes = uploadedImages
        )

        binding.progressBar.visibility = View.VISIBLE
        binding.buttonCreateBook.isEnabled = false

        lifecycleScope.launch {
            try {
                val response = bookService.createBook(request)

                binding.progressBar.visibility = View.GONE
                binding.buttonCreateBook.isEnabled = true

                if (response.isSuccessful) {
                    Toast.makeText(requireContext(), "Libro creado exitosamente", Toast.LENGTH_SHORT).show()
                    clearForm()
                    // Volver al fragmento de libros
                    parentFragmentManager.popBackStack()
                } else {
                    Toast.makeText(requireContext(), "Error: ${response.code()}", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                binding.progressBar.visibility = View.GONE
                binding.buttonCreateBook.isEnabled = true
                Toast.makeText(requireContext(), "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun clearForm() {
        binding.editTextTitle.text?.clear()
        binding.editTextAuthor.text?.clear()
        binding.editTextDescription.text?.clear()
        binding.editTextCategory.text?.clear()
        binding.editTextPrice.text?.clear()
        binding.editTextStock.text?.clear()
        uploadedImages.clear()
        selectedImageUris.clear()
        binding.viewPagerImages.visibility = View.GONE
        binding.textViewImageCount.text = "0 imágenes seleccionadas"
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}


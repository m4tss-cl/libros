package com.example.libros.ui.activity

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.libros.data.model.Book
import com.example.libros.databinding.ActivityBookDetailBinding
import com.example.libros.ui.adapter.ImageSliderAdapter

class BookDetailActivity : AppCompatActivity() {
    private lateinit var binding: ActivityBookDetailBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityBookDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val book = intent.getSerializableExtra("book") as? Book
        book?.let { displayBook(it) }
    }

    private fun displayBook(book: Book) {
        binding.textViewTitle.text = book.title
        binding.textViewAuthor.text = "Por: ${book.author}"
        binding.textViewPrice.text = "$${book.price}"
        binding.textViewCategory.text = "Categoría: ${book.categoria}"
        binding.textViewStock.text = "Stock: ${book.stock} unidades"
        binding.textViewDescription.text = book.description

        // Configurar ViewPager con imágenes
        book.imagenes?.let { images ->
            if (images.isNotEmpty()) {
                val adapter = ImageSliderAdapter(images)
                binding.viewPagerImages.adapter = adapter
            }
        }
    }
}


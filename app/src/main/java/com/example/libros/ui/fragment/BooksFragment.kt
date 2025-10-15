package com.example.libros.ui.fragment

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.widget.addTextChangedListener
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.libros.data.api.BookService
import com.example.libros.data.api.RetrofitClient
import com.example.libros.data.model.Book
import com.example.libros.databinding.FragmentBooksBinding
import com.example.libros.ui.activity.BookDetailActivity
import com.example.libros.ui.adapter.BookAdapter
import kotlinx.coroutines.launch
import java.io.Serializable

class BooksFragment : Fragment() {
    private var _binding: FragmentBooksBinding? = null
    private val binding get() = _binding!!
    private lateinit var bookService: BookService
    private lateinit var bookAdapter: BookAdapter
    private var allBooks: List<Book> = emptyList()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentBooksBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        bookService = RetrofitClient.getStoreRetrofit(requireContext()).create(BookService::class.java)

        setupRecyclerView()
        setupListeners()
        loadBooks()
    }

    private fun setupRecyclerView() {
        bookAdapter = BookAdapter { book ->
            openBookDetail(book)
        }

        binding.recyclerViewBooks.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = bookAdapter
        }
    }

    private fun setupListeners() {
        binding.fabAddBook.setOnClickListener {
            // Navegar al fragmento de agregar libro
            parentFragmentManager.beginTransaction()
                .replace(android.R.id.content, AddBookFragment())
                .addToBackStack(null)
                .commit()
        }

        binding.editTextSearch.addTextChangedListener { text ->
            val query = text.toString()
            val filteredBooks = searchBooks(query, allBooks)
            bookAdapter.submitList(filteredBooks)

            binding.textViewEmpty.visibility = if (filteredBooks.isEmpty()) View.VISIBLE else View.GONE
        }
    }

    private fun loadBooks() {
        binding.progressBar.visibility = View.VISIBLE

        lifecycleScope.launch {
            try {
                val response = bookService.getAllBooks()

                binding.progressBar.visibility = View.GONE

                if (response.isSuccessful && response.body() != null) {
                    allBooks = response.body()!!
                    bookAdapter.submitList(allBooks)
                    binding.textViewEmpty.visibility = if (allBooks.isEmpty()) View.VISIBLE else View.GONE
                } else {
                    binding.textViewEmpty.visibility = View.VISIBLE
                }
            } catch (e: Exception) {
                binding.progressBar.visibility = View.GONE
                binding.textViewEmpty.visibility = View.VISIBLE
            }
        }
    }

    private fun searchBooks(query: String, books: List<Book>): List<Book> {
        if (query.isEmpty()) return books

        val lowerCaseQuery = query.lowercase()
        return books.filter { book ->
            book.title.lowercase().contains(lowerCaseQuery) ||
            book.author.lowercase().contains(lowerCaseQuery) ||
            book.categoria.lowercase().contains(lowerCaseQuery) ||
            book.description.lowercase().contains(lowerCaseQuery)
        }
    }

    private fun openBookDetail(book: Book) {
        val intent = Intent(requireContext(), BookDetailActivity::class.java)
        intent.putExtra("book", book as Serializable)
        startActivity(intent)
    }

    override fun onResume() {
        super.onResume()
        loadBooks()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

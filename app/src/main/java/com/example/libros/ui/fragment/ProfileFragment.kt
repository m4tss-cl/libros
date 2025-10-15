package com.example.libros.ui.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.libros.data.api.AuthService
import com.example.libros.data.api.RetrofitClient
import com.example.libros.data.api.TokenManager
import com.example.libros.databinding.FragmentProfileBinding
import com.example.libros.ui.activity.HomeActivity
import kotlinx.coroutines.launch

class ProfileFragment : Fragment() {
    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!
    private lateinit var authService: AuthService
    private lateinit var tokenManager: TokenManager

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        tokenManager = TokenManager(requireContext())
        authService = RetrofitClient.getAuthRetrofit(requireContext()).create(AuthService::class.java)

        setupListeners()
        loadUserInfo()
    }

    private fun setupListeners() {
        binding.buttonLogout.setOnClickListener {
            tokenManager.clearToken()
            (activity as? HomeActivity)?.navigateToMain()
        }
    }

    private fun loadUserInfo() {
        binding.progressBar.visibility = View.VISIBLE

        lifecycleScope.launch {
            try {
                val response = authService.getMe()

                binding.progressBar.visibility = View.GONE

                if (response.isSuccessful && response.body() != null) {
                    val user = response.body()!!
                    binding.textViewUserName.text = "${user.name} ${user.apellido}"
                    binding.textViewUserEmail.text = user.email ?: "Sin email"
                } else {
                    binding.textViewUserName.text = "Error al cargar usuario"
                }
            } catch (e: Exception) {
                binding.progressBar.visibility = View.GONE
                binding.textViewUserName.text = "Error: ${e.message}"
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

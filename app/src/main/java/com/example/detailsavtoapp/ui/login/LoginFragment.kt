package com.example.detailsavtoapp.ui.login

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.detailsavtoapp.R
import com.example.detailsavtoapp.api.AuthTokenHolder
import com.example.detailsavtoapp.api.RetrofitClient
import com.example.detailsavtoapp.api.model.auth.AuthResponse
import com.example.detailsavtoapp.api.model.auth.LoginRequest
import com.example.detailsavtoapp.data.SessionStorage
import com.example.detailsavtoapp.databinding.FragmentLoginBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class LoginFragment : Fragment() {

    private var _binding: FragmentLoginBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentLoginBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.btnLogin.setOnClickListener {
            val email = binding.etEmail.text.toString().trim()
            val password = binding.etPassword.text.toString()

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(requireContext(), "Введите email и пароль", Toast.LENGTH_SHORT).show()
            } else {
                login(email, password)
            }
        }

        binding.btnRegister.setOnClickListener {
            findNavController().navigate(R.id.action_login_to_register)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private fun login(email: String, password: String) {
        binding.btnLogin.isEnabled = false
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val response = withContext(Dispatchers.IO) {
                    RetrofitClient.apiService.login(LoginRequest(email = email, password = password))
                }
                if (response.isSuccessful) {
                    val auth = response.body()
                    handleAuthSuccess(auth)
                } else {
                    Toast.makeText(
                        requireContext(),
                        "Ошибка: ${response.code()}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            } catch (e: Exception) {
                Toast.makeText(
                    requireContext(),
                    "Ошибка сети: ${e.message}",
                    Toast.LENGTH_SHORT
                ).show()
            } finally {
                _binding?.btnLogin?.isEnabled = true
            }
        }
    }

    private fun handleAuthSuccess(auth: AuthResponse?) {
        if (auth == null) {
            Toast.makeText(requireContext(), "Ошибка ответа сервера", Toast.LENGTH_SHORT).show()
            return
        }
        SessionStorage.saveAuth(requireContext(), auth)
        Toast.makeText(
            requireContext(),
            "Добро пожаловать, ${auth.name}!",
            Toast.LENGTH_SHORT
        ).show()
        findNavController().navigate(R.id.homeFragment)
    }
}

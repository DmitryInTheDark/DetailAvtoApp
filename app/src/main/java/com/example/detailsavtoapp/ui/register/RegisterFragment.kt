package com.example.detailsavtoapp.ui.register

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.detailsavtoapp.R
import com.example.detailsavtoapp.api.RetrofitClient
import com.example.detailsavtoapp.api.model.Role
import com.example.detailsavtoapp.api.model.auth.AuthResponse
import com.example.detailsavtoapp.api.model.auth.RegisterRequest
import com.example.detailsavtoapp.data.SessionStorage
import com.example.detailsavtoapp.databinding.FragmentRegisterBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class RegisterFragment : Fragment() {

    private var _binding: FragmentRegisterBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentRegisterBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRoleSelection()
        binding.btnRegister.setOnClickListener { register() }
        binding.btnBackToLogin.setOnClickListener { findNavController().navigateUp() }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private fun setupRoleSelection() {
        binding.chipUser.isChecked = true
        binding.shopFieldsContainer.visibility = View.GONE

        binding.chipGroupRole.setOnCheckedStateChangeListener { _, checkedIds ->
            val isShop = checkedIds.contains(R.id.chipShop)
            binding.shopFieldsContainer.visibility = if (isShop) View.VISIBLE else View.GONE
        }
    }

    private fun getSelectedRole(): Role {
        return if (binding.chipGroupRole.checkedChipId == R.id.chipShop) {
            Role.SHOP
        } else {
            Role.USER
        }
    }

    private fun register() {
        val name = binding.etName.text.toString().trim()
        val phone = binding.etPhone.text.toString().trim()
        val email = binding.etEmail.text.toString().trim()
        val password = binding.etPassword.text.toString()
        val role = getSelectedRole()

        when {
            name.isEmpty() -> {
                binding.tilName.error = "Введите имя"
                return
            }
            phone.isEmpty() -> {
                binding.tilName.error = null
                binding.tilPhone.error = "Введите телефон"
                return
            }
            email.isEmpty() -> {
                binding.tilPhone.error = null
                binding.tilEmail.error = "Введите email"
                return
            }
            password.isEmpty() -> {
                binding.tilEmail.error = null
                binding.tilPassword.error = "Введите пароль"
                return
            }
            password.length < 6 -> {
                binding.tilPassword.error = "Пароль должен быть не менее 6 символов"
                return
            }
        }

        if (role == Role.SHOP) {
            val shopName = binding.etShopName.text.toString().trim()
            val shopAddress = binding.etShopAddress.text.toString().trim()
            val shopPhone = binding.etShopPhone.text.toString().trim()
            val shopDescription = binding.etShopDescription.text.toString().trim()
            if (shopName.isEmpty() || shopAddress.isEmpty() || shopPhone.isEmpty()) {
                Toast.makeText(
                    requireContext(),
                    "Заполните все поля магазина",
                    Toast.LENGTH_SHORT
                ).show()
                return
            }
        }

        clearErrors()
        binding.btnRegister.isEnabled = false

        val request = RegisterRequest(
            role = role,
            name = name,
            phone = phone,
            email = email,
            password = password,
            shopName = if (role == Role.SHOP) binding.etShopName.text.toString().trim() else null,
            shopAddress = if (role == Role.SHOP) binding.etShopAddress.text.toString().trim() else null,
            shopPhone = if (role == Role.SHOP) binding.etShopPhone.text.toString().trim() else null,
            shopDescription = if (role == Role.SHOP) binding.etShopDescription.text.toString().trim().takeIf { it.isNotEmpty() } else null
        )

        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val response = withContext(Dispatchers.IO) {
                    RetrofitClient.apiService.register(request)
                }
                if (response.isSuccessful) {
                    val auth = response.body()
                    handleAuthSuccess(auth)
                } else {
                    val errorBody = response.errorBody()?.string()
                    Toast.makeText(
                        requireContext(),
                        "Ошибка: ${response.code()} ${errorBody?.take(100) ?: ""}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            } catch (e: Exception) {
                Toast.makeText(
                    requireContext(),
                    "Ошибка сети: ${e.message}",
                    Toast.LENGTH_SHORT
                ).show()
            } finally {
                _binding?.btnRegister?.isEnabled = true
            }
        }
    }

    private fun clearErrors() {
        binding.tilName.error = null
        binding.tilPhone.error = null
        binding.tilEmail.error = null
        binding.tilPassword.error = null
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

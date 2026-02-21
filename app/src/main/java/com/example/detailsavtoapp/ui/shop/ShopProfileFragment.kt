package com.example.detailsavtoapp.ui.shop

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
import com.example.detailsavtoapp.data.SessionStorage
import com.example.detailsavtoapp.api.model.shop.ShopUpdateRequest
import com.example.detailsavtoapp.databinding.FragmentShopProfileBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ShopProfileFragment : Fragment() {

    private var _binding: FragmentShopProfileBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentShopProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.toolbar.setNavigationOnClickListener {
            requireActivity().onBackPressedDispatcher.onBackPressed()
        }
        binding.btnSave.setOnClickListener { saveShop() }
        binding.btnLogout.setOnClickListener {
            SessionStorage.clear(requireContext())
            findNavController().navigate(R.id.loginFragment)
        }
    }

    override fun onResume() {
        super.onResume()
        loadShop()
    }

    private fun loadShop() {
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val response = withContext(Dispatchers.IO) {
                    RetrofitClient.apiService.getMyShop()
                }
                if (response.isSuccessful) {
                    val shop = response.body() ?: return@launch
                    binding.etShopName.setText(shop.name)
                    binding.etShopAddress.setText(shop.address)
                    binding.etShopPhone.setText(shop.phone)
                    binding.etShopDescription.setText(shop.description)
                } else {
                    Toast.makeText(
                        requireContext(),
                        "Ошибка загрузки магазина: ${response.code()}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            } catch (e: Exception) {
                Toast.makeText(
                    requireContext(),
                    "Ошибка сети: ${e.message}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    private fun saveShop() {
        val name = binding.etShopName.text.toString().trim()
        val address = binding.etShopAddress.text.toString().trim()
        val phone = binding.etShopPhone.text.toString().trim()
        val description = binding.etShopDescription.text.toString().trim()

        if (name.isEmpty() || address.isEmpty() || phone.isEmpty() || description.isEmpty()) {
            Toast.makeText(requireContext(), "Заполните все поля", Toast.LENGTH_SHORT).show()
            return
        }

        val request = ShopUpdateRequest(
            name = name,
            address = address,
            phone = phone,
            description = description
        )

        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val response = withContext(Dispatchers.IO) {
                    RetrofitClient.apiService.updateMyShop(request)
                }
                if (response.isSuccessful) {
                    Toast.makeText(requireContext(), "Магазин обновлён", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(
                        requireContext(),
                        "Ошибка сохранения: ${response.code()}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            } catch (e: Exception) {
                Toast.makeText(
                    requireContext(),
                    "Ошибка сети: ${e.message}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}


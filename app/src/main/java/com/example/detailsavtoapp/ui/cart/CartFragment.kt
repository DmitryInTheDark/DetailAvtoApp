package com.example.detailsavtoapp.ui.cart

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.detailsavtoapp.api.RetrofitClient
import com.example.detailsavtoapp.api.model.order.OrderCreateItem
import com.example.detailsavtoapp.api.model.order.OrderCreateRequest
import com.example.detailsavtoapp.data.CartManager
import com.example.detailsavtoapp.databinding.FragmentCartBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class CartFragment : Fragment() {

    private var _binding: FragmentCartBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCartBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.toolbar.setNavigationOnClickListener {
            requireActivity().onBackPressedDispatcher.onBackPressed()
        }
        binding.btnOrder.setOnClickListener { createOrder() }
    }

    override fun onResume() {
        super.onResume()
        renderCart()
    }

    private fun renderCart() {
        val items = CartManager.getItems()
        binding.itemsContainer.removeAllViews()

        if (items.isEmpty()) {
            binding.tvEmpty.visibility = View.VISIBLE
            binding.tvTotal.text = ""
            return
        }

        binding.tvEmpty.visibility = View.GONE
        val inflater = LayoutInflater.from(requireContext())
        items.forEach { item ->
            val tv = TextView(requireContext())
            tv.text = "${item.product.title} x${item.qty} — ${item.product.price * item.qty} ₽"
            tv.setTextColor(resources.getColor(com.example.detailsavtoapp.R.color.text_primary, null))
            binding.itemsContainer.addView(tv)
        }

        val total = CartManager.getTotalPrice()
        binding.tvTotal.text = getString(com.example.detailsavtoapp.R.string.cart_total, total)
    }

    private fun createOrder() {
        val items = CartManager.getItems()
        if (items.isEmpty()) {
            Toast.makeText(requireContext(), "Корзина пуста", Toast.LENGTH_SHORT).show()
            return
        }

        val contactName = binding.etContactName.text.toString().trim()
        val contactPhone = binding.etContactPhone.text.toString().trim()
        val delivery = binding.etDelivery.text.toString().trim()

        if (contactName.isEmpty() || contactPhone.isEmpty() || delivery.isEmpty()) {
            Toast.makeText(requireContext(), "Заполните данные для заказа", Toast.LENGTH_SHORT).show()
            return
        }

        val orderItems = items.map {
            OrderCreateItem(
                productId = it.product.id,
                qty = it.qty
            )
        }

        val request = OrderCreateRequest(
            items = orderItems,
            contactName = contactName,
            contactPhone = contactPhone,
            deliveryMethod = delivery
        )

        binding.btnOrder.isEnabled = false
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val response = withContext(Dispatchers.IO) {
                    RetrofitClient.apiService.createOrder(request)
                }
                if (response.isSuccessful) {
                    CartManager.clear()
                    renderCart()
                    Toast.makeText(
                        requireContext(),
                        getString(com.example.detailsavtoapp.R.string.cart_order_success),
                        Toast.LENGTH_SHORT
                    ).show()
                } else {
                    Toast.makeText(
                        requireContext(),
                        "Ошибка оформления заказа: ${response.code()}",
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
                binding.btnOrder.isEnabled = true
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}


package com.example.detailsavtoapp.ui.shop

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.detailsavtoapp.api.RetrofitClient
import com.example.detailsavtoapp.api.model.OrderStatus
import com.example.detailsavtoapp.api.model.order.Order
import com.example.detailsavtoapp.api.model.order.OrderStatusUpdateRequest
import com.example.detailsavtoapp.databinding.FragmentShopOrdersBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ShopOrdersFragment : Fragment() {

    private var _binding: FragmentShopOrdersBinding? = null
    private val binding get() = _binding!!

    private lateinit var adapter: ShopOrdersAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentShopOrdersBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.toolbar.setNavigationOnClickListener {
            requireActivity().onBackPressedDispatcher.onBackPressed()
        }

        adapter = ShopOrdersAdapter { order, newStatus ->
            updateOrderStatus(order, newStatus)
        }
        binding.recyclerOrders.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerOrders.adapter = adapter

        binding.swipeRefresh.setOnRefreshListener { loadOrders() }

        if (savedInstanceState == null) {
            loadOrders()
        }
    }

    private fun loadOrders() {
        binding.swipeRefresh.isRefreshing = true
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val response = withContext(Dispatchers.IO) {
                    RetrofitClient.apiService.getMyShopOrders()
                }
                if (response.isSuccessful) {
                    val orders = response.body().orEmpty()
                    adapter.submitList(orders)
                    binding.tvEmpty.visibility = if (orders.isEmpty()) View.VISIBLE else View.GONE
                } else {
                    Toast.makeText(
                        requireContext(),
                        "Ошибка загрузки заказов: ${response.code()}",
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
                binding.swipeRefresh.isRefreshing = false
            }
        }
    }

    private fun updateOrderStatus(order: Order, newStatus: OrderStatus) {
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val request = OrderStatusUpdateRequest(status = newStatus)
                val response = withContext(Dispatchers.IO) {
                    RetrofitClient.apiService.updateOrderStatus(order.id, request)
                }
                if (response.isSuccessful) {
                    Toast.makeText(
                        requireContext(),
                        "Статус обновлён",
                        Toast.LENGTH_SHORT
                    ).show()
                    loadOrders()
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
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

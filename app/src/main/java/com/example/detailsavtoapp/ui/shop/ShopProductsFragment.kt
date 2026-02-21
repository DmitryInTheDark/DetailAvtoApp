package com.example.detailsavtoapp.ui.shop

import android.app.AlertDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.detailsavtoapp.R
import com.example.detailsavtoapp.api.RetrofitClient
import com.example.detailsavtoapp.api.model.product.Product
import com.example.detailsavtoapp.api.model.product.ProductCreateRequest
import com.example.detailsavtoapp.api.model.product.ProductUpdateRequest
import com.example.detailsavtoapp.databinding.DialogProductFormBinding
import com.example.detailsavtoapp.databinding.FragmentShopProductsBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ShopProductsFragment : Fragment() {

    private var _binding: FragmentShopProductsBinding? = null
    private val binding get() = _binding!!

    private var myShopId: Long? = null
    private lateinit var adapter: ShopProductsAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentShopProductsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.toolbar.setNavigationOnClickListener {
            requireActivity().onBackPressedDispatcher.onBackPressed()
        }

        adapter = ShopProductsAdapter(
            onEdit = { showEditProductDialog(it) },
            onDelete = { confirmDelete(it) }
        )
        binding.recyclerProducts.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerProducts.adapter = adapter

        binding.swipeRefresh.setOnRefreshListener { loadData() }
        binding.fabAddProduct.setOnClickListener { showAddProductDialog() }

        if (savedInstanceState == null) {
            loadData()
        }
    }

    private fun loadData() {
        binding.swipeRefresh.isRefreshing = true
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val shopResponse = withContext(Dispatchers.IO) {
                    RetrofitClient.apiService.getMyShop()
                }
                if (!shopResponse.isSuccessful) {
                    Toast.makeText(
                        requireContext(),
                        "Ошибка загрузки магазина: ${shopResponse.code()}",
                        Toast.LENGTH_SHORT
                    ).show()
                    binding.swipeRefresh.isRefreshing = false
                    return@launch
                }
                val shop = shopResponse.body() ?: run {
                    binding.swipeRefresh.isRefreshing = false
                    return@launch
                }
                myShopId = shop.id

                val productsResponse = withContext(Dispatchers.IO) {
                    RetrofitClient.apiService.getProducts()
                }
                if (productsResponse.isSuccessful) {
                    val all = productsResponse.body().orEmpty()
                    val myProducts = all.filter { it.shopId == shop.id }
                    adapter.submitList(myProducts)
                    binding.tvEmpty.visibility = if (myProducts.isEmpty()) View.VISIBLE else View.GONE
                } else {
                    Toast.makeText(
                        requireContext(),
                        "Ошибка загрузки товаров: ${productsResponse.code()}",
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

    private fun showAddProductDialog() {
        val dialogBinding = DialogProductFormBinding.inflate(layoutInflater)
        dialogBinding.etTitle.setText("")
        dialogBinding.etBrand.setText("")
        dialogBinding.etModel.setText("")
        dialogBinding.etCategory.setText("")
        dialogBinding.etPrice.setText("")
        dialogBinding.etStock.setText("")
        dialogBinding.etPhotoUrl.setText("")

        AlertDialog.Builder(requireContext())
            .setTitle(R.string.shop_add_product)
            .setView(dialogBinding.root)
            .setPositiveButton(R.string.shop_product_save) { _, _ ->
                saveNewProduct(dialogBinding)
            }
            .setNegativeButton(android.R.string.cancel, null)
            .show()
    }

    private fun saveNewProduct(dialogBinding: DialogProductFormBinding) {
        val title = dialogBinding.etTitle.text.toString().trim()
        val brand = dialogBinding.etBrand.text.toString().trim()
        val model = dialogBinding.etModel.text.toString().trim()
        val category = dialogBinding.etCategory.text.toString().trim()
        val price = dialogBinding.etPrice.text.toString().toIntOrNull() ?: 0
        val stock = dialogBinding.etStock.text.toString().toIntOrNull() ?: 0
        val photoUrl = dialogBinding.etPhotoUrl.text.toString().trim().ifEmpty { "" }

        if (title.isEmpty() || brand.isEmpty() || model.isEmpty() || category.isEmpty()) {
            Toast.makeText(requireContext(), "Заполните обязательные поля", Toast.LENGTH_SHORT).show()
            return
        }

        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val request = ProductCreateRequest(
                    title = title,
                    brand = brand,
                    model = model,
                    category = category,
                    price = price,
                    stock = stock,
                    photoUrl = photoUrl
                )
                val response = withContext(Dispatchers.IO) {
                    RetrofitClient.apiService.createProduct(request)
                }
                if (response.isSuccessful) {
                    Toast.makeText(requireContext(), "Товар добавлен", Toast.LENGTH_SHORT).show()
                    loadData()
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

    private fun showEditProductDialog(product: Product) {
        val dialogBinding = DialogProductFormBinding.inflate(layoutInflater)
        dialogBinding.etTitle.setText(product.title)
        dialogBinding.etBrand.setText(product.brand)
        dialogBinding.etModel.setText(product.model)
        dialogBinding.etCategory.setText(product.category)
        dialogBinding.etPrice.setText(product.price.toString())
        dialogBinding.etStock.setText(product.stock.toString())
        dialogBinding.etPhotoUrl.setText(product.photoUrl ?: "")

        AlertDialog.Builder(requireContext())
            .setTitle(R.string.shop_product_edit)
            .setView(dialogBinding.root)
            .setPositiveButton(R.string.shop_product_save) { _, _ ->
                updateProduct(product.id, dialogBinding)
            }
            .setNegativeButton(android.R.string.cancel, null)
            .show()
    }

    private fun updateProduct(productId: Long, dialogBinding: DialogProductFormBinding) {
        val title = dialogBinding.etTitle.text.toString().trim()
        val brand = dialogBinding.etBrand.text.toString().trim()
        val model = dialogBinding.etModel.text.toString().trim()
        val category = dialogBinding.etCategory.text.toString().trim()
        val price = dialogBinding.etPrice.text.toString().toIntOrNull() ?: 0
        val stock = dialogBinding.etStock.text.toString().toIntOrNull() ?: 0
        val photoUrl = dialogBinding.etPhotoUrl.text.toString().trim().ifEmpty { "" }

        if (title.isEmpty() || brand.isEmpty() || model.isEmpty() || category.isEmpty()) {
            Toast.makeText(requireContext(), "Заполните обязательные поля", Toast.LENGTH_SHORT).show()
            return
        }

        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val request = ProductUpdateRequest(
                    title = title,
                    brand = brand,
                    model = model,
                    category = category,
                    price = price,
                    stock = stock,
                    photoUrl = photoUrl,
                    active = true
                )
                val response = withContext(Dispatchers.IO) {
                    RetrofitClient.apiService.updateProduct(productId, request)
                }
                if (response.isSuccessful) {
                    Toast.makeText(requireContext(), "Товар обновлён", Toast.LENGTH_SHORT).show()
                    loadData()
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

    private fun confirmDelete(product: Product) {
        AlertDialog.Builder(requireContext())
            .setMessage(getString(R.string.shop_product_delete_confirm, product.title))
            .setPositiveButton(android.R.string.ok) { _, _ -> deleteProduct(product.id) }
            .setNegativeButton(android.R.string.cancel, null)
            .show()
    }

    private fun deleteProduct(productId: Long) {
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val response = withContext(Dispatchers.IO) {
                    RetrofitClient.apiService.deleteProduct(productId)
                }
                if (response.isSuccessful) {
                    Toast.makeText(requireContext(), "Товар удалён", Toast.LENGTH_SHORT).show()
                    loadData()
                } else {
                    Toast.makeText(
                        requireContext(),
                        "Ошибка удаления: ${response.code()}",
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

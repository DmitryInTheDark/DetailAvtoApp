package com.example.detailsavtoapp.ui.catalog

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.detailsavtoapp.api.model.product.Product
import com.example.detailsavtoapp.databinding.ItemProductBinding

class ProductsAdapter(
    private val onAddToCart: (Product) -> Unit
) : ListAdapter<Product, ProductsAdapter.VH>(DiffCallback) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemProductBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return VH(binding, onAddToCart)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        holder.bind(getItem(position))
    }

    class VH(
        private val binding: ItemProductBinding,
        private val onAddToCart: (Product) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: Product) {
            binding.tvTitle.text = item.title
            binding.tvSubtitle.text = "${item.brand} • ${item.model} • ${item.category}"
            binding.tvPrice.text = "${item.price} ₽"
            binding.tvStock.text = "В наличии: ${item.stock}"

            binding.btnAddToCart.setOnClickListener {
                onAddToCart(item)
            }
        }
    }

    private object DiffCallback : DiffUtil.ItemCallback<Product>() {
        override fun areItemsTheSame(oldItem: Product, newItem: Product): Boolean =
            oldItem.id == newItem.id

        override fun areContentsTheSame(oldItem: Product, newItem: Product): Boolean =
            oldItem == newItem
    }
}


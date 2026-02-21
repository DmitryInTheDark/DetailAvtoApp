package com.example.detailsavtoapp.ui.user

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.detailsavtoapp.api.model.order.Order
import com.example.detailsavtoapp.databinding.ItemOrderBinding

class OrdersAdapter : ListAdapter<Order, OrdersAdapter.VH>(DiffCallback) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemOrderBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return VH(binding)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        holder.bind(getItem(position))
    }

    class VH(
        private val binding: ItemOrderBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: Order) {
            binding.tvOrderId.text = "Заказ #${item.id}"
            binding.tvOrderStatus.text = "Статус: ${item.status}"
            binding.tvOrderTotal.text = "Сумма: ${item.totalPrice} ₽"
            binding.tvOrderCreated.text = "Создан: ${item.createdAt}"
        }
    }

    private object DiffCallback : DiffUtil.ItemCallback<Order>() {
        override fun areItemsTheSame(oldItem: Order, newItem: Order): Boolean =
            oldItem.id == newItem.id

        override fun areContentsTheSame(oldItem: Order, newItem: Order): Boolean =
            oldItem == newItem
    }
}


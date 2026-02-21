package com.example.detailsavtoapp.ui.shop

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.detailsavtoapp.api.model.OrderStatus
import com.example.detailsavtoapp.api.model.order.Order
import com.example.detailsavtoapp.databinding.ItemShopOrderBinding

class ShopOrdersAdapter(
    private val onStatusUpdate: (Order, OrderStatus) -> Unit
) : ListAdapter<Order, ShopOrdersAdapter.VH>(DiffCallback) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemShopOrderBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return VH(binding, onStatusUpdate)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        holder.bind(getItem(position))
    }

    class VH(
        private val binding: ItemShopOrderBinding,
        private val onStatusUpdate: (Order, OrderStatus) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(order: Order) {
            binding.tvOrderId.text = "Заказ #${order.id}"
            binding.tvOrderContact.text = "${order.contactName} • ${order.contactPhone}"
            binding.tvOrderStatus.text = "Статус: ${order.status}"
            binding.tvOrderTotal.text = "Сумма: ${order.totalPrice} ₽"
            binding.tvOrderCreated.text = "Создан: ${order.createdAt}"

            binding.layoutStatusActions.visibility = View.VISIBLE
            binding.btnConfirm.visibility = View.GONE
            binding.btnComplete.visibility = View.GONE
            binding.btnCancelOrder.visibility = View.GONE

            when (order.status) {
                OrderStatus.NEW -> {
                    binding.btnConfirm.visibility = View.VISIBLE
                    binding.btnCancelOrder.visibility = View.VISIBLE
                    binding.btnConfirm.setOnClickListener { onStatusUpdate(order, OrderStatus.CONFIRMED) }
                    binding.btnComplete.setOnClickListener { }
                    binding.btnCancelOrder.setOnClickListener { onStatusUpdate(order, OrderStatus.CANCELLED) }
                }
                OrderStatus.CONFIRMED -> {
                    binding.btnComplete.visibility = View.VISIBLE
                    binding.btnCancelOrder.visibility = View.VISIBLE
                    binding.btnConfirm.setOnClickListener { }
                    binding.btnComplete.setOnClickListener { onStatusUpdate(order, OrderStatus.COMPLETED) }
                    binding.btnCancelOrder.setOnClickListener { onStatusUpdate(order, OrderStatus.CANCELLED) }
                }
                OrderStatus.COMPLETED, OrderStatus.CANCELLED -> {
                    binding.layoutStatusActions.visibility = View.GONE
                }
            }
        }
    }

    private object DiffCallback : DiffUtil.ItemCallback<Order>() {
        override fun areItemsTheSame(oldItem: Order, newItem: Order): Boolean =
            oldItem.id == newItem.id

        override fun areContentsTheSame(oldItem: Order, newItem: Order): Boolean =
            oldItem == newItem
    }
}

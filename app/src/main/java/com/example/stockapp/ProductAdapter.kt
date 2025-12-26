package com.example.stockapp

import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import android.view.animation.AnimationUtils
import androidx.recyclerview.widget.RecyclerView
import com.example.stockapp.databinding.ItemProductBinding

class ProductAdapter(
    private var productList: List<Product>,
    private val onEditClick: (Product) -> Unit
) : RecyclerView.Adapter<ProductAdapter.ProductViewHolder>() {

    class ProductViewHolder(val binding: ItemProductBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProductViewHolder {
        val binding = ItemProductBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ProductViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ProductViewHolder, position: Int) {
        val product = productList[position]
        holder.binding.tvName.text = product.name
        holder.binding.tvQuantity.text = "Stock: ${product.quantity}"

        // Low Stock Logic
        if (product.quantity < 5) {
            holder.binding.tvQuantity.setTextColor(Color.RED)
            holder.binding.tvQuantity.text = "Stock: ${product.quantity} (Faible)"
        } else {
            // Reset to default (e.g., darker gray or secondary text color)
            holder.binding.tvQuantity.setTextColor(Color.parseColor("#757575")) 
        }

        holder.binding.btnEdit.setOnClickListener { onEditClick(product) }
    }

    override fun getItemCount(): Int {
        return productList.size
    }

    fun updateList(newList: List<Product>) {
        productList = newList
        notifyDataSetChanged()
    }
    
    fun getItemAt(position: Int): Product {
        return productList[position]
    }
}

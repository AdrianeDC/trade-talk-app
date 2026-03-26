package com.example.showcaseapp.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.showcaseapp.R
import com.example.showcaseapp.data.Product

class TradeItemPickerAdapter(
    private val products: List<Product>,
    private val onItemSelected: (Product) -> Unit
) : RecyclerView.Adapter<TradeItemPickerAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val image: ImageView = view.findViewById(R.id.productImage)
        val title: TextView  = view.findViewById(R.id.productTitle)
        val price: TextView  = view.findViewById(R.id.productPrice)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_search_product, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val product = holder.run { products[position] }

        holder.title.text = product.title
        // ✅ Only sell+available items should reach this adapter — but guard just in case
        holder.price.text = if (product.isForSale()) {
            "₱${"%.2f".format(product.price)}"
        } else {
            "Not for sale"
        }

        Glide.with(holder.itemView.context)
            .load(product.image_url)
            .centerCrop()
            .placeholder(R.drawable.ic_placeholder)
            .into(holder.image)

        holder.itemView.setOnClickListener { onItemSelected(product) }
    }

    override fun getItemCount() = products.size
}
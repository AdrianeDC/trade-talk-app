package com.example.showcaseapp.adapter

import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.showcaseapp.R
import com.example.showcaseapp.data.Product
import com.example.showcaseapp.ui.ProductDetailActivity

class SearchProductAdapter(private val products: List<Product>) :
    RecyclerView.Adapter<SearchProductAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val productImage: ImageView = view.findViewById(R.id.productImage)
        val productTitle: TextView = view.findViewById(R.id.productTitle)
        val productPrice: TextView = view.findViewById(R.id.productPrice)
        val productSeller: TextView = view.findViewById(R.id.productSeller)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_search_product, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val product = products[position]

        holder.productTitle.text = product.title
        holder.productPrice.text = if (product.isForSale()) {
            "₱${String.format("%.2f", product.price)}"
        } else {
            "Showcase"
        }
        holder.productSeller.text = "@${product.username ?: "unknown"}"

        Glide.with(holder.itemView.context)
            .load(product.image_url)
            .centerCrop()
            .placeholder(R.drawable.ic_placeholder)
            .into(holder.productImage)

        holder.itemView.setOnClickListener {
            openProductDetail(holder.itemView.context, product)
        }
    }

    override fun getItemCount() = products.size
}

class ProfileProductAdapter(private val products: List<Product>) :
    RecyclerView.Adapter<ProfileProductAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val productImage: ImageView = view.findViewById(R.id.productImage)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_profile_product, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val product = products[position]

        Glide.with(holder.itemView.context)
            .load(product.image_url)
            .centerCrop()
            .placeholder(R.drawable.ic_placeholder)
            .into(holder.productImage)

        holder.itemView.setOnClickListener {
            openProductDetail(holder.itemView.context, product)
        }
    }

    override fun getItemCount() = products.size
}

private fun openProductDetail(context: Context, product: Product) {
    val intent = Intent(context, ProductDetailActivity::class.java).apply {
        putExtra(ProductDetailActivity.EXTRA_PRODUCT_ID, product.listing_id)
        putExtra(ProductDetailActivity.EXTRA_PRODUCT_TITLE, product.title)
        putExtra(ProductDetailActivity.EXTRA_PRODUCT_DESC, product.description ?: "")
        putExtra(ProductDetailActivity.EXTRA_PRODUCT_PRICE, product.price)
        putExtra(ProductDetailActivity.EXTRA_PRODUCT_CATEGORY, product.category_name ?: "")
        putExtra(ProductDetailActivity.EXTRA_PRODUCT_IMAGE, product.image_url ?: "")
        putExtra(
            ProductDetailActivity.EXTRA_PRODUCT_SELLER,
            product.full_name ?: product.username ?: "Unknown"
        )
        putExtra(ProductDetailActivity.EXTRA_PRODUCT_FOR_SALE, product.isForSale())
        putExtra(ProductDetailActivity.EXTRA_PRODUCT_SELLER_ID, product.user_id)
        putExtra(ProductDetailActivity.EXTRA_PRODUCT_PURPOSE, product.purpose ?: "sell")
        putExtra(ProductDetailActivity.EXTRA_PRODUCT_AVAILABILITY, product.availability ?: "available")
        putExtra(ProductDetailActivity.EXTRA_PRODUCT_LOCATION, product.location_name ?: "")
        putExtra(ProductDetailActivity.EXTRA_PRODUCT_STOCK, product.stock ?: 0)
        putExtra(ProductDetailActivity.EXTRA_PRODUCT_SELLER_PIC, product.profile_picture_url ?: "")
    }
    context.startActivity(intent)
}
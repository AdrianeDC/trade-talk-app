package com.example.showcaseapp

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.showcaseapp.data.Product
import com.example.showcaseapp.ui.ProductDetailActivity

// Used in MainActivity and DiscoverActivity for search results grid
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

        // ✅ Showcase items have no price — show "Showcase" label instead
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

// Used in ProfileActivity for the Instagram-style grid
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

// ✅ Shared helper to open ProductDetailActivity — updated for new schema
private fun openProductDetail(context: Context, product: Product) {
    val intent = android.content.Intent(context, ProductDetailActivity::class.java).apply {
        putExtra(ProductDetailActivity.EXTRA_PRODUCT_ID, product.listing_id)          // ✅ was product_id
        putExtra(ProductDetailActivity.EXTRA_PRODUCT_TITLE, product.title)
        putExtra(ProductDetailActivity.EXTRA_PRODUCT_DESC, product.description ?: "")
        putExtra(ProductDetailActivity.EXTRA_PRODUCT_PRICE, product.price)
        putExtra(ProductDetailActivity.EXTRA_PRODUCT_CATEGORY, product.category_name ?: "") // ✅ was category
        putExtra(ProductDetailActivity.EXTRA_PRODUCT_IMAGE, product.image_url ?: "")
        putExtra(
            ProductDetailActivity.EXTRA_PRODUCT_SELLER,
            product.full_name ?: product.username ?: "Unknown"
        )
        putExtra(ProductDetailActivity.EXTRA_PRODUCT_FOR_SALE, product.isForSale())    // ✅ was is_for_sale field
        putExtra(ProductDetailActivity.EXTRA_PRODUCT_SELLER_ID, product.user_id)
        putExtra(ProductDetailActivity.EXTRA_PRODUCT_PURPOSE, product.purpose)         // ✅ new
        putExtra(ProductDetailActivity.EXTRA_PRODUCT_AVAILABILITY, product.availability) // ✅ new
        putExtra(ProductDetailActivity.EXTRA_PRODUCT_LOCATION, product.location_name ?: "") // ✅ new
    }
    context.startActivity(intent)
}
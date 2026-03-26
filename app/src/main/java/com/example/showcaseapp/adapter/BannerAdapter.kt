package com.example.showcaseapp.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.showcaseapp.R
import com.example.showcaseapp.data.Product

class BannerAdapter(
    private val context: Context,
    private val products: List<Product>,
    private val onClick: (Product) -> Unit
) : RecyclerView.Adapter<BannerAdapter.BannerViewHolder>() {

    class BannerViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val image: ImageView = view.findViewById(R.id.bannerImage)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BannerViewHolder {
        val view = LayoutInflater.from(context).inflate(R.layout.item_banner, parent, false)
        return BannerViewHolder(view)
    }

    override fun onBindViewHolder(holder: BannerViewHolder, position: Int) {
        val product = products[position]
        Glide.with(context)
            .load(product.image_url)
            .centerCrop()
            .placeholder(R.drawable.featured)
            .into(holder.image)
        // ✅ Only approved, available sell listings are passed to banner from HomeViewModel
        holder.itemView.setOnClickListener { onClick(product) }
    }

    override fun getItemCount() = products.size
}
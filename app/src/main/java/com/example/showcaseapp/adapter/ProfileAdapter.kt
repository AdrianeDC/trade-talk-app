package com.example.showcaseapp.adapter

import android.content.Context
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import android.widget.ImageView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.showcaseapp.R
import com.example.showcaseapp.data.Category
import com.example.showcaseapp.data.Product
import com.example.showcaseapp.data.RetrofitClient
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.button.MaterialButton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MultipartBody

class ProfileGridAdapter(
    private val items: MutableList<Product>
) : RecyclerView.Adapter<ProfileGridAdapter.VH>() {

    class VH(v: View) : RecyclerView.ViewHolder(v) {
        val img: ImageView   = v.findViewById(R.id.img)
        val badge: TextView  = v.findViewById(R.id.badge)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val v = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_profile_grid, parent, false)
        return VH(v)
    }

    override fun getItemCount(): Int = items.size

    override fun onBindViewHolder(holder: VH, position: Int) {
        val p       = items[position]
        val context = holder.itemView.context

        holder.badge.apply {
            when {
                p.purpose == "showcase"      -> { text = "Showcase"; visibility = View.VISIBLE }
                p.availability == "sold"     -> { text = "Sold";     visibility = View.VISIBLE }
                p.availability == "traded"   -> { text = "Traded";   visibility = View.VISIBLE }
                p.availability == "archived" -> { text = "Archived"; visibility = View.VISIBLE }
                p.isForSale()                -> { text = "For Sale"; visibility = View.VISIBLE }
                else                         -> visibility = View.GONE
            }
        }

        val url = p.image_url
        if (!url.isNullOrEmpty() && url.startsWith("http")) {
            Glide.with(context).load(url)
                .placeholder(R.drawable.ic_placeholder)
                .error(R.drawable.ic_placeholder)
                .into(holder.img)
        } else {
            holder.img.setImageResource(R.drawable.ic_placeholder)
        }

        holder.itemView.setOnClickListener {
            // ✅ Fetch categories before opening the sheet
            CoroutineScope(Dispatchers.IO).launch {
                val categories: List<Category> = try {
                    val resp = RetrofitClient.instance.getCategories()
                    if (resp.isSuccessful) resp.body()?.categories ?: emptyList()
                    else emptyList()
                } catch (e: Exception) { emptyList() }

                withContext(Dispatchers.Main) {
                    showEditBottomSheet(context, p, position, categories)
                }
            }
        }
    }

    private fun updateListingAPI(
        context: Context,
        product: Product,
        position: Int,
        title: String,
        description: String,
        price: Double,
        stock: Int,
        categoryId: Int,       // ✅ now a real param, not hardcoded
        purpose: String,
        availability: String
    ) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val prefs = context.getSharedPreferences("app_prefs", android.content.Context.MODE_PRIVATE)
                val userId = prefs.getInt("user_id", 0)
                val builder = MultipartBody.Builder().setType(MultipartBody.FORM)
                builder.addFormDataPart("listing_id",   product.listing_id.toString())
                builder.addFormDataPart("user_id",      userId.toString()) // ✅ required for ownership check
                builder.addFormDataPart("title",        title)
                builder.addFormDataPart("description",  description)
                builder.addFormDataPart("price",        price.toString())
                builder.addFormDataPart("stock",        stock.toString())
                builder.addFormDataPart("category_id",  categoryId.toString()) // ✅ from spinner
                builder.addFormDataPart("purpose",      purpose)
                builder.addFormDataPart("availability", availability)

                val response = RetrofitClient.instance.updateListingMultipart(builder.build())

                withContext(Dispatchers.Main) {
                    if (response.isSuccessful && response.body()?.success == true) {
                        val updated = product.copy(
                            title        = title,
                            description  = description,
                            price        = price,
                            stock        = stock,
                            category_id  = categoryId,
                            purpose      = purpose,
                            availability = availability
                        )
                        items[position] = updated
                        notifyItemChanged(position)
                        Toast.makeText(context, "Updated!", Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(context, "Update failed (${response.code()})", Toast.LENGTH_LONG).show()
                        Log.e("ProfileGridAdapter", "Update failed: ${response.errorBody()?.string()}")
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_LONG).show()
                }
                Log.e("ProfileGridAdapter", "Update error", e)
            }
        }
    }

    private fun showEditBottomSheet(
        context: Context,
        product: Product,
        position: Int,
        categories: List<Category>   // ✅ passed in
    ) {
        val dialog = BottomSheetDialog(context)
        val view   = LayoutInflater.from(context)
            .inflate(R.layout.bottom_sheet_edit_product, null)
        dialog.setContentView(view)

        val btnClose        = view.findViewById<TextView>(R.id.btnClose)
        val imgPreview      = view.findViewById<ImageView>(R.id.imgPreview)
        val editTitle       = view.findViewById<EditText>(R.id.editTitle)
        val editDescription = view.findViewById<EditText>(R.id.editDescription)
        val editPrice       = view.findViewById<EditText>(R.id.editPrice)
        val editStock       = view.findViewById<EditText>(R.id.editStock)
        val spinnerCategory = view.findViewById<Spinner>(R.id.spinnerCategory)  // ✅ new
        val spinnerPurpose  = view.findViewById<Spinner>(R.id.spinnerPurpose)
        val spinnerAvail    = view.findViewById<Spinner>(R.id.spinnerAvailability)
        val priceLayout     = view.findViewById<LinearLayout>(R.id.priceLayout)
        val stockLayout     = view.findViewById<LinearLayout>(R.id.stockLayout)
        val btnSave         = view.findViewById<MaterialButton>(R.id.btnSave)
        val btnMarkSold     = view.findViewById<MaterialButton>(R.id.btnMarkSold)
        val btnDelete       = view.findViewById<MaterialButton>(R.id.btnDelete)

        // ✅ Category spinner
        val categoryNames = categories.map { it.category_name }
        spinnerCategory.adapter = ArrayAdapter(
            context, android.R.layout.simple_spinner_item, categoryNames
        ).also { it.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item) }
        // Pre-select the listing's current category
        val currentCatIndex = categories.indexOfFirst { it.category_id == product.category_id }
        if (currentCatIndex >= 0) spinnerCategory.setSelection(currentCatIndex)

        // Purpose spinner
        val purposeOptions = arrayOf("sell", "showcase")
        spinnerPurpose.adapter = ArrayAdapter(
            context, android.R.layout.simple_spinner_item, purposeOptions
        ).also { it.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item) }
        spinnerPurpose.setSelection(
            purposeOptions.indexOf(product.purpose ?: "sell").coerceAtLeast(0)
        )

        // Availability spinner
        val availOptions = arrayOf("available", "sold", "traded", "archived")
        spinnerAvail.adapter = ArrayAdapter(
            context, android.R.layout.simple_spinner_item, availOptions
        ).also { it.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item) }
        spinnerAvail.setSelection(
            availOptions.indexOf(product.availability ?: "available").coerceAtLeast(0)
        )

        // Show/hide price + stock
        fun applyPurposeVisibility(purpose: String) {
            val isSell = purpose == "sell"
            priceLayout.visibility = if (isSell) View.VISIBLE else View.GONE
            stockLayout.visibility = if (isSell) View.VISIBLE else View.GONE
            if (!isSell) { editPrice.setText("0"); editStock.setText("0") }
        }
        // ✅ Apply visibility before prefill but no listener yet
        applyPurposeVisibility(product.purpose ?: "sell")

        // Prefill BEFORE attaching listener so initial setSelection doesn't wipe values
        val url = product.image_url
        if (!url.isNullOrEmpty() && url.startsWith("http")) {
            Glide.with(context).load(url).placeholder(R.drawable.ic_placeholder).into(imgPreview)
        } else {
            imgPreview.setImageResource(R.drawable.ic_placeholder)
        }
        editTitle.setText(product.title)
        editDescription.setText(product.description ?: "")
        editPrice.setText(if (product.purpose == "showcase") "0" else product.price.toString())
        editStock.setText((product.stock ?: 0).toString())

        // ✅ Attach listener AFTER prefill — won't wipe price/stock on open
        spinnerPurpose.onItemSelectedListener =
            object : android.widget.AdapterView.OnItemSelectedListener {
                override fun onItemSelected(
                    parent: android.widget.AdapterView<*>?, v: View?, pos: Int, id: Long
                ) { applyPurposeVisibility(purposeOptions[pos]) }
                override fun onNothingSelected(parent: android.widget.AdapterView<*>?) {}
            }

        btnClose.setOnClickListener { dialog.dismiss() }

        btnMarkSold.setOnClickListener {
            spinnerAvail.setSelection(availOptions.indexOf("sold"))
            Toast.makeText(context, "Set to Sold — tap Save to confirm", Toast.LENGTH_SHORT).show()
        }

        btnSave.setOnClickListener {
            val newTitle    = editTitle.text.toString().trim()
            val newDesc     = editDescription.text.toString().trim()
            val newPurpose  = purposeOptions[spinnerPurpose.selectedItemPosition]
            val newAvail    = availOptions[spinnerAvail.selectedItemPosition]
            val newCatId    = categories.getOrNull(spinnerCategory.selectedItemPosition)
                ?.category_id ?: (product.category_id ?: 1)
            val newPrice    = if (newPurpose == "showcase") 0.0
            else editPrice.text.toString().trim().toDoubleOrNull() ?: 0.0
            val newStock    = if (newPurpose == "showcase") 0
            else editStock.text.toString().trim().toIntOrNull() ?: 0

            if (newTitle.isEmpty()) {
                Toast.makeText(context, "Title cannot be empty", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (newPurpose == "sell" && newPrice <= 0) {
                Toast.makeText(context, "Please enter a valid price", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (newPurpose == "sell" && newStock < 1) {
                Toast.makeText(context, "Stock must be at least 1", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            updateListingAPI(
                context, product, position,
                newTitle, newDesc, newPrice, newStock, newCatId, newPurpose, newAvail
            )
            dialog.dismiss()
        }

        btnDelete.setOnClickListener {
            Toast.makeText(context, "Delete coming soon", Toast.LENGTH_SHORT).show()
        }

        dialog.show()
    }

    fun setData(newItems: List<Product>) {
        items.clear()
        items.addAll(newItems)
        notifyDataSetChanged()
    }
}
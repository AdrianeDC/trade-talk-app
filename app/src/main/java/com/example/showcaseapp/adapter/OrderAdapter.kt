package com.example.showcaseapp.adapter

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.showcaseapp.R
import com.example.showcaseapp.data.Order

class OrderAdapter(
    private val orders: MutableList<Order>,
    private val isBuying: Boolean,
    private val onConfirmReceived: (Order) -> Unit,
    private val onMarkShipped: (Order) -> Unit,
    private val onAccept: (Order) -> Unit = {},
    private val onDecline: (Order) -> Unit = {},
    private val onPlaceOrder: (Order) -> Unit = {}
) : RecyclerView.Adapter<OrderAdapter.OrderViewHolder>() {

    private var lastConfirmedOrder: Order? = null

    fun getLastConfirmedOrder(): Order? = lastConfirmedOrder
    fun isBuyingMode(): Boolean = isBuying

    fun setData(newOrders: List<Order>) {
        orders.clear()
        orders.addAll(newOrders)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): OrderViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_order, parent, false)
        return OrderViewHolder(view)
    }

    override fun getItemCount() = orders.size

    override fun onBindViewHolder(holder: OrderViewHolder, position: Int) {
        holder.bind(orders[position])
    }

    inner class OrderViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val imgProduct:          ImageView    = itemView.findViewById(R.id.imgProduct)
        private val tvTitle:             TextView     = itemView.findViewById(R.id.tvTitle)
        private val tvPrice:             TextView     = itemView.findViewById(R.id.tvPrice)
        private val tvOtherParty:        TextView     = itemView.findViewById(R.id.tvOtherParty)
        private val tvStatus:            TextView     = itemView.findViewById(R.id.tvStatus)
        private val tvDate:              TextView     = itemView.findViewById(R.id.tvDate)
        private val tvAddress:           TextView     = itemView.findViewById(R.id.tvAddress)
        private val btnConfirm:          Button       = itemView.findViewById(R.id.btnConfirmReceived)
        private val btnPlaceOrder:       Button       = itemView.findViewById(R.id.btnPlaceOrder)
        private val layoutAcceptDecline: LinearLayout = itemView.findViewById(R.id.layoutAcceptDecline)
        private val btnAccept:           Button       = itemView.findViewById(R.id.btnAccept)
        private val btnDecline:          Button       = itemView.findViewById(R.id.btnDecline)
        private val btnShip:             Button       = itemView.findViewById(R.id.btnShip)
        private val dot1:                View         = itemView.findViewById(R.id.dot1)
        private val dot2:                View         = itemView.findViewById(R.id.dot2)
        private val dot3:                View         = itemView.findViewById(R.id.dot3)
        private val line1:               View         = itemView.findViewById(R.id.line1)
        private val line2:               View         = itemView.findViewById(R.id.line2)

        fun bind(order: Order) {
            tvTitle.text   = order.title ?: ""
            tvPrice.text   = "₱${order.price ?: 0.0}"
            tvDate.text    = order.created_at?.take(10) ?: ""
            tvAddress.text = ""

            tvOtherParty.text = if (isBuying) {
                "Seller: ${order.seller_name ?: order.other_party_username ?: ""}"
            } else {
                "Buyer: ${order.buyer_name ?: order.other_party_username ?: ""}"
            }

            val statusStr = (order.status ?: order.order_status ?: order.request_status ?: "")
                .trim().lowercase()

            android.util.Log.d("OrderAdapter", "title=${order.title} status=$statusStr isBuying=$isBuying")

            val (statusLabel, statusColor) = when (statusStr) {
                "pending"      -> Pair("Pending",      R.color.gray_text)
                "placed"       -> Pair("Placed",       R.color.gray_text)
                "accepted"     -> Pair("Accepted",     R.color.mint_dark)
                "order_placed" -> Pair("Order Placed", R.color.mint_dark)
                "shipped"      -> Pair("Shipped",      R.color.mint_dark)
                "completed"    -> Pair("Completed",    R.color.black)
                "declined"     -> Pair("Declined",     android.R.color.holo_red_dark)
                else           -> Pair(
                    statusStr.replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() },
                    R.color.gray_text
                )
            }

            tvStatus.text = statusLabel
            tvStatus.setTextColor(ContextCompat.getColor(itemView.context, statusColor))

            Glide.with(itemView.context)
                .load(order.image_url)
                .placeholder(R.drawable.ic_placeholder)
                .centerCrop()
                .into(imgProduct)

            // Reset all buttons
            btnConfirm.visibility          = View.GONE
            btnPlaceOrder.visibility       = View.GONE
            layoutAcceptDecline.visibility = View.GONE
            btnShip.visibility             = View.GONE

            if (isBuying) {
                when (statusStr) {
                    "accepted" -> {
                        btnPlaceOrder.visibility = View.VISIBLE
                        btnPlaceOrder.setOnClickListener { onPlaceOrder(order) }
                    }
                    "order_placed" -> {
                        // Waiting for seller to ship — no button needed
                    }
                    "shipped" -> {
                        btnConfirm.visibility = View.VISIBLE
                        btnConfirm.setOnClickListener {
                            lastConfirmedOrder = order
                            onConfirmReceived(order)
                        }
                    }
                }
            } else {
                when (statusStr) {
                    "pending", "placed" -> {
                        layoutAcceptDecline.visibility = View.VISIBLE
                        btnAccept.setOnClickListener { onAccept(order) }
                        btnDecline.setOnClickListener { onDecline(order) }
                    }
                    "accepted" -> {
                        // Accepted but buyer hasn't placed order yet — wait
                    }
                    "order_placed" -> {
                        btnShip.visibility = View.VISIBLE
                        btnShip.setOnClickListener { onMarkShipped(order) }
                    }
                }
            }

            updateStepper(statusStr)
        }

        private fun updateStepper(status: String) {
            val activeDot         = R.drawable.stepper_dot_active
            val inactiveDot       = R.drawable.stepper_dot_inactive
            val activeLineColor   = Color.parseColor("#9FE3DA")
            val inactiveLineColor = Color.parseColor("#D0D0D0")

            when (status) {
                "pending", "placed", "accepted" -> {
                    dot1.setBackgroundResource(activeDot)
                    dot2.setBackgroundResource(inactiveDot)
                    dot3.setBackgroundResource(inactiveDot)
                    line1.setBackgroundColor(inactiveLineColor)
                    line2.setBackgroundColor(inactiveLineColor)
                }
                "order_placed" -> {
                    dot1.setBackgroundResource(activeDot)
                    dot2.setBackgroundResource(inactiveDot)
                    dot3.setBackgroundResource(inactiveDot)
                    line1.setBackgroundColor(inactiveLineColor)
                    line2.setBackgroundColor(inactiveLineColor)
                }
                "shipped" -> {
                    dot1.setBackgroundResource(activeDot)
                    dot2.setBackgroundResource(activeDot)
                    dot3.setBackgroundResource(inactiveDot)
                    line1.setBackgroundColor(activeLineColor)
                    line2.setBackgroundColor(inactiveLineColor)
                }
                "completed" -> {
                    dot1.setBackgroundResource(activeDot)
                    dot2.setBackgroundResource(activeDot)
                    dot3.setBackgroundResource(activeDot)
                    line1.setBackgroundColor(activeLineColor)
                    line2.setBackgroundColor(activeLineColor)
                }
                else -> {
                    dot1.setBackgroundResource(inactiveDot)
                    dot2.setBackgroundResource(inactiveDot)
                    dot3.setBackgroundResource(inactiveDot)
                    line1.setBackgroundColor(inactiveLineColor)
                    line2.setBackgroundColor(inactiveLineColor)
                }
            }
        }
    }
}
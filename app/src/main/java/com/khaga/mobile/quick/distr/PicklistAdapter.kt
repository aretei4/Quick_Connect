package com.khaga.mobile.quick.distr

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.khaga.mobile.quick.R
import com.khaga.mobile.quick.api.PicklistItem
import com.khaga.mobile.quick.databinding.ItemPicklistBinding
import com.khaga.mobile.quick.databinding.RowPicklistHeaderBinding

class PicklistAdapter(
    private var items: List<PicklistItem>,
    private val onItemClick: (PicklistItem) -> Unit,
    private val onDirectionClick: (PicklistItem) -> Unit,
    private val onAcceptClick: (PicklistItem) -> Unit = {}
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    companion object {
        private const val TYPE_HEADER = 0
        private const val TYPE_ITEM   = 1
    }

    inner class HeaderViewHolder(val binding: RowPicklistHeaderBinding) :
        RecyclerView.ViewHolder(binding.root)

    inner class ItemViewHolder(val binding: ItemPicklistBinding) :
        RecyclerView.ViewHolder(binding.root)

    fun updateList(newList: List<PicklistItem>) {
        items = newList
        notifyDataSetChanged()
    }

    override fun getItemViewType(position: Int) = if (position == 0) TYPE_HEADER else TYPE_ITEM

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return if (viewType == TYPE_HEADER) {
            HeaderViewHolder(
                RowPicklistHeaderBinding.inflate(LayoutInflater.from(parent.context), parent, false)
            )
        } else {
            ItemViewHolder(
                ItemPicklistBinding.inflate(LayoutInflater.from(parent.context), parent, false)
            )
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        if (holder !is ItemViewHolder) return
        val item = items[position - 1]   // position 0 = header
        with(holder.binding) {
            txtCustDesc.text   = item.custDesc
            txtNetValue.text   = "₹${item.netValue}"
            chipDireId.text    = if (item.direId > 0) "DIR-${item.direId}" else ""
            chipInvoiceNo.text = if (item.invoiceNo.isNotBlank()) "INV-${item.invoiceNo}" else ""

            val isPending   = item.assignStatus == 0
            val isNewAssign = item.assignStatus == 9
            when (item.assignStatus) {
                2 -> {  // DELIVERED
                    txtStatus.text = "Delivered"
                    txtStatus.setBackgroundResource(R.drawable.bg_badge_delivered)
                    txtStatus.setTextColor(Color.parseColor("#15803D"))
                    viewDot.backgroundTintList =
                        ContextCompat.getColorStateList(root.context, android.R.color.holo_green_dark)
                }
                1 -> {  // NON-DELIVERED / FAILED
                    txtStatus.text = "Non-Delivered"
                    txtStatus.setBackgroundResource(R.drawable.bg_chip_orange)
                    txtStatus.setTextColor(Color.parseColor("#B45309"))
                    viewDot.backgroundTintList =
                        ContextCompat.getColorStateList(root.context, android.R.color.holo_orange_dark)
                }
                9 -> {  // NEW ASSIGNMENT — pending acceptance
                    txtStatus.text = "New"
                    txtStatus.setBackgroundResource(R.drawable.bg_badge_blue)
                    txtStatus.setTextColor(Color.parseColor("#1E3A8A"))
                    viewDot.backgroundTintList =
                        ContextCompat.getColorStateList(root.context, android.R.color.holo_blue_dark)
                }
                else -> {  // PENDING (0)
                    txtStatus.text = "Pending"
                    txtStatus.setBackgroundResource(R.drawable.bg_badge_pending)
                    txtStatus.setTextColor(Color.parseColor("#B45309"))
                    viewDot.backgroundTintList =
                        ContextCompat.getColorStateList(root.context, android.R.color.holo_orange_light)
                }
            }

            // Status 9: show Accept button, hide direction; else show direction
            if (isNewAssign) {
                btnDirection.visibility = View.GONE
                btnAccept.visibility    = View.VISIBLE
                btnAccept.setOnClickListener { onAcceptClick(item) }
            } else {
                btnDirection.visibility = View.VISIBLE
                btnAccept.visibility    = View.GONE
                btnDirection.setOnClickListener { onDirectionClick(item) }
            }

            // Only status 0 (pending) rows open delivery details on tap
            root.isClickable = isPending
            root.isFocusable = isPending
            root.alpha       = if (isPending || isNewAssign) 1.0f else 0.72f
            root.setOnClickListener(if (isPending) View.OnClickListener { onItemClick(item) } else null)
        }
    }

    override fun getItemCount() = items.size + 1   // +1 for header
}

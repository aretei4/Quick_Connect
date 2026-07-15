package com.khaga.mobile.quick.distr

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.khaga.mobile.quick.api.PicklistItem
import com.khaga.mobile.quick.databinding.ItemAssignmentBinding

class AssignmentAdapter : RecyclerView.Adapter<AssignmentAdapter.ViewHolder>() {

    private var items: List<PicklistItem> = emptyList()

    inner class ViewHolder(val binding: ItemAssignmentBinding) :
        RecyclerView.ViewHolder(binding.root)

    fun updateList(newItems: List<PicklistItem>) {
        items = newItems
        notifyDataSetChanged()
    }

    fun getAllIds(): List<Long> = items.map { it.direId }

    override fun getItemCount() = items.size

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        ViewHolder(
            ItemAssignmentBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        )

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]
        with(holder.binding) {
            tvCustName.text = item.custDesc
            chipDir.text    = if (item.direId > 0) "DIR-${item.direId}" else ""
            chipInv.text    = if (item.invoiceNo.isNotBlank()) "INV-${item.invoiceNo}" else ""
            tvNetValue.text = "₹${item.netValue.toLong()}"
        }
    }
}

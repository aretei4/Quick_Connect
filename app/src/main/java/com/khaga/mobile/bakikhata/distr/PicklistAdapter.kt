package com.khaga.mobile.bakikhata.distr
// PicklistAdapter.kt

// PicklistAdapter.kt


import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.khaga.mobile.bakikhata.api.PicklistItem
import com.khaga.mobile.bakikhata.databinding.ItemPicklistBinding
import com.khaga.mobile.bakikhata.databinding.RowPicklistHeaderBinding


class PicklistAdapter(
    private var items: List<PicklistItem>,
    private val onItemClick: (PicklistItem) -> Unit
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    companion object {
        private const val TYPE_HEADER = 0
        private const val TYPE_ITEM = 1
    }

    inner class HeaderViewHolder(val binding: RowPicklistHeaderBinding) :
        RecyclerView.ViewHolder(binding.root)

    inner class ItemViewHolder(val binding: ItemPicklistBinding) :
        RecyclerView.ViewHolder(binding.root)

    fun updateList(newList: List<PicklistItem>) {
        items = newList
        notifyDataSetChanged()
    }

    override fun getItemViewType(position: Int): Int {
        return if (position == 0) TYPE_HEADER else TYPE_ITEM
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return if (viewType == TYPE_HEADER) {
            val binding = RowPicklistHeaderBinding.inflate(
                LayoutInflater.from(parent.context), parent, false
            )
            HeaderViewHolder(binding)
        } else {
            val binding = ItemPicklistBinding.inflate(
                LayoutInflater.from(parent.context), parent, false
            )
            ItemViewHolder(binding)
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        if (holder is ItemViewHolder) {
            val item = items[position - 1] // because position 0 = header
            with(holder.binding) {
                txtPicklistNo.text = item.picklistNo
                txtCustDesc.text = item.custDesc
                txtNetValue.text = "₹${item.netValue}"
                root.setOnClickListener { onItemClick(item) }
            }
        }
    }

    override fun getItemCount() = items.size + 1 // +1 for header
}

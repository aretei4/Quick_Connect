package com.khaga.mobile.quick.distr

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.khaga.mobile.quick.api.PicklistItem
import com.khaga.mobile.quick.databinding.ItemPicklistBinding
import com.khaga.mobile.quick.databinding.RowPicklistHeaderBinding

class PicklistAdapter(
    private var items: List<PicklistItem>,
    private val onItemClick: (PicklistItem) -> Unit,
    private val onDirectionClick: (PicklistItem) -> Unit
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
        if (holder is ItemViewHolder) {
            val item = items[position - 1]   // position 0 = header
            with(holder.binding) {
                txtPicklistNo.text = item.picklistNo
                txtCustDesc.text   = item.custDesc
                txtNetValue.text   = "₹${item.netValue}"

                // Whole row → open delivery details
                root.setOnClickListener { onItemClick(item) }

                // Direction button → open Direction/Maps fragment
                btnDirection.setOnClickListener { onDirectionClick(item) }
            }
        }
    }

    override fun getItemCount() = items.size + 1   // +1 for header
}

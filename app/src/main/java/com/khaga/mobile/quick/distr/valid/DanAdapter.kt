package com.khaga.mobile.quick.distr.valid

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.khaga.mobile.quick.databinding.ItemDanCardBinding
import com.khaga.mobile.quick.distr.valid.model.DanItem

class DanAdapter(private val onClick: (DanItem) -> Unit) :
    RecyclerView.Adapter<DanAdapter.VH>() {

    private var items: List<DanItem> = emptyList()

    fun submitList(list: List<DanItem>) {
        items = list
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH =
        VH(ItemDanCardBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun getItemCount() = items.size

    override fun onBindViewHolder(holder: VH, position: Int) = holder.bind(items[position])

    inner class VH(private val b: ItemDanCardBinding) : RecyclerView.ViewHolder(b.root) {
        fun bind(item: DanItem) {
            b.tvDanCode.text   = item.danCode
            b.tvAgentName.text = item.agentName ?: ""
            b.tvDate.text      = item.date ?: ""
            b.tvPicklistCount.text = "${item.picklists?.size ?: 0} picklists"
            b.root.setOnClickListener { onClick(item) }
        }
    }
}

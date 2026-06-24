package com.khaga.mobile.quick.distr

import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import androidx.recyclerview.widget.RecyclerView
import com.khaga.mobile.quick.api.model.ReturnItem
import com.khaga.mobile.quick.databinding.ItemReturnRowBinding

class ReturnItemAdapter(
    private val onTotalChanged: (Double) -> Unit
) : RecyclerView.Adapter<ReturnItemAdapter.ViewHolder>() {

    private val items = mutableListOf<ReturnItem>()

    fun addRow() {
        items.add(ReturnItem())
        notifyItemInserted(items.size - 1)
        refreshTotal()
    }

    fun getItems(): List<ReturnItem> = items.toList()

    fun getReturnTotal(): Double = items.sumOf { it.returnAmt.toDoubleOrNull() ?: 0.0 }

    private fun refreshTotal() = onTotalChanged(getReturnTotal())

    override fun getItemCount() = items.size

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemReturnRowBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(items[position], position)
    }

    inner class ViewHolder(private val b: ItemReturnRowBinding) :
        RecyclerView.ViewHolder(b.root) {

        fun bind(item: ReturnItem, pos: Int) {
            b.tvItemNumber.text = "Item #${pos + 1}"

            // Restore field values silently (no watcher fire)
            b.etSerial.setTextQuiet(item.serial)
            b.etDesc.setTextQuiet(item.desc)
            b.etBillQty.setTextQuiet(item.billQty)
            b.etBillAmt.setTextQuiet(item.billAmt)
            b.etReturnQty.setTextQuiet(item.returnQty)
            b.etReturnAmt.setTextQuiet(item.returnAmt)
            b.etReturnReason.setTextQuiet(item.reason)

            // Plain field watchers
            b.etSerial.watch    { item.serial    = it }
            b.etDesc.watch      { item.desc      = it }
            b.etReturnReason.watch { item.reason = it }

            // Bill fields — when either changes, recalculate returnAmt
            b.etBillQty.watch { v ->
                item.billQty = v
                autoCalcReturnAmt(item)
            }
            b.etBillAmt.watch { v ->
                item.billAmt = v
                autoCalcReturnAmt(item)
            }

            // Return Qty — auto-calculate Return Amt
            b.etReturnQty.watch { v ->
                item.returnQty = v
                autoCalcReturnAmt(item)
            }

            // Return Amt — allow manual override; just sync + refresh total
            b.etReturnAmt.watch { v ->
                item.returnAmt = v
                refreshTotal()
            }

            // Remove row (hidden when only one row)
            b.tvRemoveItem.visibility = if (items.size > 1) View.VISIBLE else View.GONE
            b.tvRemoveItem.setOnClickListener {
                val idx = bindingAdapterPosition
                if (idx != RecyclerView.NO_ID.toInt() && idx < items.size) {
                    items.removeAt(idx)
                    notifyDataSetChanged()   // renumber headers
                    refreshTotal()
                }
            }
        }

        /**
         * returnAmt = (returnQty / billQty) * billAmt
         * Only fills when both bill values are non-zero.
         * Updates the EditText quietly (no watcher loop) then refreshes total.
         */
        private fun autoCalcReturnAmt(item: ReturnItem) {
            val bQty = item.billQty.toDoubleOrNull() ?: 0.0
            val bAmt = item.billAmt.toDoubleOrNull() ?: 0.0
            val rQty = item.returnQty.toDoubleOrNull() ?: 0.0

            if (bQty > 0 && bAmt > 0) {
                val calc  = (rQty / bQty) * bAmt
                val text  = if (calc == calc.toLong().toDouble())
                    calc.toLong().toString()
                else
                    String.format("%.2f", calc)

                item.returnAmt = text
                b.etReturnAmt.setTextQuiet(text)
            }
            refreshTotal()
        }
    }
}

// ── EditText helpers ──────────────────────────────────────────────────────────

/** Set text without firing the stored watcher. */
private fun EditText.setTextQuiet(value: String) {
    if (text.toString() == value) return
    val w = tag as? TextWatcher
    w?.let { removeTextChangedListener(it) }
    setText(value)
    if (value.isNotEmpty()) setSelection(value.length)
    w?.let { addTextChangedListener(it) }
}

/** Attach a single after-text watcher; replaces any previous one (stored as tag). */
private fun EditText.watch(onChange: (String) -> Unit) {
    (tag as? TextWatcher)?.let { removeTextChangedListener(it) }
    val w = object : TextWatcher {
        override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
        override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        override fun afterTextChanged(s: Editable?) { onChange(s?.toString() ?: "") }
    }
    tag = w
    addTextChangedListener(w)
}

package com.khaga.mobile.quick.distr.valid

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.khaga.mobile.quick.databinding.ItemPicklistReturnBinding
import com.khaga.mobile.quick.distr.valid.model.PicklistReturnState
import com.khaga.mobile.quick.distr.valid.model.ReturnRow

class PicklistReturnAdapter(
    private val states: MutableList<PicklistReturnState>,
    private val onEdit: (PicklistReturnState) -> Unit,
    private val onApprove: (Int, PicklistReturnState) -> Unit
) : RecyclerView.Adapter<PicklistReturnAdapter.VH>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH =
        VH(ItemPicklistReturnBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun getItemCount() = states.size

    override fun onBindViewHolder(holder: VH, position: Int) = holder.bind(states[position], position)

    fun updateState(pos: Int, rows: MutableList<ReturnRow>, approved: Boolean) {
        states[pos].rows     = rows
        states[pos].approved = approved
        notifyItemChanged(pos)
    }

    inner class VH(private val b: ItemPicklistReturnBinding) : RecyclerView.ViewHolder(b.root) {
        fun bind(s: PicklistReturnState, pos: Int) {
            val p = s.picklist
            b.tvCardNumber.text = "${pos + 1}"
            b.tvCustName.text   = p.custName ?: ""
            b.tvDireId.text     = "DIRE #${p.direId}"
            b.tvInvoiceNo.text = p.invoiceNo ?: ""

            // Populate return row table
            b.layoutReturnRows.removeAllViews()
            val inf = LayoutInflater.from(b.root.context)
            s.rows.forEach { row ->
                val rowView = inf.inflate(com.khaga.mobile.quick.R.layout.item_return_row_inline, b.layoutReturnRows, false)
                rowView.findViewById<android.widget.TextView>(com.khaga.mobile.quick.R.id.tvRowSerial).text   = row.serial.ifBlank { "—" }
                rowView.findViewById<android.widget.TextView>(com.khaga.mobile.quick.R.id.tvRowQty).text      = row.returnQty.ifBlank { "—" }
                rowView.findViewById<android.widget.TextView>(com.khaga.mobile.quick.R.id.tvRowAmt).text      =
                    row.returnAmt.toDoubleOrNull()?.let { "₹%.2f".format(it) } ?: "—"
                b.layoutReturnRows.addView(rowView)
            }

            // Totals
            val totalQty = s.rows.filter { it.selected }.sumOf { it.returnQty.toDoubleOrNull() ?: 0.0 }
            val totalAmt = s.rows.filter { it.selected }.sumOf { it.returnAmt.toDoubleOrNull() ?: 0.0 }
            b.layoutTotals.visibility = if (totalQty > 0) View.VISIBLE else View.GONE
            b.tvTotalRetQty.text = "%.0f".format(totalQty)
            b.tvTotalRetAmt.text = "₹%.2f".format(totalAmt)

            // Approve state
            b.tvApprovedBadge.visibility = if (s.approved) View.VISIBLE else View.GONE
            b.btnApprove.text = if (s.approved) "Approved ✓" else "Approve"
            b.btnApprove.isEnabled = totalQty > 0
            b.btnApprove.alpha = if (totalQty > 0) 1f else 0.4f

            b.btnEdit.setOnClickListener    { onEdit(s) }
            b.btnApprove.setOnClickListener { if (totalQty > 0) onApprove(pos, s) }
        }
    }
}

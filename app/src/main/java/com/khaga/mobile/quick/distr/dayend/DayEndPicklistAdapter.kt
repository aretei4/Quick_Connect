package com.khaga.mobile.quick.distr.dayend

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.khaga.mobile.quick.R
import com.khaga.mobile.quick.api.model.PaymentModeEntry

class DayEndPicklistAdapter(
    private var items: List<DayEndPicklistRow> = emptyList()
) : RecyclerView.Adapter<DayEndPicklistAdapter.ViewHolder>() {

    // Track which rows are currently expanded — keyed by direId
    private val expandedSet = mutableSetOf<Long>()

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val rowHeader: LinearLayout      = view.findViewById(R.id.rowHeader)
        val tvIndex: TextView            = view.findViewById(R.id.tvIndex)
        val tvPicklistNo: TextView       = view.findViewById(R.id.tvPicklistNo)
        val tvCustomer: TextView         = view.findViewById(R.id.tvCustomer)
        val tvStatus: TextView           = view.findViewById(R.id.tvStatus)
        val tvNetValue: TextView         = view.findViewById(R.id.tvNetValue)
        val tvExpand: TextView           = view.findViewById(R.id.tvExpand)
        val layoutExpanded: LinearLayout = view.findViewById(R.id.layoutExpanded)
        val tvCollected: TextView        = view.findViewById(R.id.tvCollected)
        val layoutPaymentModes: LinearLayout = view.findViewById(R.id.layoutPaymentModes)
        val tvReason: TextView           = view.findViewById(R.id.tvReason)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_dayend_picklist, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val row = items[position]
        val ctx = holder.itemView.context
        val isExpanded = expandedSet.contains(row.direId)

        // ── Basic info ────────────────────────────────────────────────────────
        holder.tvIndex.text      = (position + 1).toString()
        holder.tvPicklistNo.text = buildString {
            if (row.invoiceNo.isNotBlank()) append("INV-${row.invoiceNo}")
            if (row.direId > 0) append("  DIR-${row.direId}")
        }
        holder.tvCustomer.text   = row.custDesc
        holder.tvNetValue.text   = formatAmount(row.netValue)

        // ── Status badge ──────────────────────────────────────────────────────
        when (row.delivered) {
            true -> {
                holder.tvStatus.visibility = View.VISIBLE
                holder.tvStatus.text = "Delivered"
                holder.tvStatus.setTextColor(ContextCompat.getColor(ctx, android.R.color.white))
                holder.tvStatus.setBackgroundResource(R.drawable.bg_badge_delivered)
            }
            false -> {
                holder.tvStatus.visibility = View.VISIBLE
                holder.tvStatus.text = "Failed"
                holder.tvStatus.setTextColor(ContextCompat.getColor(ctx, android.R.color.white))
                holder.tvStatus.setBackgroundResource(R.drawable.bg_badge_pending)
            }
            null -> holder.tvStatus.visibility = View.GONE
        }

        // ── Expand / collapse arrow ───────────────────────────────────────────
        holder.tvExpand.text = if (isExpanded) "▴" else "▾"
        holder.layoutExpanded.visibility = if (isExpanded) View.VISIBLE else View.GONE

        // ── Expanded content ──────────────────────────────────────────────────
        if (isExpanded) {
            val amount = row.paymentAmount
            if (amount != null && amount > 0) {
                holder.tvCollected.text = formatAmount(amount)
                holder.tvCollected.visibility = View.VISIBLE
            } else {
                holder.tvCollected.visibility = View.GONE
            }

            // Build payment mode rows dynamically
            holder.layoutPaymentModes.removeAllViews()
            val modes = row.paymentModes
            if (!modes.isNullOrEmpty()) {
                val inflater = LayoutInflater.from(ctx)
                modes.forEach { entry ->
                    val rowView = inflater.inflate(
                        R.layout.item_payment_mode_row,
                        holder.layoutPaymentModes, false
                    )
                    val stripe    = rowView.findViewById<View>(R.id.viewStripe)
                    val container = rowView.findViewById<LinearLayout>(R.id.containerRow)
                    val tvIcon    = rowView.findViewById<TextView>(R.id.tvModeIcon)
                    val tvLabel   = rowView.findViewById<TextView>(R.id.tvModeLabel)
                    val tvAmount  = rowView.findViewById<TextView>(R.id.tvModeAmount)

                    val colors = modeColors(entry.mode)
                    stripe.setBackgroundColor(android.graphics.Color.parseColor(colors.stripe))
                    container.setBackgroundColor(android.graphics.Color.parseColor(colors.bg))
                    tvIcon.text   = modeIcon(entry.mode)
                    tvLabel.text  = modeLabelText(entry.mode)
                    tvLabel.setTextColor(android.graphics.Color.parseColor(colors.text))
                    tvAmount.text = formatAmount(entry.amount)
                    tvAmount.setTextColor(android.graphics.Color.parseColor(colors.text))

                    holder.layoutPaymentModes.addView(rowView)
                }
            }

            // Reason (if failed)
            val reason = row.reason
            if (!reason.isNullOrBlank() && row.delivered == false) {
                holder.tvReason.text = "Reason: $reason"
                holder.tvReason.visibility = View.VISIBLE
            } else {
                holder.tvReason.visibility = View.GONE
            }
        }

        // ── Toggle on header tap ──────────────────────────────────────────────
        holder.rowHeader.setOnClickListener {
            if (expandedSet.contains(row.direId)) {
                expandedSet.remove(row.direId)
            } else {
                expandedSet.add(row.direId)
            }
            notifyItemChanged(position)
        }
    }

    override fun getItemCount() = items.size

    fun updateList(newItems: List<DayEndPicklistRow>) {
        items = newItems
        expandedSet.clear()
        notifyDataSetChanged()
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private fun formatAmount(v: Double): String =
        if (v == v.toLong().toDouble()) "₹${v.toLong()}" else "₹$v"

    private fun modeIcon(mode: String): String = when (mode.uppercase()) {
        "CASH"          -> "💵"
        "UPI"           -> "📱"
        "CHEQUE"        -> "💳"
        "BANK_TRANSFER" -> "🏦"
        "CREDIT"        -> "📋"
        "ONLINE"        -> "🌐"
        else            -> "💰"
    }

    private fun modeLabelText(mode: String): String = when (mode.uppercase()) {
        "CASH"          -> "Cash"
        "UPI"           -> "UPI"
        "CHEQUE"        -> "Card / Cheque"
        "BANK_TRANSFER" -> "Bank Transfer"
        "CREDIT"        -> "Credit"
        "ONLINE"        -> "Online"
        else            -> mode
    }

    /** Per-mode color palette: stripe accent / tinted background / text */
    private data class ModeColors(val stripe: String, val bg: String, val text: String)

    private fun modeColors(mode: String): ModeColors = when (mode.uppercase()) {
        "CASH"          -> ModeColors("#2E7D32", "#E8F5E9", "#1B5E20")   // green
        "UPI"           -> ModeColors("#1565C0", "#E3F2FD", "#0D47A1")   // blue
        "CHEQUE"        -> ModeColors("#6A1B9A", "#F3E5F5", "#4A148C")   // purple
        "BANK_TRANSFER" -> ModeColors("#00695C", "#E0F2F1", "#004D40")   // teal
        "CREDIT"        -> ModeColors("#E65100", "#FFF3E0", "#BF360C")   // amber/orange
        "ONLINE"        -> ModeColors("#1565C0", "#E3F2FD", "#0D47A1")   // blue (same as UPI)
        else            -> ModeColors("#455A64", "#ECEFF1", "#263238")   // grey
    }
}

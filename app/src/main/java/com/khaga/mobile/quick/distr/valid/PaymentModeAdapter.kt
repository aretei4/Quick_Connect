package com.khaga.mobile.quick.distr.valid

import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.khaga.mobile.quick.R
import com.khaga.mobile.quick.databinding.ItemPaymentModeCollectBinding

/** Shows one row per payment mode: "Collected X | Actually received [input]" */
class PaymentModeAdapter(
    private val items: MutableList<ModeRow>,
    private val onChanged: () -> Unit
) : RecyclerView.Adapter<PaymentModeAdapter.VH>() {

    data class ModeRow(val mode: String, val collected: Double, var received: String = "")

    // Colors: bg, text, border
    private fun modeColors(mode: String): Triple<Int, Int, Int> = when (mode.uppercase()) {
        "CASH"   -> Triple(Color.parseColor("#E1F5EE"), Color.parseColor("#0F6E56"), Color.parseColor("#1D9E75"))
        "CHEQUE" -> Triple(Color.parseColor("#FFF8E6"), Color.parseColor("#854F0B"), Color.parseColor("#C97D00"))
        "UPI"    -> Triple(Color.parseColor("#EEEDFE"), Color.parseColor("#3C3489"), Color.parseColor("#534AB7"))
        else     -> Triple(Color.parseColor("#E1F5EE"), Color.parseColor("#0F6E56"), Color.parseColor("#1D9E75"))
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH =
        VH(ItemPaymentModeCollectBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun getItemCount() = items.size

    override fun onBindViewHolder(holder: VH, position: Int) = holder.bind(items[position], position)

    inner class VH(private val b: ItemPaymentModeCollectBinding) : RecyclerView.ViewHolder(b.root) {
        private var watcher: TextWatcher? = null

        fun bind(row: ModeRow, pos: Int) {
            b.tvMode.text = row.mode

            // Apply dynamic badge colors
            val (bg, text, border) = modeColors(row.mode)
            val drawable = GradientDrawable().apply {
                shape        = GradientDrawable.RECTANGLE
                cornerRadius = 20f
                setColor(bg)
                setStroke(2, border)
            }
            b.tvMode.background = drawable
            b.tvMode.setTextColor(text)

            // Show collected amount as hint so the field stays empty by default
            b.etReceived.hint = "₹%.2f".format(row.collected)

            watcher?.let { b.etReceived.removeTextChangedListener(it) }
            b.etReceived.setText(row.received)

            watcher = object : TextWatcher {
                override fun beforeTextChanged(s: CharSequence?, st: Int, c: Int, a: Int) {}
                override fun onTextChanged(s: CharSequence?, st: Int, b2: Int, c: Int) {}
                override fun afterTextChanged(s: Editable?) {
                    items[pos].received = s?.toString() ?: ""
                    val received = s?.toString()?.toDoubleOrNull() ?: 0.0
                    val diff = received - row.collected
                    when {
                        s.isNullOrEmpty() -> {
                            b.tvDiff.text = ""
                        }
                        diff < -0.005 -> {
                            b.tvDiff.text = "%.2f".format(diff)
                            b.tvDiff.setTextColor(ContextCompat.getColor(b.root.context, R.color.sk_warning))
                        }
                        diff > 0.005 -> {
                            b.tvDiff.text = "+%.2f".format(diff)
                            b.tvDiff.setTextColor(ContextCompat.getColor(b.root.context, R.color.sk_success))
                        }
                        else -> {
                            b.tvDiff.text = "✓"
                            b.tvDiff.setTextColor(ContextCompat.getColor(b.root.context, R.color.sk_success))
                        }
                    }
                    onChanged()
                }
            }
            b.etReceived.addTextChangedListener(watcher)
        }
    }
}

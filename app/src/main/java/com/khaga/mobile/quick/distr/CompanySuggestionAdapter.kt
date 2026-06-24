package com.khaga.mobile.quick.distr

import android.graphics.Typeface
import android.text.SpannableString
import android.text.Spanned
import android.text.style.ForegroundColorSpan
import android.text.style.StyleSpan
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.graphics.toColorInt
import androidx.recyclerview.widget.RecyclerView
import com.khaga.mobile.quick.R
import com.khaga.mobile.quick.api.model.CompanyResponse

class CompanySuggestionAdapter(
    private val onSelect: (CompanyResponse) -> Unit
) : RecyclerView.Adapter<CompanySuggestionAdapter.ViewHolder>() {

    private var items: List<CompanyResponse> = emptyList()
    private var query: String = ""

    fun update(newItems: List<CompanyResponse>, currentQuery: String) {
        items = newItems
        query = currentQuery
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_company_suggestion, parent, false)
        return ViewHolder(view)
    }

    override fun getItemCount() = items.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(items[position], query)
    }

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        private val tvName = view.findViewById<TextView>(R.id.tvCompanyName)
        private val tvCode = view.findViewById<TextView>(R.id.tvCompanyCode)

        fun bind(company: CompanyResponse, q: String) {
            tvName.text = highlight(company.name, q, "#6C3AEB")
            tvCode.text = highlight(company.code, q, "#6C3AEB")
            itemView.setOnClickListener { onSelect(company) }
        }

        /** Highlight all occurrences of [query] in [text] with the given hex color. */
        private fun highlight(text: String, query: String, colorHex: String): CharSequence {
            if (query.isBlank()) return text
            val spannable = SpannableString(text)
            val lower     = text.lowercase()
            val lowerQ    = query.lowercase()
            var idx       = lower.indexOf(lowerQ)
            val color     = colorHex.toColorInt()
            while (idx >= 0) {
                val end = idx + lowerQ.length
                spannable.setSpan(ForegroundColorSpan(color), idx, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                spannable.setSpan(StyleSpan(Typeface.BOLD),   idx, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                idx = lower.indexOf(lowerQ, end)
            }
            return spannable
        }
    }
}

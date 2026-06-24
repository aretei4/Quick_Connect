package com.khaga.mobile.quick.distr.valid

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.TextView
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.khaga.mobile.quick.R
import com.khaga.mobile.quick.distr.valid.model.DanPicklist
import com.khaga.mobile.quick.distr.valid.model.ReturnRow

class EditReturnSheet : BottomSheetDialogFragment() {

    interface Listener {
        fun onReturnSaved(rows: MutableList<ReturnRow>)
    }

    private var listener: Listener? = null
    private val localRows: MutableList<ReturnRow> = mutableListOf()
    private lateinit var rowContainer: LinearLayout
    private lateinit var inflater: LayoutInflater

    companion object {
        private const val ARG_CUST = "cust"
        private const val ARG_INV  = "inv"

        fun newInstance(
            picklist: DanPicklist,
            rows: List<ReturnRow>,
            listener: Listener
        ): EditReturnSheet = EditReturnSheet().apply {
            arguments = Bundle().apply {
                putString(ARG_CUST, picklist.custName ?: "")
                putString(ARG_INV, picklist.invoiceNo ?: "")
            }
            localRows.addAll(rows.map { it.copy() })
            this.listener = listener
        }
    }

    override fun onCreateView(inf: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        inflater = inf
        return inf.inflate(R.layout.bottomsheet_edit_return, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        view.findViewById<TextView>(R.id.tvSheetCust).text  = arguments?.getString(ARG_CUST) ?: ""
        view.findViewById<TextView>(R.id.tvSheetInv).text   = arguments?.getString(ARG_INV)  ?: ""
        rowContainer = view.findViewById(R.id.rowContainer)

        if (localRows.isEmpty()) localRows.add(ReturnRow())
        localRows.forEach { addRowView(it) }

        view.findViewById<Button>(R.id.btnAddRow).setOnClickListener {
            val row = ReturnRow()
            localRows.add(row)
            addRowView(row)
        }

        view.findViewById<Button>(R.id.btnSaveReturn).setOnClickListener {
            collectFromViews()
            listener?.onReturnSaved(localRows)
            dismiss()
        }

        view.findViewById<Button>(R.id.btnCancelReturn).setOnClickListener { dismiss() }
    }

    private fun addRowView(row: ReturnRow) {
        val v = inflater.inflate(R.layout.item_return_row_edit, rowContainer, false)
        v.tag = row.id

        v.findViewById<CheckBox>(R.id.cbSelected).isChecked   = row.selected
        v.findViewById<EditText>(R.id.etSerial).setText(row.serial)
        v.findViewById<EditText>(R.id.etDesc).setText(row.desc)
        v.findViewById<EditText>(R.id.etBillQty).setText(row.billQty)
        v.findViewById<EditText>(R.id.etBillAmt).setText(row.billAmt)
        v.findViewById<EditText>(R.id.etReturnQty).setText(row.returnQty)
        v.findViewById<EditText>(R.id.etReturnAmt).setText(row.returnAmt)
        v.findViewById<EditText>(R.id.etReason).setText(row.reason)

        v.findViewById<ImageButton>(R.id.btnRemoveRow).setOnClickListener {
            val idx = localRows.indexOfFirst { it.id == row.id }
            if (idx >= 0) {
                localRows.removeAt(idx)
                rowContainer.removeView(v)
            }
        }

        rowContainer.addView(v)
    }

    private fun collectFromViews() {
        for (i in 0 until rowContainer.childCount) {
            val v   = rowContainer.getChildAt(i)
            val rowId = v.tag as? Long ?: continue
            val row = localRows.find { it.id == rowId } ?: continue
            row.selected  = v.findViewById<CheckBox>(R.id.cbSelected).isChecked
            row.serial    = v.findViewById<EditText>(R.id.etSerial).text.toString()
            row.desc      = v.findViewById<EditText>(R.id.etDesc).text.toString()
            row.billQty   = v.findViewById<EditText>(R.id.etBillQty).text.toString()
            row.billAmt   = v.findViewById<EditText>(R.id.etBillAmt).text.toString()
            row.returnQty = v.findViewById<EditText>(R.id.etReturnQty).text.toString()
            row.returnAmt = v.findViewById<EditText>(R.id.etReturnAmt).text.toString()
            row.reason    = v.findViewById<EditText>(R.id.etReason).text.toString()
        }
    }
}

package com.khaga.mobile.quick.distr.valid

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.Spinner
import android.widget.TextView
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.khaga.mobile.quick.R
import com.khaga.mobile.quick.distr.valid.model.DanPicklist
import com.khaga.mobile.quick.distr.valid.model.PaymentMode

class EditPaymentSheet : BottomSheetDialogFragment() {

    interface Listener {
        fun onPaymentSaved(modes: MutableList<PaymentMode>)
    }

    private var listener: Listener? = null
    private val localModes: MutableList<PaymentMode> = mutableListOf()
    private lateinit var rowContainer: LinearLayout
    private lateinit var inf: LayoutInflater
    private val MODES = arrayOf("CASH", "CHEQUE", "UPI", "NEFT", "CARD")

    companion object {
        private const val ARG_CUST = "cust"
        private const val ARG_NO   = "no"

        fun newInstance(
            picklist: DanPicklist,
            modes: List<PaymentMode>,
            listener: Listener
        ): EditPaymentSheet = EditPaymentSheet().apply {
            arguments = Bundle().apply {
                putString(ARG_CUST, picklist.custName ?: "")
                putString(ARG_NO,   picklist.no?.toString() ?: "")
            }
            localModes.addAll(modes.map { it.copy() })
            this.listener = listener
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, saved: Bundle?): View {
        inf = inflater
        return inflater.inflate(R.layout.bottomsheet_edit_payment, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        view.findViewById<TextView>(R.id.tvPayCust).text = arguments?.getString(ARG_CUST) ?: ""
        view.findViewById<TextView>(R.id.tvPayNo).text   = "#${arguments?.getString(ARG_NO) ?: ""}"
        rowContainer = view.findViewById(R.id.payModeContainer)

        if (localModes.isEmpty()) localModes.add(PaymentMode())
        localModes.forEach { addModeRow(it) }

        view.findViewById<Button>(R.id.btnAddMode).setOnClickListener {
            val m = PaymentMode()
            localModes.add(m)
            addModeRow(m)
        }

        view.findViewById<Button>(R.id.btnSavePay).setOnClickListener {
            collectModes()
            listener?.onPaymentSaved(localModes)
            dismiss()
        }
        view.findViewById<Button>(R.id.btnCancelPay).setOnClickListener { dismiss() }
    }

    private fun addModeRow(mode: PaymentMode) {
        val v = inf.inflate(R.layout.item_payment_mode_edit, rowContainer, false)

        val spinner = v.findViewById<Spinner>(R.id.spinnerMode)
        spinner.adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, MODES).also {
            it.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        }
        val modeIdx = MODES.indexOf(mode.mode).takeIf { it >= 0 } ?: 0
        spinner.setSelection(modeIdx)

        v.findViewById<EditText>(R.id.etPayAmt).setText(if (mode.amt > 0) "%.2f".format(mode.amt) else "")
        v.findViewById<EditText>(R.id.etPayRef).setText(mode.ref)
        v.findViewById<EditText>(R.id.etPayChequeNo).setText(mode.chequeNo)
        v.findViewById<EditText>(R.id.etPayBank).setText(mode.bank)

        v.tag = localModes.size - 1
        v.findViewById<ImageButton>(R.id.btnRemoveMode).setOnClickListener {
            val idx = v.tag as? Int ?: return@setOnClickListener
            if (localModes.size > 1) {
                localModes.removeAt(idx)
                rowContainer.removeView(v)
                refreshTags()
            }
        }
        rowContainer.addView(v)
    }

    private fun refreshTags() {
        for (i in 0 until rowContainer.childCount) rowContainer.getChildAt(i).tag = i
    }

    private fun collectModes() {
        localModes.clear()
        for (i in 0 until rowContainer.childCount) {
            val v    = rowContainer.getChildAt(i)
            val mode = v.findViewById<Spinner>(R.id.spinnerMode).selectedItem.toString()
            val amt  = v.findViewById<EditText>(R.id.etPayAmt).text.toString().toDoubleOrNull() ?: 0.0
            val ref  = v.findViewById<EditText>(R.id.etPayRef).text.toString()
            val che  = v.findViewById<EditText>(R.id.etPayChequeNo).text.toString()
            val bank = v.findViewById<EditText>(R.id.etPayBank).text.toString()
            localModes.add(PaymentMode(mode, amt, ref, che, bank))
        }
    }
}

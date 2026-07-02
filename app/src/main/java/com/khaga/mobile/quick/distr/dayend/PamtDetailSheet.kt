package com.khaga.mobile.quick.distr.dayend

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.khaga.mobile.quick.api.RetrofitClient
import com.khaga.mobile.quick.api.model.ReturnItemDto
import com.khaga.mobile.quick.api.model.ReturnRequest
import com.khaga.mobile.quick.databinding.BottomsheetPamtDetailBinding
import com.khaga.mobile.quick.distr.Constants_Distr.DELIVEREY_ID
import com.khaga.mobile.quick.distr.ReturnItemAdapter
import kotlinx.coroutines.launch
import kotlin.math.abs

class PamtDetailSheet : BottomSheetDialogFragment() {

    private var _b: BottomsheetPamtDetailBinding? = null
    private val b get() = _b!!

    private lateinit var adapter: ReturnItemAdapter

    private var direId: Long     = 0L
    private var custDesc: String = ""
    private var expectedAmt: Double = 0.0

    companion object {
        fun newInstance(direId: Long, custDesc: String?, returnAmt: Double) =
            PamtDetailSheet().apply {
                arguments = Bundle().apply {
                    putLong  ("direId",     direId)
                    putString("custDesc",   custDesc ?: "")
                    putDouble("returnAmt",  returnAmt)
                }
            }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _b = BottomsheetPamtDetailBinding.inflate(inflater, container, false)
        return b.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        direId      = arguments?.getLong  ("direId")    ?: 0L
        custDesc    = arguments?.getString("custDesc")  ?: ""
        expectedAmt = arguments?.getDouble("returnAmt") ?: 0.0

        b.tvSheetExpected.text =
            "Expected total: ₹%.2f (must match exactly)".format(expectedAmt)

        adapter = ReturnItemAdapter { total ->
            b.tvSheetTotalAmt.text = "₹%.2f".format(total)
            updateAmtError(total)
        }
        b.rvSheetReturnItems.layoutManager = LinearLayoutManager(requireContext())
        b.rvSheetReturnItems.adapter       = adapter
        adapter.addRow()

        b.btnSheetAddItem.setOnClickListener { adapter.addRow() }
        b.btnSheetSave.setOnClickListener    { save() }
    }

    private fun updateAmtError(total: Double) {
        val diff = abs(total - expectedAmt)
        if (total > 0 && diff > 0.005) {
            b.tvSheetAmtError.visibility = View.VISIBLE
            val remaining = expectedAmt - total
            b.tvSheetAmtError.text = if (remaining > 0)
                "₹%.2f still to be allocated".format(remaining)
            else
                "Total exceeds expected by ₹%.2f".format(-remaining)
        } else {
            b.tvSheetAmtError.visibility = View.GONE
        }
    }

    private fun save() {
        val items = adapter.getItems()
        val total = adapter.getReturnTotal()

        if (total <= 0) {
            Toast.makeText(requireContext(), "Enter at least one return amount", Toast.LENGTH_SHORT).show()
            return
        }

        if (abs(total - expectedAmt) > 0.005) {
            Toast.makeText(
                requireContext(),
                "Total ₹%.2f must match expected ₹%.2f".format(total, expectedAmt),
                Toast.LENGTH_LONG
            ).show()
            return
        }

        val dtos = items.filter { (it.returnAmt.toDoubleOrNull() ?: 0.0) > 0 }.map { row ->
            ReturnItemDto(
                serial    = row.serial,
                desc      = row.desc,
                billQty   = row.billQty.toDoubleOrNull()   ?: 0.0,
                billAmt   = row.billAmt.toDoubleOrNull()   ?: 0.0,
                returnQty = row.returnQty.toDoubleOrNull() ?: 0.0,
                returnAmt = row.returnAmt.toDoubleOrNull() ?: 0.0,
                reason    = row.reason
            )
        }

        b.btnSheetSave.isEnabled = false
        b.btnSheetSave.text      = "Saving…"

        lifecycleScope.launch {
            try {
                val response = RetrofitClient.api.submitReturn(
                    ReturnRequest(
                        deliveryId = DELIVEREY_ID,
                        direId     = direId,
                        ndType     = "partial",
                        reason     = "partial",
                        items      = dtos
                    )
                )
                if (response.isSuccessful) {
                    Toast.makeText(requireContext(), "Return details saved ✅", Toast.LENGTH_SHORT).show()
                    parentFragmentManager.setFragmentResult("pamt_saved", Bundle())
                    dismiss()
                } else {
                    Toast.makeText(requireContext(), "Save failed (${response.code()})", Toast.LENGTH_LONG).show()
                    resetSaveButton()
                }
            } catch (e: Exception) {
                Toast.makeText(requireContext(), e.localizedMessage ?: "Error", Toast.LENGTH_LONG).show()
                resetSaveButton()
            }
        }
    }

    private fun resetSaveButton() {
        b.btnSheetSave.isEnabled = true
        b.btnSheetSave.text      = "Save Return Details"
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _b = null
    }
}

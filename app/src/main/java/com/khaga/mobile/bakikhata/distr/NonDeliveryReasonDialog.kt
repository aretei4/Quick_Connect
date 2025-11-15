package com.khaga.mobile.bakikhata.distr



import android.app.AlertDialog
import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.Spinner
import com.khaga.mobile.bakikhata.R


/**
 * A reusable dialog for selecting non-delivery reasons.
 */
class NonDeliveryReasonDialog(
    private val context: Context,
    private val listener: OnReasonSelectedListener
) {

    interface OnReasonSelectedListener {
        fun onReasonSelected(reason: String)
    }

    private val reasons = listOf(
        "Customer not available",
        "Address not found",
        "Customer refused delivery",
        "Payment issue",
        "Other"
    )

    fun show() {
        val inflater = LayoutInflater.from(context)
        val dialogView = inflater.inflate(R.layout.dialog_reason_dropdown, null)

        val spinner = dialogView.findViewById<Spinner>(R.id.spinnerReasons)
        val edtOtherReason = dialogView.findViewById<EditText>(R.id.edtOtherReason)

        val adapter = ArrayAdapter(context, android.R.layout.simple_spinner_item, reasons)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinner.adapter = adapter

        spinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                edtOtherReason.visibility =
                    if (reasons[position] == "Other") View.VISIBLE else View.GONE
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        AlertDialog.Builder(context)
            .setTitle("Non-Delivery Reason")
            .setView(dialogView)
            .setPositiveButton("Submit") { _, _ ->
                val selectedReason = spinner.selectedItem.toString()
                val finalReason = if (selectedReason == "Other") {
                    edtOtherReason.text.toString().trim()
                } else selectedReason

                if (finalReason.isEmpty()) {
                    edtOtherReason.error = "Reason required"
                } else {
                    listener.onReasonSelected(finalReason)
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
}

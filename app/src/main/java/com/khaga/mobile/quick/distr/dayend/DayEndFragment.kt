package com.khaga.mobile.quick.distr.dayend

import android.app.Dialog
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.datepicker.CalendarConstraints
import com.google.android.material.datepicker.DateValidatorPointBackward
import com.google.android.material.datepicker.MaterialDatePicker
import com.khaga.mobile.quick.R
import com.khaga.mobile.quick.api.RetrofitClient
import com.khaga.mobile.quick.databinding.FragmentDayEndBinding
import com.khaga.mobile.quick.distr.Constants_Distr.DELIVEREY_ID
import com.khaga.mobile.quick.distr.PreferenceHelper
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

class DayEndFragment : Fragment() {

    private var _binding: FragmentDayEndBinding? = null
    private val binding get() = _binding!!

    private lateinit var viewModel: DayEndViewModel

    /** Step 1 — picklist overview list */
    private lateinit var step1Adapter: DayEndPicklistAdapter

    private var currentSummary: DayEndSummary? = null
    private var selectedDate: String = todayDate()

    // -------------------------------------------------------------------------
    // Lifecycle
    // -------------------------------------------------------------------------
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDayEndBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupViewModel()
        setupRecyclerViews()
        setupListeners()
        observeSummary()
        observeCreate()
        observePamtReturns()
        checkDayStarted()

        binding.tvSelectedDate.text = formatDisplayDate(selectedDate)
        showStep(1)
    }

    override fun onResume() {
        super.onResume()
        checkDayStarted()
        viewModel.loadPamtReturns()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    // -------------------------------------------------------------------------
    // Setup
    // -------------------------------------------------------------------------
    private fun setupViewModel() {
        val factory = DayEndViewModelFactory(DayEndRepository(RetrofitClient.api))
        viewModel   = ViewModelProvider(this, factory)[DayEndViewModel::class.java]
    }

    private fun setupRecyclerViews() {
        step1Adapter = DayEndPicklistAdapter()
        binding.rvPicklists.apply {
            layoutManager            = LinearLayoutManager(requireContext())
            adapter                  = step1Adapter
            isNestedScrollingEnabled = false
        }
    }

    private fun setupListeners() {
        binding.layoutDatePicker.setOnClickListener { showDatePicker() }

        // Step 1 → Step 2
        binding.btnViewSummary.setOnClickListener { showStep(2) }

        // Step 2 → Step 1
        binding.tvBackToPicklist.setOnClickListener { showStep(1) }

        // Refresh when PamtDetailSheet saves return details
        childFragmentManager.setFragmentResultListener("pamt_saved", viewLifecycleOwner) { _, _ ->
            viewModel.loadSummary(selectedDate)
            viewModel.loadPamtReturns()
        }

        // Submit
        binding.btnEndShift.setOnClickListener {
            val summary = currentSummary
            if (summary == null) {
                Toast.makeText(requireContext(), "Summary not loaded yet", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            showDayEndConfirmDialog(summary)
        }
    }

    /** Check if day was started today; disable submit button if not */
    private fun checkDayStarted() {
        val started = PreferenceHelper.getDayStartTime(
            requireContext(), DELIVEREY_ID, todayDate()
        )
        if (started != null) {
            binding.btnEndShift.isEnabled = true
            binding.btnEndShift.alpha     = 1.0f
            binding.tvDayNotStartedWarning.visibility = View.GONE
        } else {
            binding.btnEndShift.isEnabled = false
            binding.btnEndShift.alpha     = 0.4f
            binding.tvDayNotStartedWarning.visibility = View.VISIBLE
        }
    }

    // -------------------------------------------------------------------------
    // Step navigation
    // -------------------------------------------------------------------------
    private fun showStep(step: Int) {
        binding.layoutPicklists.visibility = if (step == 1) View.VISIBLE else View.GONE
        binding.layoutSummary.visibility   = if (step == 2) View.VISIBLE else View.GONE
    }

    // -------------------------------------------------------------------------
    // Date Picker
    // -------------------------------------------------------------------------
    private fun showDatePicker() {
        val picker = MaterialDatePicker.Builder.datePicker()
            .setTitleText("Select date")
            .setSelection(MaterialDatePicker.todayInUtcMilliseconds())
            .setCalendarConstraints(
                CalendarConstraints.Builder()
                    .setValidator(DateValidatorPointBackward.now())
                    .build()
            ).build()

        picker.addOnPositiveButtonClickListener { millis ->
            selectedDate                = millisToApiDate(millis)
            binding.tvSelectedDate.text = formatDisplayDate(selectedDate)
            viewModel.loadSummary(selectedDate)
        }
        picker.show(parentFragmentManager, "DAY_END_DATE_PICKER")
    }

    // -------------------------------------------------------------------------
    // Observers
    // -------------------------------------------------------------------------
    /** Service 1 result — powers BOTH Step 1 list and Step 2 stats */
    private fun observeSummary() {
        viewModel.summaryState.observe(viewLifecycleOwner) { state ->
            when (state) {
                is Resource.Loading -> showLoading(true)

                is Resource.Success -> {
                    showLoading(false)
                    currentSummary = state.data
                    populateStep1(state.data)
                    populateStep2(state.data)
                    viewModel.loadPamtReturns()
                }

                is Resource.Error -> {
                    showLoading(false)
                    Toast.makeText(requireContext(), state.message, Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    /** Pamt check — show warning rows for incomplete returns */
    private fun observePamtReturns() {
        viewModel.pamtState.observe(viewLifecycleOwner) { state ->
            if (state !is Resource.Success) return@observe
            val items = state.data
            if (items.isEmpty()) {
                binding.layoutPamtWarning.visibility = View.GONE
                return@observe
            }
            binding.layoutPamtWarning.visibility = View.VISIBLE
            binding.tvPamtCount.text = "${items.size} pending"

            val container = binding.layoutPamtRows
            container.removeAllViews()
            val inf = LayoutInflater.from(requireContext())
            items.forEach { item ->
                val row = inf.inflate(R.layout.item_pamt_return, container, false)
                row.findViewById<TextView>(R.id.tvPamtCustName).text =
                    item.custDesc?.takeIf { it.isNotBlank() } ?: "DIRE #${item.direId}"
                row.findViewById<TextView>(R.id.tvPamtDireId).text  = "#${item.direId}"
                row.findViewById<TextView>(R.id.tvPamtAmt).text     =
                    "Return: ${formatCurrency(item.returnAmt)}"
                row.findViewById<Button>(R.id.btnPamtAddDetails).setOnClickListener {
                    PamtDetailSheet.newInstance(item.direId, item.custDesc, item.returnAmt)
                        .show(childFragmentManager, "pamt_detail")
                }
                container.addView(row)
            }
        }
    }

    /** Service 2 result — submit response */
    private fun observeCreate() {
        viewModel.createState.observe(viewLifecycleOwner) { state ->
            when (state) {
                is Resource.Loading -> {
                    binding.btnEndShift.isEnabled = false
                    binding.btnEndShift.text      = "Submitting…"
                }
                is Resource.Success -> {
                    binding.btnEndShift.isEnabled = true
                    binding.btnEndShift.text      = "Submit Day End"
                    val msg = state.data.message?.takeIf { it.isNotBlank() }
                        ?: "Day-end submitted successfully ✅"
                    Toast.makeText(requireContext(), msg, Toast.LENGTH_LONG).show()
                }
                is Resource.Error -> {
                    binding.btnEndShift.isEnabled = true
                    binding.btnEndShift.text      = "Submit Day End"
                    Toast.makeText(
                        requireContext(),
                        state.message.ifBlank { "Submission failed" },
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }
    }

    // -------------------------------------------------------------------------
    // Populate Step 1 — picklist list (from summary.picklists)
    // -------------------------------------------------------------------------
    private fun populateStep1(data: DayEndSummary) {
        val rows = toPicklistRows(data.picklists)
        step1Adapter.updateList(rows)
        val deliveredCount = rows.count { it.delivered == true }
        binding.tvPicklistCount.text = "${rows.size} orders · $deliveredCount delivered"
    }

    // -------------------------------------------------------------------------
    // Populate Step 2 — delivery summary + settlement + payment break-up
    // -------------------------------------------------------------------------
    private fun populateStep2(data: DayEndSummary) {
        with(binding) {
            // Delivery summary tiles
            tvTotalOrders.text = data.total.toString()
            tvDelivered.text   = data.delivered.toString()
            tvFailed.text      = data.failed.toString()

            // Settlement calculations
            // Note: data.totalAmount is the sum of ALL payment modes including credit
            val pm              = data.amountByPaymentMode
            val creditAmt       = pm["Credit"] ?: 0.0
            val picklists       = data.picklists ?: emptyList()

            // A: total billed value of all items (delivered + failed)
            val assignedAmt     = picklists.sumOf { it.netValue ?: 0.0 }

            // components of B
            val nonDeliveredAmt = picklists
                .filter { it.delivered == false }
                .sumOf { it.netValue ?: 0.0 }
            val netDelivered    = assignedAmt - nonDeliveredAmt
            // totalAmount includes credit, so compare directly against netDelivered
            val returnAmt       = maxOf(0.0, netDelivered - data.totalAmount)

            // B: Return + Non-delivered (combined deduction)
            val totalDeduction  = returnAmt + nonDeliveredAmt

            // C: A − B  (= totalAmount when there is no rounding gap)
            val netAfterDeduction = assignedAmt - totalDeduction

            // E: cash actually collected = totalAmount − credit (credit is not cash)
            val cashCollected   = data.totalAmount - creditAmt

            tvAssignedAmt.text    = formatCurrency(assignedAmt)
            tvReturnAmt.text      = "−${formatCurrency(totalDeduction)}"
            tvNetDelivered.text   = formatCurrency(netAfterDeduction)
            tvCreditAmt.text      = formatCurrency(creditAmt)
            tvTotalCollected.text = formatCurrency(cashCollected)

            // Payment break-up
            tvCash.text   = formatCurrency(pm["Cash"]          ?: 0.0)
            tvCheque.text = formatCurrency(pm["Cheque"]        ?: pm["Card"] ?: 0.0)
            tvUpi.text    = formatCurrency(pm["UPI"]           ?: 0.0)
            tvCard.text   = formatCurrency(pm["Bank Transfer"] ?: 0.0)
        }
    }

    // -------------------------------------------------------------------------
    // Helpers
    // -------------------------------------------------------------------------
    private fun toPicklistRows(details: List<DayEndPicklistDetailItem>?): List<DayEndPicklistRow> =
        details?.map { d ->
            DayEndPicklistRow(
                direId        = d.direId        ?: 0L,
                invoiceNo     = d.invoiceNo     ?: "",
                custDesc      = d.custDesc      ?: "",
                netValue      = d.netValue      ?: 0.0,
                delivered     = d.delivered,
                paymentAmount = d.paymentAmount,
                paymentModes  = d.paymentModes,
                reason        = d.reason
            )
        } ?: emptyList()

    private fun showLoading(isLoading: Boolean) {
        binding.progressLayout.visibility = if (isLoading) View.VISIBLE else View.GONE
        binding.contentLayout.visibility  = if (isLoading) View.GONE   else View.VISIBLE
    }

    private fun formatCurrency(amount: Double): String =
        NumberFormat.getCurrencyInstance(Locale("en", "IN")).format(amount)

    private fun millisToApiDate(millis: Long): String {
        val sdf = SimpleDateFormat("dd-MM-yyyy", Locale.getDefault())
        sdf.timeZone = TimeZone.getTimeZone("UTC")
        return sdf.format(Date(millis))
    }

    private fun formatDisplayDate(apiDate: String): String =
        try {
            val parse   = SimpleDateFormat("dd-MM-yyyy", Locale.getDefault())
            val display = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
            display.format(parse.parse(apiDate)!!)
        } catch (e: Exception) { apiDate }

    // -------------------------------------------------------------------------
    // Confirm Dialogs
    // -------------------------------------------------------------------------

    /** Rich confirm dialog shown before Day End submission — shows live summary */
    private fun showDayEndConfirmDialog(summary: DayEndSummary) {
        val dialog = Dialog(requireContext())
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        val view = LayoutInflater.from(requireContext())
            .inflate(R.layout.dialog_confirm, null)
        dialog.setContentView(view)
        dialog.window?.setLayout(
            (resources.displayMetrics.widthPixels * 0.88).toInt(),
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
        dialog.setCanceledOnTouchOutside(true)

        // Icon
        view.findViewById<View>(R.id.layoutDialogIcon)
            .setBackgroundColor(Color.parseColor("#15803D"))
        view.findViewById<TextView>(R.id.tvDialogIcon).text = "🏁"

        // Title + message
        view.findViewById<TextView>(R.id.tvDialogTitle).text   = "Submit Day End?"
        view.findViewById<TextView>(R.id.tvDialogMessage).text =
            "You are about to close today's shift.\nThis action cannot be undone."

        // Info card with summary rows
        view.findViewById<View>(R.id.layoutDialogInfo).visibility = View.VISIBLE
        view.findViewById<TextView>(R.id.tvInfoLabel1).text = "Total Orders"
        view.findViewById<TextView>(R.id.tvInfoValue1).text = summary.total.toString()
        view.findViewById<TextView>(R.id.tvInfoLabel2).text = "Delivered / Failed"
        view.findViewById<TextView>(R.id.tvInfoValue2).text =
            "${summary.delivered}  ✅  /  ${summary.failed}  ❌"
        view.findViewById<TextView>(R.id.tvInfoLabel3).text = "Total Collected"
        view.findViewById<TextView>(R.id.tvInfoValue3).text = formatCurrency(summary.totalAmount)

        // Buttons
        val btnConfirm = view.findViewById<Button>(R.id.btnDialogConfirm)
        btnConfirm.text = "Submit"
        btnConfirm.setBackgroundResource(R.drawable.bg_success_btn)
        btnConfirm.setOnClickListener {
            dialog.dismiss()
            viewModel.createDayEnd(summary.totalAmount)
        }
        view.findViewById<Button>(R.id.btnDialogCancel)
            .setOnClickListener { dialog.dismiss() }

        dialog.show()
    }

    companion object {
        private fun todayDate(): String =
            SimpleDateFormat("dd-MM-yyyy", Locale.getDefault()).format(Date())

        fun newInstance(deliveryId: Int) = DayEndFragment().apply {
            arguments = Bundle().apply { putInt("delivery_id", deliveryId) }
        }
    }
}

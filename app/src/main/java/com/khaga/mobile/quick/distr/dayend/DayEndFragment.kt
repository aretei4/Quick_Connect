package com.khaga.mobile.quick.distr.dayend



import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.google.android.material.datepicker.CalendarConstraints
import com.google.android.material.datepicker.DateValidatorPointBackward
import com.google.android.material.datepicker.MaterialDatePicker
import com.khaga.mobile.quick.api.RetrofitClient
import com.khaga.mobile.quick.databinding.FragmentDayEndBinding

import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

class DayEndFragment : Fragment() {

    private var _binding: FragmentDayEndBinding? = null
    private val binding get() = _binding!!

    private lateinit var viewModel: DayEndViewModel
    private var currentSummary: DayEndSummary? = null

    // -------------------------------------------------------------------------
    // Lifecycle
    // -------------------------------------------------------------------------
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDayEndBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupViewModel()
        observeSummary()
        observeCreate()

        binding.layoutDatePicker.setOnClickListener { showDatePicker() }
        binding.btnEndShift.setOnClickListener { onEndShiftClicked() }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    // -------------------------------------------------------------------------
    // ViewModel
    // -------------------------------------------------------------------------
    private fun setupViewModel() {
        val repository = DayEndRepository(RetrofitClient.api)
        val factory    = DayEndViewModelFactory(repository)
        viewModel      = ViewModelProvider(this, factory)[DayEndViewModel::class.java]

        val deliveryId = arguments?.getInt(ARG_DELIVERY_ID, 0) ?: 0
        viewModel.fetchSummary()  // uses today's date by default

        // Show today's date label immediately
        binding.tvSelectedDate.text = formatDisplayDate(getTodayDate())
    }

    // -------------------------------------------------------------------------
    // Date Picker
    // -------------------------------------------------------------------------
    private fun showDatePicker() {
        // Constrain selection to today and earlier (no future dates)
        val constraints = CalendarConstraints.Builder()
            .setValidator(DateValidatorPointBackward.now())
            .build()

        val picker = MaterialDatePicker.Builder.datePicker()
            .setTitleText("Select date")
            .setSelection(MaterialDatePicker.todayInUtcMilliseconds())
            .setCalendarConstraints(constraints)
            .build()

        picker.addOnPositiveButtonClickListener { millis ->
            val selectedDate = millisToApiDate(millis)
            binding.tvSelectedDate.text = formatDisplayDate(selectedDate)
            viewModel.fetchSummary(
                date       = selectedDate
              //  deliveryId = arguments?.getInt(ARG_DELIVERY_ID, 0) ?: 0
            )
        }

        picker.show(parentFragmentManager, "DAY_END_DATE_PICKER")
    }

    // -------------------------------------------------------------------------
    // Observe GET summary
    // -------------------------------------------------------------------------
    private fun observeSummary() {
        viewModel.summaryState.observe(viewLifecycleOwner) { state ->
            when (state) {
                is Resource.Loading -> showLoading(true)

                is Resource.Success -> {
                    showLoading(false)
                    currentSummary = state.data
                    populateViews(state.data)
                }

                is Resource.Error -> {
                    showLoading(false)
                    Toast.makeText(requireContext(), state.message, Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    // -------------------------------------------------------------------------
    // Observe POST dayend/create
    // -------------------------------------------------------------------------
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
                    val msg = state.data.message
                        ?.takeIf { it.isNotBlank() }
                        ?: "Day-end submitted successfully ✅"
                    Toast.makeText(requireContext(), msg, Toast.LENGTH_LONG).show()
                }

                is Resource.Error -> {
                    binding.btnEndShift.isEnabled = true
                    binding.btnEndShift.text      = "Submit Day End"
                    val errMsg = state.message.takeIf { it.isNotBlank() } ?: "Submission failed"
                    Toast.makeText(requireContext(), errMsg, Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    // -------------------------------------------------------------------------
    // Button — POST dayend/create
    // -------------------------------------------------------------------------
    private fun onEndShiftClicked() {
        val summary = currentSummary
        if (summary == null) {
            Toast.makeText(requireContext(), "Summary not loaded yet", Toast.LENGTH_SHORT).show()
            return
        }
        viewModel.createDayEnd(totalAmount = summary.totalAmount)
    }

    // -------------------------------------------------------------------------
    // Populate UI
    // -------------------------------------------------------------------------
    private fun populateViews(data: DayEndSummary) {
        with(binding) {
            tvTotalOrders.text = data.total.toString()
            tvDelivered.text   = data.delivered.toString()
            tvFailed.text      = data.failed.toString()
            tvTotalPay.text    = formatCurrency(data.totalAmount)

            val pm = data.amountByPaymentMode
            tvCash.text   = formatCurrency(pm["Cash"]   ?: 0.0)
            tvUpi.text    = formatCurrency(pm["UPI"]    ?: 0.0)
            tvCheque.text = formatCurrency(pm["Cheque"] ?: 0.0)
            tvCard.text   = formatCurrency(pm["Card"]   ?: 0.0)
            tvCredit.text = formatCurrency(pm["Credit"] ?: 0.0)
        }
    }

    // -------------------------------------------------------------------------
    // Helpers
    // -------------------------------------------------------------------------
    private fun showLoading(isLoading: Boolean) {
        binding.progressLayout.visibility = if (isLoading) View.VISIBLE else View.GONE
        binding.contentLayout.visibility  = if (isLoading) View.GONE   else View.VISIBLE
    }

    private fun formatCurrency(amount: Double): String =
        NumberFormat.getCurrencyInstance(Locale("en", "IN")).format(amount)

    /** Converts MaterialDatePicker UTC millis → "dd-MM-yyyy" for the API */
    private fun millisToApiDate(millis: Long): String {
        val sdf = SimpleDateFormat("dd-MM-yyyy", Locale.getDefault())
        sdf.timeZone = TimeZone.getTimeZone("UTC")
        return sdf.format(Date(millis))
    }

    /** "dd-MM-yyyy" → "17 Apr 2026" for display in the UI */
    private fun formatDisplayDate(apiDate: String): String {
        return try {
            val parse   = SimpleDateFormat("dd-MM-yyyy", Locale.getDefault())
            val display = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
            display.format(parse.parse(apiDate)!!)
        } catch (e: Exception) {
            apiDate
        }
    }

    private fun getTodayDate(): String {
        val sdf = SimpleDateFormat("dd-MM-yyyy", Locale.getDefault())
        return sdf.format(Date())
    }

    // -------------------------------------------------------------------------
    // Companion
    // -------------------------------------------------------------------------
    companion object {
        private const val ARG_DELIVERY_ID = "delivery_id"

        fun newInstance(deliveryId: Int): DayEndFragment {
            return DayEndFragment().apply {
                arguments = Bundle().apply {
                    putInt(ARG_DELIVERY_ID, deliveryId)
                }
            }
        }
    }
}
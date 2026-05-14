package com.khaga.mobile.quick.distr

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Color
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.KeyEvent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.khaga.mobile.quick.R
import com.khaga.mobile.quick.api.model.DeliveryStatusRequest
import com.khaga.mobile.quick.databinding.FragmentPicklistDetailsBinding
import com.khaga.mobile.quick.distr.Constants_Distr.DELIVEREY_ID

class PicklistDetailsFragment : Fragment() {

    private var _binding: FragmentPicklistDetailsBinding? = null
    private val binding get() = _binding!!
    private val viewModel: PicklistDetailsViewModel by viewModels()

    private var picklistNo: String? = null
    private var custDesc: String? = null
    private var mobile: String? = "9876543210"
    private var netValue: Double? = null
    private var selectedPaymentMode: String = ""
    private var generatedOtp: String? = "1234"
    private var selectedReason: String = ""
    private var custLat = 0.0
    private var custLon = 0.0

    private val permissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { result ->
            val granted = result[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                    result[Manifest.permission.ACCESS_COARSE_LOCATION] == true
            if (granted) viewModel.fetchLocation(requireContext())
            else Toast.makeText(requireContext(), "Location permission denied", Toast.LENGTH_SHORT).show()
        }

    // All payment chips in order
    private val chipEntries get() = listOf(
        binding.chipCash          to "Cash",
        binding.chipCard          to "Card",
        binding.chipUpi           to "UPI",
        binding.chipAccountTransfer to "Bank Transfer",
        binding.chipCredit        to "Credit"
    )

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPicklistDetailsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Update toolbar subtitle
        (activity as? AppCompatActivity)?.supportActionBar?.subtitle = "Delivery Details"

        // Read arguments
        picklistNo = arguments?.getString("picklistNo")
        custDesc   = arguments?.getString("custDesc")
        netValue   = arguments?.getDouble("netValue", 0.0)
        mobile     = arguments?.getString("mobile") ?: mobile

        // Bind order info card — clean format (no prefix labels)
        binding.txtPicklistNo.text = picklistNo ?: ""
        binding.txtCustDesc.text   = custDesc ?: ""
        binding.txtNetValue.text   = "₹${netValue ?: 0.0}"

        // Default: Delivered selected → show payment section
        binding.layoutPaymentDetails.visibility = View.VISIBLE
        binding.layoutNonDelivery.visibility    = View.GONE
        prefillAmount()

        setupDeliveryToggle()
        setupPaymentChips()
        setupOtpBoxes()
        setupReasonSpinner()
        setupObservers()
        setupListeners()
        checkLocationPermission()

        viewModel.locationData.observe(viewLifecycleOwner) { loc ->
            loc?.let { custLat = it.first; custLon = it.second }
        }
    }

    // -------------------------------------------------------------------------
    // Delivery toggle
    // -------------------------------------------------------------------------
    private fun setupDeliveryToggle() {
        binding.radioGroupDelivery.setOnCheckedChangeListener { _, checkedId ->
            when (checkedId) {
                binding.radioDelivered.id -> {
                    binding.layoutPaymentDetails.visibility = View.VISIBLE
                    binding.layoutNonDelivery.visibility    = View.GONE
                    prefillAmount()
                }
                binding.radioNotDelivered.id -> {
                    binding.layoutPaymentDetails.visibility = View.GONE
                    binding.layoutNonDelivery.visibility    = View.VISIBLE
                }
            }
        }
    }

    // -------------------------------------------------------------------------
    // Payment chips
    // -------------------------------------------------------------------------
    private fun setupPaymentChips() {
        chipEntries.forEach { (chip, mode) ->
            chip.setOnClickListener { selectPaymentChip(chip, mode) }
        }
    }

    private fun selectPaymentChip(selected: TextView, mode: String) {
        selectedPaymentMode = mode
        chipEntries.forEach { (chip, _) ->
            if (chip === selected) {
                chip.setBackgroundResource(R.drawable.bg_chip_payment_sel)
                chip.setTextColor(Color.WHITE)
            } else {
                chip.setBackgroundResource(R.drawable.bg_chip_payment)
                chip.setTextColor(ContextCompat.getColor(requireContext(), R.color.qc_primary))
            }
        }
    }

    // -------------------------------------------------------------------------
    // OTP 4-box auto-advance
    // -------------------------------------------------------------------------
    private fun setupOtpBoxes() {
        val boxes = listOf(binding.etOtp1, binding.etOtp2, binding.etOtp3, binding.etOtp4)
        boxes.forEachIndexed { index, editText ->
            editText.addTextChangedListener(object : TextWatcher {
                override fun afterTextChanged(s: Editable?) {
                    if (s?.length == 1 && index < boxes.size - 1) boxes[index + 1].requestFocus()
                }
                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            })
            editText.setOnKeyListener { _, keyCode, event ->
                if (event.action == KeyEvent.ACTION_DOWN && keyCode == KeyEvent.KEYCODE_DEL
                    && editText.text.isEmpty() && index > 0) {
                    boxes[index - 1].requestFocus()
                    boxes[index - 1].text.clear()
                    true
                } else false
            }
        }
    }

    // -------------------------------------------------------------------------
    // Reason spinner (non-delivery)
    // -------------------------------------------------------------------------
    private fun setupReasonSpinner() {
        val reasons = listOf("Select Reason", "Customer not available", "Address not found", "Payment issue", "Other")
        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, reasons)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerReason.adapter = adapter
        binding.spinnerReason.setOnItemSelectedListener(object :
            android.widget.AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: android.widget.AdapterView<*>?, view: View?, position: Int, id: Long) {
                selectedReason = reasons[position]
            }
            override fun onNothingSelected(parent: android.widget.AdapterView<*>?) {}
        })
    }

    // -------------------------------------------------------------------------
    // Button listeners
    // -------------------------------------------------------------------------
    private fun setupListeners() {
        // Back to list
        binding.tvBackToList.setOnClickListener {
            parentFragmentManager.popBackStack()
        }

        // Send OTP
        binding.btnSendOtp.setOnClickListener {
            picklistNo?.let { viewModel.sendOtp(it, mobile ?: "") }
        }

        // Confirm Delivery
        binding.btnConfirmDelivery.setOnClickListener {
            val paymentAmount = binding.edtPaymentAmount.text.toString().trim()
            val otpInput = "${binding.etOtp1.text}${binding.etOtp2.text}" +
                           "${binding.etOtp3.text}${binding.etOtp4.text}"

            if (paymentAmount.isEmpty()) {
                Toast.makeText(requireContext(), "Please enter payment amount", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (selectedPaymentMode.isEmpty()) {
                Toast.makeText(requireContext(), "Please select a payment mode", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (otpInput != generatedOtp) {
                Toast.makeText(requireContext(), "Invalid OTP ❌", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val req = DeliveryStatusRequest(
                DELIVEREY_ID, picklistNo ?: "",
                paymentAmount.toDouble(), selectedPaymentMode,
                false, true, null, custLat, custLon
            )
            viewModel.updateDeliveryStatus(req)
        }

        // Submit Non-Delivery Reason
        binding.btnSubmitReason.setOnClickListener {
            if (selectedReason == "Select Reason") {
                Toast.makeText(requireContext(), "Please select a reason", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val req = DeliveryStatusRequest(
                DELIVEREY_ID, picklistNo ?: "",
                0.0, "", false, false, selectedReason, custLat, custLon
            )
            viewModel.updateDeliveryStatus(req)
        }
    }

    // -------------------------------------------------------------------------
    // Observers
    // -------------------------------------------------------------------------
    private fun setupObservers() {
        viewModel.otpResponse.observe(viewLifecycleOwner) { response ->
            if (response?.success == true) {
                generatedOtp = response.otp
                binding.etOtp1.requestFocus()
                Toast.makeText(requireContext(), "OTP Sent ✅", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(requireContext(), "Failed to send OTP", Toast.LENGTH_SHORT).show()
            }
        }

        viewModel.deliveryResponse.observe(viewLifecycleOwner) { response ->
            if (response?.success == true) {
                Toast.makeText(requireContext(), "Details Saved ✅", Toast.LENGTH_SHORT).show()
                parentFragmentManager.popBackStack()
            } else {
                Toast.makeText(requireContext(), "Failed: ${response?.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    // -------------------------------------------------------------------------
    // Helpers
    // -------------------------------------------------------------------------
    private fun prefillAmount() {
        if (binding.edtPaymentAmount.text.isNullOrEmpty()) {
            val amount = netValue ?: 0.0
            binding.edtPaymentAmount.setText(
                if (amount == amount.toLong().toDouble()) amount.toLong().toString()
                else amount.toString()
            )
        }
    }

    private fun checkLocationPermission() {
        val fine   = Manifest.permission.ACCESS_FINE_LOCATION
        val coarse = Manifest.permission.ACCESS_COARSE_LOCATION
        val hasFine   = ContextCompat.checkSelfPermission(requireContext(), fine)   == PackageManager.PERMISSION_GRANTED
        val hasCoarse = ContextCompat.checkSelfPermission(requireContext(), coarse) == PackageManager.PERMISSION_GRANTED
        if (hasFine && hasCoarse) viewModel.fetchLocation(requireContext())
        else permissionLauncher.launch(arrayOf(fine, coarse))
    }

    override fun onDestroyView() {
        super.onDestroyView()
        (activity as? AppCompatActivity)?.supportActionBar?.subtitle = null
        _binding = null
    }
}

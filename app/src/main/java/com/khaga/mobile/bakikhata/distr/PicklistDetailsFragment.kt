package com.khaga.mobile.bakikhata.distr



import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.RadioGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.khaga.mobile.bakikhata.api.model.DeliveryStatusRequest
import com.khaga.mobile.bakikhata.databinding.FragmentPicklistDetailsBinding
import com.khaga.mobile.bakikhata.distr.Constants_Distr.DELIVEREY_ID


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

            if (granted) {
                viewModel.fetchLocation(requireContext())
            } else {
                Toast.makeText(requireContext(), "Location permission denied", Toast.LENGTH_SHORT).show()
            }
        }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentPicklistDetailsBinding.inflate(inflater, container, false)

        picklistNo = arguments?.getString("picklistNo")
        custDesc = arguments?.getString("custDesc")
        netValue = arguments?.getDouble("netValue", 0.0)

        binding.txtPicklistNo.text = "Picklist No: $picklistNo"
        binding.txtCustDesc.text = "Customer: $custDesc"
        binding.txtNetValue.text = "Net Value: ₹$netValue"

        setupPaymentModeSpinner()
        setupReasonSpinner()
        setupObservers()
        setupListeners()
        checkLocationPermission()
        viewModel.locationData.observe(viewLifecycleOwner) { loc ->
            loc?.let {
                custLat = it.first
                custLon = it.second
            }
        }
        return binding.root
    }

    private fun setupPaymentModeSpinner() {
        val paymentModes = listOf("Select Mode", "Cash", "UPI", "Card", "Bank Transfer","Credit")
        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, paymentModes)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerPaymentMode.adapter = adapter
        binding.spinnerPaymentMode.setOnItemSelectedListener(object :
            android.widget.AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: android.widget.AdapterView<*>?, view: View?, position: Int, id: Long) {
                selectedPaymentMode = paymentModes[position]
            }
            override fun onNothingSelected(parent: android.widget.AdapterView<*>?) {}
        })
    }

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

    private fun setupListeners() {
        binding.radioGroupDelivery.setOnCheckedChangeListener { _, checkedId ->
            when (checkedId) {
                binding.radioDelivered.id -> {
                    binding.layoutPaymentDetails.visibility = View.VISIBLE
                    binding.layoutNonDelivery.visibility = View.GONE
                }
                binding.radioNotDelivered.id -> {
                    binding.layoutPaymentDetails.visibility = View.GONE
                    binding.layoutNonDelivery.visibility = View.VISIBLE
                }
            }
        }

        binding.btnSendOtp.setOnClickListener {
            picklistNo?.let {
                viewModel.sendOtp(it, mobile ?: "")
            }
        }

        binding.btnConfirmDelivery.setOnClickListener {
            val paymentAmount = binding.edtPaymentAmount.text.toString()
            val otpInput = binding.edtOtp.text.toString()

            if (paymentAmount.isEmpty() || selectedPaymentMode == "Select Mode") {
                Toast.makeText(requireContext(), "Please fill payment details", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (otpInput != generatedOtp) {
                Toast.makeText(requireContext(), "Invalid OTP ❌", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val deReq = DeliveryStatusRequest(
                DELIVEREY_ID,
                picklistNo ?: "",
                paymentAmount.toDouble(),
                selectedPaymentMode,
                false,
                true,
                null,
                custLat,
                custLon)
            viewModel.updateDeliveryStatus(deReq)
        }

        binding.btnSubmitReason.setOnClickListener {
            if (selectedReason == "Select Reason") {
                Toast.makeText(requireContext(), "Select a reason", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val deReq = DeliveryStatusRequest(
                DELIVEREY_ID,
                picklistNo ?: "",
                0.0,
                "",
                false,
                false,
                selectedReason,
                custLat,
                custLon)
            viewModel.updateDeliveryStatus(deReq)
        }
    }

    private fun setupObservers() {
        viewModel.otpResponse.observe(viewLifecycleOwner) { response ->
            if (response?.success!!) {
                generatedOtp = response.otp
                Toast.makeText(requireContext(), "OTP Sent: ${response.otp}", Toast.LENGTH_LONG).show()
            } else {

                Toast.makeText(requireContext(), "Failed to send OTP", Toast.LENGTH_SHORT).show()
            }
        }

        viewModel.deliveryResponse.observe(viewLifecycleOwner) { response ->
            if (response?.success!!) {
                Toast.makeText(requireContext(), "Details Saved ✅", Toast.LENGTH_LONG).show()
                parentFragmentManager.popBackStack()
            } else {
                Toast.makeText(requireContext(), "Failed to save"+response.message, Toast.LENGTH_SHORT).show()
            }
        }
    }
    private fun checkLocationPermission() {
        val fine = Manifest.permission.ACCESS_FINE_LOCATION
        val coarse = Manifest.permission.ACCESS_COARSE_LOCATION

        val hasFine = ContextCompat.checkSelfPermission(requireContext(), fine) ==
                PackageManager.PERMISSION_GRANTED
        val hasCoarse = ContextCompat.checkSelfPermission(requireContext(), coarse) ==
                PackageManager.PERMISSION_GRANTED

        if (hasFine && hasCoarse) {
            viewModel.fetchLocation(requireContext())
        } else {
            permissionLauncher.launch(arrayOf(fine, coarse))
        }
    }
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

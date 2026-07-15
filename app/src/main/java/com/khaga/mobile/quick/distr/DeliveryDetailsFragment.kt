package com.khaga.mobile.quick.distr

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.KeyEvent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.app.Dialog
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.view.Window
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.khaga.mobile.quick.R
import com.khaga.mobile.quick.api.model.DeliveryStatusRequest
import com.khaga.mobile.quick.api.model.PaymentModeEntry
import com.khaga.mobile.quick.api.model.ReturnItemDto
import com.khaga.mobile.quick.api.model.ReturnRequest
import com.khaga.mobile.quick.databinding.FragmentDeliveryDetailsBinding
import com.khaga.mobile.quick.distr.Constants_Distr.DELIVEREY_ID
import java.text.NumberFormat
import java.util.Locale

/**
 * Handles three delivery flows:
 *   FULL_ND  – full non-delivery: Step 0 (Yes + Full + Reason) → submitReturn(ndType=full)
 *   PARTIAL  – partial delivery:  Step 0 → Step 1 (items) → Step 2 (payment) → Step 3 (OTP)
 *                                 → submitReturn + updateDeliveryStatus
 *   NO_RETURN – normal delivery:  Step 0 (No) → Step 2 (payment) → Step 3 (OTP)
 *                                 → updateDeliveryStatus
 */
class DeliveryDetailsFragment : Fragment() {

    // ── Binding & ViewModel ──────────────────────────────────────────────────
    private var _binding: FragmentDeliveryDetailsBinding? = null
    private val binding get() = _binding!!
    private val viewModel: PicklistDetailsViewModel by viewModels()

    // ── Order data ───────────────────────────────────────────────────────────
    private var direId: Long = 0L
    private var invoiceNo: String = ""
    private var picklistNo: String? = null
    private var custDesc: String? = null
    private var customerNo: String = ""
    private var mobile: String = ""
    private var netValue: Double? = null
    private var custLat = 0.0
    private var custLon = 0.0

    // ── Flow state ───────────────────────────────────────────────────────────
    private var currentStep = 0
    private var hasReturn: Boolean? = null   // null=not chosen
    private var ndType: String = ""          // "full" | "partial" | ""
    private var partialMode: String = ""     // "amt" | "detail" | ""
    private val STEP_LABELS = listOf("Return", "Return Items", "Payment", "OTP & Confirm")

    // ── Payment state ────────────────────────────────────────────────────────
    private var selectedPaymentMode:  String = ""
    private var selectedPaymentMode2: String = ""
    private var generatedOtp: String? = "1234"
    private var selectedReason: String = ""
    private var resolvedPaymentModes: List<PaymentModeEntry>? = null

    private lateinit var returnItemAdapter: ReturnItemAdapter

    private val modeApiMap = mapOf(
        "Cash"          to "CASH",
        "Card / Cheque" to "CHEQUE",
        "UPI"           to "UPI",
        "Bank Transfer" to "BANK_TRANSFER",
        "Credit"        to "CREDIT"
    )
    private val placeholder = "-- Select Method --"
    private val modeLabels  get() = listOf(placeholder) + modeApiMap.keys.toList()

    private val permissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { result ->
            val granted = result[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                          result[Manifest.permission.ACCESS_COARSE_LOCATION] == true
            if (granted) viewModel.fetchLocation(requireContext())
            else toast("Location permission denied")
        }

    // ── Lifecycle ────────────────────────────────────────────────────────────

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDeliveryDetailsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        (activity as? AppCompatActivity)?.supportActionBar?.subtitle = "Delivery Details"

        loadArguments()
        bindCustomerCard()
        showStep(0)

        setupStep0ReturnDecision()
        setupStep1ReturnItems()
        setupStep2Payment()
        setupStep3Otp()
        setupObservers()
        checkLocationPermission()

        viewModel.locationData.observe(viewLifecycleOwner) { loc ->
            loc?.let { custLat = it.first; custLon = it.second }
        }
    }

    // ── Arguments & customer card ────────────────────────────────────────────

    private fun loadArguments() {
        direId     = arguments?.getLong("direId", 0L) ?: 0L
        invoiceNo  = arguments?.getString("invoiceNo") ?: ""
        picklistNo = arguments?.getString("picklistNo")
        custDesc   = arguments?.getString("custDesc")
        customerNo = arguments?.getString("customerNo") ?: ""
        mobile     = arguments?.getString("mobile") ?: ""
        netValue   = arguments?.getDouble("netValue", 0.0)
    }

    private fun bindCustomerCard() {
        binding.chipDetailDireId.text    = if (direId > 0) "DIR-$direId" else ""
        binding.chipDetailInvoiceNo.text = if (invoiceNo.isNotBlank()) "INV-$invoiceNo" else ""
        binding.txtCustDesc.text         = custDesc ?: ""
        binding.txtNetValue.text         = fmtAmount(netValue ?: 0.0)
    }

    // ── Step navigation ──────────────────────────────────────────────────────

    private fun showStep(step: Int) {
        currentStep = step
        binding.layoutStep0.visibility          = if (step == 0) View.VISIBLE else View.GONE
        binding.layoutStep1.visibility          = if (step == 1) View.VISIBLE else View.GONE
        binding.layoutPaymentDetails.visibility = if (step == 2) View.VISIBLE else View.GONE
        binding.layoutStep3.visibility          = if (step == 3) View.VISIBLE else View.GONE
        updateProgressCard()
    }

    private fun totalSteps(): Int = if (ndType == "partial") 4 else 3

    private fun displayStep(): Int = when {
        currentStep == 0 -> 1
        currentStep == 1 -> 2
        currentStep == 2 && ndType == "partial" -> 3
        currentStep == 2 -> 2
        else -> totalSteps()
    }

    private fun updateProgressCard() {
        val total   = totalSteps()
        val display = displayStep()
        val isDone  = currentStep >= 3 && display >= total
        binding.tvStepSubtitle.text       = "${STEP_LABELS.getOrElse(currentStep) { "" }} · Step $display of $total"
        binding.tvStepNumber.text         = if (isDone) "✓" else "$display"
        binding.circularProgress.max      = 100
        binding.circularProgress.progress = display * 100 / total
        binding.circularProgress.setIndicatorColor(
            if (isDone) 0xFF1D9E75.toInt() else 0xFF534AB7.toInt()
        )
    }

    // ══════════════════════════════════════════════════════════════════════════
    // Step 0 — Return decision
    // ══════════════════════════════════════════════════════════════════════════
    // • Yes + Full   → reason spinner → submitFullNonDelivery() (ends here)
    // • Yes + Partial → showStep(1)
    // • No           → prefillPaymentStep() → showStep(2)

    private fun setupStep0ReturnDecision() {
        binding.tvBackToList.setOnClickListener { parentFragmentManager.popBackStack() }

        binding.btnHasReturnYes.setOnClickListener {
            hasReturn = true
            highlightYesNo(yesSelected = true)
            binding.layoutYesNoRow.visibility     = View.GONE
            binding.layoutReturnChoice.visibility = View.VISIBLE
        }

        binding.btnHasReturnNo.setOnClickListener {
            hasReturn = false
            ndType = ""; selectedReason = ""
            highlightYesNo(yesSelected = false)
            binding.layoutYesNoRow.visibility     = View.VISIBLE
            binding.layoutReturnChoice.visibility = View.GONE
            binding.btnNextStep0.text = "Next →"
        }

        // "← Change" reverts type selection back to Yes/No row
        binding.tvChangeReturnChoice.setOnClickListener {
            hasReturn = null; ndType = ""; selectedReason = ""
            binding.layoutReturnChoice.visibility = View.GONE
            binding.layoutYesNoRow.visibility     = View.VISIBLE
            binding.btnHasReturnYes.setBackgroundResource(R.drawable.bg_nd_card_default)
            binding.btnHasReturnNo.setBackgroundResource(R.drawable.bg_nd_card_default)
            binding.btnNextStep0.text = "Next →"
            updateProgressCard()
        }

        binding.cardNdFull.setOnClickListener    { selectReturnType("full") }
        binding.cardNdPartial.setOnClickListener { selectReturnType("partial") }

        binding.btnNextStep0.setOnClickListener  { onStep0Next() }
    }

    private fun highlightYesNo(yesSelected: Boolean) {
        binding.btnHasReturnYes.setBackgroundResource(
            if (yesSelected) R.drawable.bg_nd_card_full_selected else R.drawable.bg_nd_card_default
        )
        binding.btnHasReturnNo.setBackgroundResource(
            if (!yesSelected) R.drawable.bg_nd_card_no_selected else R.drawable.bg_nd_card_default
        )
    }

    private fun selectReturnType(type: String) {
        ndType = type
        val isPartial = type == "partial"
        with(binding.cardNdFull) {
            setCardBackgroundColor(if (!isPartial) 0xFFFAECE7.toInt() else 0xFFF8F8FC.toInt())
            strokeColor = if (!isPartial) 0xFFD85A30.toInt() else 0xFFE0E0EA.toInt()
        }
        with(binding.cardNdPartial) {
            setCardBackgroundColor(if (isPartial) 0xFFFFF8E6.toInt() else 0xFFF8F8FC.toInt())
            strokeColor = if (isPartial) 0xFFD4A017.toInt() else 0xFFE0E0EA.toInt()
        }
        binding.layoutNdDetails.visibility = View.VISIBLE
        if (isPartial) {
            binding.layoutNdReason.visibility    = View.GONE
            binding.layoutPartialHint.visibility = View.VISIBLE
            selectedReason = ""
            binding.btnNextStep0.text = "Next →"
            if (returnItemAdapter.itemCount == 0) returnItemAdapter.addRow()
        } else {
            binding.layoutNdReason.visibility    = View.VISIBLE
            binding.layoutPartialHint.visibility = View.GONE
            binding.btnNextStep0.text = "Submit Non-Delivery"
        }
        updateProgressCard()
    }

    private fun onStep0Next() {
        when {
            hasReturn == null               -> toast("Please select Yes or No")
            hasReturn == true && ndType.isEmpty() -> toast("Please select Full or Partial")
            ndType == "full" -> {
                if (selectedReason.isEmpty() || selectedReason == "Select Reason") {
                    toast("Please select a reason"); return
                }
                submitFullNonDelivery()
            }
            ndType == "partial" -> showStep(1)
            else -> { prefillPaymentStep(); showStep(2) }  // no return → payment
        }
    }

    /** Full non-delivery: mark delivered=false with reason via delivery-status API. */
    private fun submitFullNonDelivery() {
        viewModel.updateDeliveryStatus(DeliveryStatusRequest(
            delivery_id  = DELIVEREY_ID,
            direId       = direId,
            paymentModes = emptyList(),
            otp          = false,
            delivered    = false,
            reason       = selectedReason,
            lat          = custLat,
            lon          = custLon
        ))
    }

    // ══════════════════════════════════════════════════════════════════════════
    // Step 1 — Return items  (partial delivery only)
    // ══════════════════════════════════════════════════════════════════════════

    private fun setupStep1ReturnItems() {
        returnItemAdapter = ReturnItemAdapter { total ->
            val fmt = fmtAmount(total)
            binding.tvTotalReturnAmt.text       = fmt
            binding.tvTotalReturnAmtBanner.text = fmt
        }
        binding.rvReturnItems.apply {
            layoutManager            = LinearLayoutManager(requireContext())
            adapter                  = returnItemAdapter
            isNestedScrollingEnabled = false
        }

        val reasons = listOf(
            "Select Reason", "Customer not available", "Address not found",
            "Customer refused delivery", "Payment not ready",
            "Damaged goods", "Wrong item", "Other"
        )
        val reasonAdapter = ArrayAdapter(requireContext(), R.layout.item_spinner_selected, reasons)
        reasonAdapter.setDropDownViewResource(R.layout.item_spinner_dropdown)
        binding.spinnerReason.adapter = reasonAdapter
        binding.spinnerReason.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, v: View?, pos: Int, id: Long) {
                selectedReason = reasons[pos]
                val showHint = ndType == "partial" && selectedReason.isNotEmpty() && selectedReason != "Select Reason"
                binding.layoutPartialHint.visibility = if (showHint) View.VISIBLE else View.GONE
                if (showHint) binding.tvReasonTag.text = selectedReason
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        binding.cardReturnModeAmt.setOnClickListener    { selectPartialMode("amt") }
        binding.cardReturnModeDetail.setOnClickListener { selectPartialMode("detail") }
        binding.btnAddReturnRow.setOnClickListener      { returnItemAdapter.addRow() }
        binding.btnBackStep1.setOnClickListener         { partialMode = ""; showStep(0) }
        binding.btnNextStep1.setOnClickListener         { onStep1Next() }
    }

    private fun selectPartialMode(mode: String) {
        partialMode = mode
        val isAmt = mode == "amt"

        // Mode card highlight
        binding.cardReturnModeAmt.setCardBackgroundColor(
            if (isAmt) 0xFFEEEDFE.toInt() else 0xFFF8F8FC.toInt())
        binding.cardReturnModeAmt.strokeColor =
            if (isAmt) 0xFF534AB7.toInt() else 0xFFE0E0EA.toInt()
        binding.cardReturnModeDetail.setCardBackgroundColor(
            if (!isAmt) 0xFFFFF8E6.toInt() else 0xFFF8F8FC.toInt())
        binding.cardReturnModeDetail.strokeColor =
            if (!isAmt) 0xFFD4A017.toInt() else 0xFFE0E0EA.toInt()

        binding.layoutReturnAmtOnly.visibility   = if (isAmt)  View.VISIBLE else View.GONE
        binding.layoutReturnDetailMode.visibility = if (!isAmt) View.VISIBLE else View.GONE

        if (!isAmt && returnItemAdapter.itemCount == 0) returnItemAdapter.addRow()

        // Update header total label
        if (isAmt) {
            binding.tvTotalReturnAmt.text = "₹0.00"
            binding.etReturnAmtOnly.setText("")
        }
        updateAmtOnlyNote()
    }

    private fun updateAmtOnlyNote() {
        val net = netValue ?: 0.0
        binding.tvReturnAmtNote.text = "Max: ${fmtAmount(net)}"
    }

    private fun onStep1Next() {
        val net = netValue ?: 0.0
        when (partialMode) {
            "" -> { toast("Select Amount only or Add return details"); return }
            "amt" -> {
                val amt = binding.etReturnAmtOnly.text.toString().toDoubleOrNull() ?: 0.0
                when {
                    amt <= 0    -> toast("Enter a return amount")
                    amt > net   -> toast("Return amount (${fmtAmount(amt)}) cannot exceed net value (${fmtAmount(net)})")
                    else        -> { prefillPaymentStep(); showStep(2) }
                }
            }
            else -> {
                val returnTotal = returnItemAdapter.getReturnTotal()
                when {
                    returnTotal <= 0  -> toast("Please enter return amounts")
                    returnTotal > net -> toast("Return amount (${fmtAmount(returnTotal)}) cannot exceed net value (${fmtAmount(net)})")
                    else              -> { prefillPaymentStep(); showStep(2) }
                }
            }
        }
    }

    // ══════════════════════════════════════════════════════════════════════════
    // Step 2 — Payment  (shared by partial & no-return flows)
    // ══════════════════════════════════════════════════════════════════════════

    private fun setupStep2Payment() {
        setupPaymentModeSpinner()
        setupPaymentMode2Spinner()
        setupAmountWatcher()

        binding.btnBackStep2.setOnClickListener {
            showStep(if (ndType == "partial") 1 else 0)
        }
        binding.btnSendOtp.setOnClickListener { onSendOtp() }

        binding.btnAddPaymentMethod.setOnClickListener {
            binding.layoutSecondPayment.visibility = View.VISIBLE
            binding.btnAddPaymentMethod.visibility = View.GONE
            updateSendOtpState()
        }
        binding.btnRemoveSecondPayment.setOnClickListener {
            binding.layoutSecondPayment.visibility = View.GONE
            val entered   = binding.edtPaymentAmount.text.toString().toDoubleOrNull() ?: 0.0
            val remaining = netPayable() - entered
            if (remaining > 0.01 && entered > 0) binding.btnAddPaymentMethod.visibility = View.VISIBLE
            updateSendOtpState()
        }
    }

    private fun prefillPaymentStep() {
        val net         = netValue ?: 0.0
        val returnTotal = when {
            ndType != "partial" -> 0.0
            partialMode == "amt" -> binding.etReturnAmtOnly.text.toString().toDoubleOrNull() ?: 0.0
            else -> returnItemAdapter.getReturnTotal()
        }
        val payable     = maxOf(0.0, net - returnTotal)
        binding.tvPaySummaryNetValue.text   = fmtAmount(net)
        binding.layoutReturnAmtRow.visibility = if (returnTotal > 0) View.VISIBLE else View.GONE
        if (returnTotal > 0) binding.tvPaySummaryReturnAmt.text = "− ${fmtAmount(returnTotal)}"
        binding.tvPaySummaryNetPayable.text = fmtAmount(payable)
        if (binding.edtPaymentAmount.text.isNullOrEmpty()) {
            binding.edtPaymentAmount.setText(
                if (payable == payable.toLong().toDouble()) payable.toLong().toString()
                else payable.toString()
            )
        }
        updateSendOtpState()
    }

    private fun onSendOtp() {
        val entered = binding.edtPaymentAmount.text.toString().toDoubleOrNull() ?: 0.0
        val net     = netPayable()
        if (entered <= 0) { toast("Enter payment amount"); return }
        if (entered > net + 0.005) {
            toast("Amount (${fmtAmount(entered)}) exceeds net payable (${fmtAmount(net)})"); return
        }
        val remaining = net - entered
        resolvedPaymentModes = if (binding.layoutSecondPayment.visibility == View.VISIBLE && remaining > 0.01)
            buildPaymentModes(entered, remaining) else null

        // Always confirm/update mobile before sending OTP
        showUpdateMobileDialog { proceedSendOtp() }
    }

    private fun isValidMobile(number: String): Boolean =
        number.length == 10 && number[0].digitToInt() in 6..9 && number.all { it.isDigit() }

    private fun proceedSendOtp() {
        lockAmountField()
        populateOtpSummary()
        picklistNo?.let { viewModel.sendOtp(it, mobile) }
    }

    private fun showUpdateMobileDialog(onUpdated: () -> Unit) {
        val dialog = Dialog(requireContext())
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        val view = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_update_mobile, null)
        dialog.setContentView(view)
        dialog.window?.setLayout(
            (resources.displayMetrics.widthPixels * 0.90).toInt(),
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
        dialog.setCanceledOnTouchOutside(false)

        val etMobile    = view.findViewById<EditText>(R.id.etUpdateMobile)
        val btnUpdate   = view.findViewById<android.widget.Button>(R.id.btnUpdateMobile)
        val btnCancel   = view.findViewById<android.widget.Button>(R.id.btnCancelMobile)
        val tvCurrent   = view.findViewById<TextView>(R.id.tvCurrentMobile)
        val originalMobile = mobile

        tvCurrent.text = when {
            mobile.isBlank()       -> "No mobile number on file"
            !isValidMobile(mobile) -> "Current: $mobile  (invalid — please correct)"
            else                   -> "Mobile: $mobile"
        }
        // Pre-fill with existing number so user can edit in place
        if (mobile.isNotBlank()) etMobile.setText(mobile)

        // Label: "Confirm & Send OTP" when already valid, "Save & Send OTP" otherwise
        btnUpdate.text = if (isValidMobile(mobile)) "Confirm & Send OTP" else "Save & Send OTP"

        btnCancel.setOnClickListener { dialog.dismiss() }

        btnUpdate.setOnClickListener {
            val newMobile = etMobile.text.toString().trim()
            if (!isValidMobile(newMobile)) {
                etMobile.error = "Enter a valid 10-digit mobile number"
                return@setOnClickListener
            }
            mobile = newMobile
            dialog.dismiss()

            // Save to backend only if the number actually changed
            if (newMobile != originalMobile && customerNo.isNotBlank()) {
                viewModel.updateCustomerMobile(
                    customerNo = customerNo,
                    custDesc   = custDesc ?: "",
                    mobile     = newMobile,
                    lat        = custLat,
                    lon        = custLon
                )
            }
            onUpdated()
        }

        dialog.show()
    }

    // ══════════════════════════════════════════════════════════════════════════
    // Step 3 — OTP & Confirm
    // ══════════════════════════════════════════════════════════════════════════

    private fun setupStep3Otp() {
        setupOtpBoxes()
        binding.btnBackStep3.setOnClickListener    { unlockAmountField(); showStep(2) }
        binding.btnConfirmDelivery.setOnClickListener { onConfirmDelivery() }
    }

    private fun onConfirmDelivery() {
        val otpInput = "${binding.etOtp1.text}${binding.etOtp2.text}" +
                       "${binding.etOtp3.text}${binding.etOtp4.text}"
        val expected = generatedOtp?.trim()
        if (otpInput.length < 4 || expected.isNullOrEmpty() || otpInput != expected) {
            toast("Invalid OTP ❌"); return
        }
        when (ndType) {
            "partial" -> submitPartialDelivery()
            else      -> submitNormalDelivery()
        }
    }

    // ══════════════════════════════════════════════════════════════════════════
    // Flow submissions
    // ══════════════════════════════════════════════════════════════════════════

    /** Partial delivery: save return items + record payment for delivered portion. */
    private fun submitPartialDelivery() {
        val itemDtos = if (partialMode == "amt") {
            val amt = binding.etReturnAmtOnly.text.toString().toDoubleOrNull() ?: 0.0
            listOf(ReturnItemDto(
                serial    = "",
                desc      = "",
                billQty   = 0.0,
                billAmt   = 0.0,
                returnQty = 0.0,
                returnAmt = amt,
                reason    = ""
            ))
        } else {
            returnItemAdapter.getItems().map { row ->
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
        }
        viewModel.submitReturn(ReturnRequest(
            deliveryId = DELIVEREY_ID,
            direId     = direId,
            ndType     = if (partialMode == "amt") "pamt" else "partial",
            reason     = "partial",
            items      = itemDtos
        ))
        val modes = resolvedPaymentModes ?: listOf(buildPrimaryEntry(
            binding.edtPaymentAmount.text.toString().toDoubleOrNull() ?: 0.0
        ))
        viewModel.updateDeliveryStatus(DeliveryStatusRequest(
            DELIVEREY_ID, direId, modes, false, true, null, custLat, custLon
        ))
    }

    /** Normal delivery (no returns): record payment only. */
    private fun submitNormalDelivery() {
        val modes = resolvedPaymentModes ?: listOf(buildPrimaryEntry(
            binding.edtPaymentAmount.text.toString().toDoubleOrNull() ?: 0.0
        ))
        viewModel.updateDeliveryStatus(DeliveryStatusRequest(
            DELIVEREY_ID, direId, modes, false, true, null, custLat, custLon
        ))
    }

    // ── Observers ────────────────────────────────────────────────────────────

    private fun setupObservers() {
        viewModel.otpResponse.observe(viewLifecycleOwner) { response ->
            if (response == null) return@observe
            if (response.success) {
                val otp = response.otp?.trim()
                if (otp.isNullOrEmpty()) {
                    unlockAmountField()
                    toast("OTP not received from server")
                    return@observe
                }
                generatedOtp = otp
                showStep(3)
                binding.etOtp1.requestFocus()
                toast("OTP Sent ✅")
            } else {
                unlockAmountField()
                toast("Failed to send OTP")
            }
        }

        // Partial only — show toast; deliveryResponse handles final navigation
        viewModel.returnResponse.observe(viewLifecycleOwner) { response ->
            if (response == null) return@observe
            if (response.success) {
                val label = buildString {
                    append("Partial Return Saved ✅")
                    response.dirId?.let { append("  |  Ref: $it") }
                }
                toast(label)
            } else {
                toast("Return failed: ${response.message}")
            }
        }

        // Full ND (delivered=false) + normal delivery + partial — final navigation
        viewModel.deliveryResponse.observe(viewLifecycleOwner) { response ->
            if (response == null) return@observe
            if (response.success == true) {
                toast("Saved ✅")
                parentFragmentManager.setFragmentResult("delivery_completed", Bundle())
                parentFragmentManager.popBackStack()
            } else {
                toast("Failed: ${response.message}")
            }
        }
    }

    // ── Payment spinners & fields ────────────────────────────────────────────

    private fun setupPaymentModeSpinner() {
        val adapter = ArrayAdapter(requireContext(), R.layout.item_spinner_selected, modeLabels)
        adapter.setDropDownViewResource(R.layout.item_spinner_dropdown)
        binding.spinnerPaymentMode.adapter = adapter
        binding.spinnerPaymentMode.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, v: View?, pos: Int, id: Long) {
                selectedPaymentMode = modeLabels[pos]
                updatePaymentFields(selectedPaymentMode, primary = true)
                updateSendOtpState()
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
    }

    private fun setupPaymentMode2Spinner() {
        val adapter = ArrayAdapter(requireContext(), R.layout.item_spinner_selected, modeLabels)
        adapter.setDropDownViewResource(R.layout.item_spinner_dropdown)
        binding.spinnerPaymentMode2.adapter = adapter
        binding.spinnerPaymentMode2.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, v: View?, pos: Int, id: Long) {
                selectedPaymentMode2 = modeLabels[pos]
                updatePaymentFields(selectedPaymentMode2, primary = false)
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
    }

    private fun updatePaymentFields(mode: String, primary: Boolean) {
        val chequeLayout = if (primary) binding.layoutChequeFields  else binding.layoutChequeFields2
        val utrLayout    = if (primary) binding.layoutUtrField       else binding.layoutUtrField2
        val utrLabel     = if (primary) binding.tvUtrLabel           else binding.tvUtrLabel2
        val utrHint      = if (primary) binding.edtUtrNumber         else binding.edtUtrNumber2
        when (mode) {
            "Card / Cheque" -> { chequeLayout.visibility = View.VISIBLE; utrLayout.visibility = View.GONE }
            "UPI" -> {
                chequeLayout.visibility = View.GONE; utrLayout.visibility = View.VISIBLE
                utrLabel.text = "UTR Number"; utrHint.hint = "Enter UTR number"
            }
            "Bank Transfer" -> {
                chequeLayout.visibility = View.GONE; utrLayout.visibility = View.VISIBLE
                utrLabel.text = "Reference Number"; utrHint.hint = "Enter reference number"
            }
            else -> { chequeLayout.visibility = View.GONE; utrLayout.visibility = View.GONE }
        }
    }

    private fun setupAmountWatcher() {
        binding.edtPaymentAmount.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {}
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val entered   = s?.toString()?.toDoubleOrNull() ?: 0.0
                val remaining = netPayable() - entered
                if (remaining > 0.01 && entered > 0) {
                    val fmt = fmtAmount(remaining)
                    binding.layoutRemainingBalance.visibility = View.VISIBLE
                    binding.tvRemainingAmount.text            = fmt
                    binding.tvSecondPaymentAmount.text        = fmt
                    binding.btnAddPaymentMethod.visibility    =
                        if (binding.layoutSecondPayment.visibility == View.VISIBLE) View.GONE else View.VISIBLE
                } else {
                    binding.layoutRemainingBalance.visibility = View.GONE
                    binding.btnAddPaymentMethod.visibility    = View.GONE
                    if (remaining <= 0.01) binding.layoutSecondPayment.visibility = View.GONE
                }
                updateSendOtpState()
            }
        })
    }

    // ── OTP boxes ────────────────────────────────────────────────────────────

    private fun setupOtpBoxes() {
        val boxes = listOf(binding.etOtp1, binding.etOtp2, binding.etOtp3, binding.etOtp4)
        boxes.forEachIndexed { index, box ->
            box.addTextChangedListener(object : TextWatcher {
                override fun afterTextChanged(s: Editable?) {
                    if (s?.length == 1 && index < boxes.size - 1) boxes[index + 1].requestFocus()
                }
                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            })
            box.setOnKeyListener { _, keyCode, event ->
                if (event.action == KeyEvent.ACTION_DOWN && keyCode == KeyEvent.KEYCODE_DEL
                    && box.text.isEmpty() && index > 0) {
                    boxes[index - 1].requestFocus(); boxes[index - 1].text.clear(); true
                } else false
            }
        }
    }

    // ── Payment helpers ──────────────────────────────────────────────────────

    private fun netPayable(): Double {
        val returnTotal = when {
            ndType != "partial" -> 0.0
            partialMode == "amt" -> binding.etReturnAmtOnly.text.toString().toDoubleOrNull() ?: 0.0
            else -> returnItemAdapter.getReturnTotal()
        }
        return maxOf(0.0, (netValue ?: 0.0) - returnTotal)
    }

    private fun populateOtpSummary() {
        val entered = binding.edtPaymentAmount.text.toString().toDoubleOrNull() ?: 0.0
        binding.tvOtpMode.text       = if (selectedPaymentMode == placeholder) "—" else selectedPaymentMode
        binding.tvOtpAmount.text     = fmtAmount(entered)
        binding.tvOtpNetPayable.text = fmtAmount(netPayable())
    }

    private fun updateSendOtpState() {
        val entered   = binding.edtPaymentAmount.text.toString().toDoubleOrNull() ?: 0.0
        val remaining = netPayable() - entered
        val modeOk    = selectedPaymentMode.isNotEmpty() && selectedPaymentMode != placeholder
        val amountOk  = entered > 0 && (remaining <= 0.01 || binding.layoutSecondPayment.visibility == View.VISIBLE)
        binding.btnSendOtp.isEnabled = modeOk && amountOk
        binding.btnSendOtp.alpha     = if (modeOk && amountOk) 1.0f else 0.5f
    }

    private fun buildPrimaryEntry(amount: Double): PaymentModeEntry {
        val mode = modeApiMap[selectedPaymentMode] ?: selectedPaymentMode.uppercase()
        return when (selectedPaymentMode) {
            "Card / Cheque"  -> PaymentModeEntry(mode = mode, amount = amount,
                chequeNo = binding.edtChequeNumber.text.toString().trim().ifEmpty { null },
                bankName = binding.edtBankName.text.toString().trim().ifEmpty { null })
            "UPI", "Bank Transfer" -> PaymentModeEntry(mode = mode, amount = amount,
                referenceNo = binding.edtUtrNumber.text.toString().trim().ifEmpty { null })
            else -> PaymentModeEntry(mode = mode, amount = amount)
        }
    }

    private fun buildSecondEntry(amount: Double): PaymentModeEntry {
        val mode = modeApiMap[selectedPaymentMode2] ?: selectedPaymentMode2.uppercase()
        return when (selectedPaymentMode2) {
            "Card / Cheque"  -> PaymentModeEntry(mode = mode, amount = amount,
                chequeNo = binding.edtChequeNumber2.text.toString().trim().ifEmpty { null },
                bankName = binding.edtBankName2.text.toString().trim().ifEmpty { null })
            "UPI", "Bank Transfer" -> PaymentModeEntry(mode = mode, amount = amount,
                referenceNo = binding.edtUtrNumber2.text.toString().trim().ifEmpty { null })
            else -> PaymentModeEntry(mode = mode, amount = amount)
        }
    }

    private fun buildPaymentModes(primary: Double, second: Double) =
        listOf(buildPrimaryEntry(primary), buildSecondEntry(second))

    private fun lockAmountField() {
        binding.edtPaymentAmount.apply {
            isFocusable = false; isFocusableInTouchMode = false; isClickable = false
            setBackgroundResource(R.drawable.bg_stat_box)
        }
        binding.spinnerPaymentMode.isEnabled   = false
        binding.spinnerPaymentMode2.isEnabled  = false
        binding.btnAddPaymentMethod.visibility = View.GONE
    }

    private fun unlockAmountField() {
        binding.edtPaymentAmount.apply {
            isFocusable = true; isFocusableInTouchMode = true; isClickable = true
            setBackgroundResource(R.drawable.bg_search_field)
        }
        binding.spinnerPaymentMode.isEnabled  = true
        binding.spinnerPaymentMode2.isEnabled = true
        listOf(binding.etOtp1, binding.etOtp2, binding.etOtp3, binding.etOtp4).forEach { it.text.clear() }
        generatedOtp         = "1234"
        resolvedPaymentModes = null
        binding.layoutSecondPayment.visibility = View.GONE
        updateSendOtpState()
    }

    // ── Dialogs ──────────────────────────────────────────────────────────────

    private fun showShortfallDialog(
        entered: Double, net: Double, shortfall: Double,
        onResolved: ((List<PaymentModeEntry>) -> Unit)? = null
    ) {
        val primaryApiMode = modeApiMap[selectedPaymentMode] ?: selectedPaymentMode.uppercase()
        val dialog = Dialog(requireContext())
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        val view = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_shortfall, null)
        dialog.setContentView(view)
        dialog.window?.setLayout(
            (resources.displayMetrics.widthPixels * 0.90).toInt(), ViewGroup.LayoutParams.WRAP_CONTENT
        )
        view.findViewById<TextView>(R.id.tvDlgNetValue).text  = fmtAmount(net)
        view.findViewById<TextView>(R.id.tvDlgCollected).text = "${fmtAmount(entered)}  ($selectedPaymentMode)"
        view.findViewById<TextView>(R.id.tvDlgShortfall).text = fmtAmount(shortfall)
        view.findViewById<TextView>(R.id.btnDlgOtherMode).setOnClickListener {
            dialog.dismiss()
            showOtherModeDialog(shortfall, primaryApiMode, entered, onResolved)
        }
        view.findViewById<TextView>(R.id.btnDlgCredit).setOnClickListener {
            dialog.dismiss()
            val modes = listOf(PaymentModeEntry(primaryApiMode, entered), PaymentModeEntry("CREDIT", shortfall))
            if (onResolved != null) onResolved(modes) else submitNormalDelivery()
        }
        view.findViewById<TextView>(R.id.btnDlgCancel).setOnClickListener { dialog.dismiss() }
        dialog.show()
    }

    private fun showOtherModeDialog(
        shortfall: Double, primaryMode: String, primaryAmount: Double,
        onResolved: ((List<PaymentModeEntry>) -> Unit)? = null
    ) {
        val allModes  = modeApiMap.entries.filter { it.value != primaryMode }.map { it.key }
        val modeIcons = mapOf("Cash" to "💵", "UPI" to "📱", "Card / Cheque" to "💳",
                              "Bank Transfer" to "🏦", "Credit" to "📋")
        val modeBg    = mapOf("Cash" to R.drawable.bg_mode_cash, "UPI" to R.drawable.bg_mode_upi,
                              "Card / Cheque" to R.drawable.bg_mode_card,
                              "Bank Transfer" to R.drawable.bg_mode_bank,
                              "Credit" to R.drawable.bg_mode_credit)
        val dialog = Dialog(requireContext())
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        val view = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_payment_mode, null)
        dialog.setContentView(view)
        dialog.window?.setLayout(
            (resources.displayMetrics.widthPixels * 0.90).toInt(), ViewGroup.LayoutParams.WRAP_CONTENT
        )
        view.findViewById<TextView>(R.id.tvModeSubtitle).text =
            "Pay remaining ${fmtAmount(shortfall)} via another mode"
        val container = view.findViewById<LinearLayout>(R.id.layoutModeOptions)
        var selectedIndex = 0
        allModes.forEachIndexed { i, label ->
            val row = LayoutInflater.from(requireContext()).inflate(R.layout.item_mode_option, container, false)
            row.findViewById<TextView>(R.id.tvModeIcon).apply {
                text = modeIcons[label] ?: "💰"
                background = ContextCompat.getDrawable(requireContext(), modeBg[label] ?: R.drawable.bg_mode_cash)
            }
            row.findViewById<TextView>(R.id.tvModeName).text = label
            val radio = row.findViewById<TextView>(R.id.tvModeRadio)
            fun updateRadio() {
                for (j in 0 until container.childCount) {
                    container.getChildAt(j).findViewById<TextView>(R.id.tvModeRadio)?.apply {
                        text = if (j == selectedIndex) "✓" else ""
                        setBackgroundResource(if (j == selectedIndex) R.drawable.bg_badge_delivered else R.drawable.bg_circle)
                    }
                }
            }
            if (i == 0) radio.apply { text = "✓"; setBackgroundResource(R.drawable.bg_badge_delivered) }
            row.setOnClickListener { selectedIndex = i; updateRadio() }
            container.addView(row)
        }
        view.findViewById<TextView>(R.id.btnModeConfirm).setOnClickListener {
            dialog.dismiss()
            val secondLabel   = allModes[selectedIndex]
            val secondApiMode = modeApiMap[secondLabel] ?: secondLabel.uppercase()
            val modes = listOf(PaymentModeEntry(primaryMode, primaryAmount), PaymentModeEntry(secondApiMode, shortfall))
            if (onResolved != null) onResolved(modes) else submitNormalDelivery()
        }
        view.findViewById<TextView>(R.id.btnModeBack).setOnClickListener {
            dialog.dismiss()
            showShortfallDialog(primaryAmount, netValue ?: 0.0, shortfall, onResolved)
        }
        dialog.show()
    }

    // ── Misc helpers ─────────────────────────────────────────────────────────

    private fun toast(msg: String) =
        Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show()

    private fun fmtAmount(v: Double): String =
        NumberFormat.getCurrencyInstance(Locale("en", "IN")).format(v)

    private fun checkLocationPermission() {
        val fine   = Manifest.permission.ACCESS_FINE_LOCATION
        val coarse = Manifest.permission.ACCESS_COARSE_LOCATION
        val ok = ContextCompat.checkSelfPermission(requireContext(), fine)   == PackageManager.PERMISSION_GRANTED ||
                 ContextCompat.checkSelfPermission(requireContext(), coarse) == PackageManager.PERMISSION_GRANTED
        if (ok) viewModel.fetchLocation(requireContext())
        else permissionLauncher.launch(arrayOf(fine, coarse))
    }

    override fun onDestroyView() {
        super.onDestroyView()
        (activity as? AppCompatActivity)?.supportActionBar?.subtitle = null
        _binding = null
    }
}

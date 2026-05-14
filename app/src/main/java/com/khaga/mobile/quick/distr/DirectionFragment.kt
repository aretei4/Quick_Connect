package com.khaga.mobile.quick.distr

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.khaga.mobile.quick.api.model.CustomerResponse
import com.khaga.mobile.quick.api.model.UpdateCustomerRequest
import com.khaga.mobile.quick.databinding.DirectionFragmentBinding

class DirectionFragment : Fragment() {

    private lateinit var binding: DirectionFragmentBinding
    private val viewModel: UpdateCustomerViewModel by viewModels()

    private var selectedCustomer: CustomerResponse? = null
    private var capturedLat = 0.0
    private var capturedLon = 0.0
    private var fetchingForCapture = false   // true only when Capture button triggered the fetch

    private val permissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { result ->
            val granted = result[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                    result[Manifest.permission.ACCESS_COARSE_LOCATION] == true
            if (granted) viewModel.fetchLocation(requireContext())
            else Toast.makeText(requireContext(), "Location permission denied", Toast.LENGTH_SHORT).show()
        }

    // ─── Lifecycle ────────────────────────────────────────────────────────────

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        binding = DirectionFragmentBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        (activity as? AppCompatActivity)?.supportActionBar?.subtitle = "Customer"
        showEmptyState()
        viewModel.loadCustomerList()
        observeViewModel()
        handleCustomerSelection()
        handleDirectionClick()
        handleCaptureLocationClick()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        (activity as? AppCompatActivity)?.supportActionBar?.subtitle = null
    }

    // ─── Observe ──────────────────────────────────────────────────────────────

    private fun observeViewModel() {
        viewModel.loading.observe(viewLifecycleOwner) {
            binding.progressBar.visibility = if (it) View.VISIBLE else View.GONE
        }

        viewModel.customerList.observe(viewLifecycleOwner) { list ->
            val safeList = list ?: emptyList()
            val names = safeList.map { "${it.custDesc}-${it.custNo}" }
            binding.etCustomerSearch.setAdapter(
                ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, names)
            )
            binding.etCustomerSearch.threshold = 2

            // Auto-select customer if navigated from list direction button
            val autoSelectNo = arguments?.getString("autoSelectCustNo")
            if (!autoSelectNo.isNullOrEmpty() && selectedCustomer == null) {
                val customer = safeList.find { it.custNo == autoSelectNo }
                if (customer != null) {
                    selectedCustomer = customer
                    binding.etCustomerSearch.setText("${customer.custDesc}-${customer.custNo}")
                    binding.etMobile.setText(customer.custMobile ?: "")
                    showCustomerCard(customer)
                }
            }
        }

        viewModel.error.observe(viewLifecycleOwner) {
            Toast.makeText(requireContext(), it, Toast.LENGTH_SHORT).show()
        }

        // GPS received — show confirm dialog only when triggered by the Capture button
        viewModel.locationData.observe(viewLifecycleOwner) { loc ->
            loc ?: return@observe
            if (fetchingForCapture && loc.first != 0.0 && loc.second != 0.0) {
                fetchingForCapture = false
                capturedLat = loc.first
                capturedLon = loc.second
                showSaveConfirmationDialog()
            }
        }

        // Save succeeded → flip UI chip to "Location Available"
        viewModel.updateResult.observe(viewLifecycleOwner) { result ->
            result ?: return@observe
            Toast.makeText(requireContext(), "✅ Location saved", Toast.LENGTH_SHORT).show()
            val mobile = binding.etMobileCapture.text.toString().trim()
            selectedCustomer = selectedCustomer?.copy(
                lat = capturedLat,
                lon = capturedLon,
                custMobile = mobile.ifEmpty { selectedCustomer?.custMobile.orEmpty() }
            )
            selectedCustomer?.let { showCustomerCard(it) }
        }

        viewModel.errorUpdate.observe(viewLifecycleOwner) {
            Toast.makeText(requireContext(), it, Toast.LENGTH_LONG).show()
        }
    }

    // ─── Customer search ──────────────────────────────────────────────────────

    private fun handleCustomerSelection() {
        binding.etCustomerSearch.setOnItemClickListener { parent, _, position, _ ->
            val item   = parent.getItemAtPosition(position).toString()
            val custNo = item.split("-").last()
            selectedCustomer = viewModel.customerList.value?.find { it.custNo == custNo }
            val customer = selectedCustomer ?: return@setOnItemClickListener
            binding.etMobile.setText(customer.custMobile ?: "")
            showCustomerCard(customer)
        }
    }

    // ─── UI states ────────────────────────────────────────────────────────────

    private fun showEmptyState() {
        binding.layoutEmptyState.visibility   = View.VISIBLE
        binding.layoutCustomerCard.visibility = View.GONE
    }

    private fun showCustomerCard(customer: CustomerResponse) {
        binding.layoutEmptyState.visibility   = View.GONE
        binding.layoutCustomerCard.visibility = View.VISIBLE

        val name = customer.custDesc ?: "Unknown"
        binding.tvCustomerName.text    = name
        binding.tvCustomerInitial.text = name.firstOrNull()?.uppercase() ?: "C"
        binding.tvMobileDisplay.text   = customer.custMobile?.takeIf { it.isNotBlank() } ?: "No number"

        val hasLocation = (customer.lat ?: 0.0) != 0.0 && (customer.lon ?: 0.0) != 0.0
        if (hasLocation) {
            binding.layoutHasLocation.visibility = View.VISIBLE
            binding.layoutNoLocation.visibility  = View.GONE
        } else {
            binding.layoutHasLocation.visibility = View.GONE
            binding.layoutNoLocation.visibility  = View.VISIBLE
            binding.etMobileCapture.setText(customer.custMobile ?: "")
        }
    }

    // ─── Get Direction ────────────────────────────────────────────────────────

    private fun handleDirectionClick() {
        binding.btnDirection.setOnClickListener {
            val customer = selectedCustomer ?: return@setOnClickListener
            val intent = Intent(
                Intent.ACTION_VIEW,
                Uri.parse("google.navigation:q=${customer.lat ?: 0.0},${customer.lon ?: 0.0}")
            ).apply { setPackage("com.google.android.apps.maps") }

            if (intent.resolveActivity(requireContext().packageManager) != null)
                startActivity(intent)
            else
                Toast.makeText(requireContext(), "Google Maps not installed", Toast.LENGTH_SHORT).show()
        }
    }

    // ─── Capture GPS Location ─────────────────────────────────────────────────

    private fun handleCaptureLocationClick() {
        binding.btnCaptureLocation.setOnClickListener {
            selectedCustomer ?: return@setOnClickListener

            val mobile = binding.etMobileCapture.text.toString().trim()
            if (mobile.length != 10) {
                Toast.makeText(requireContext(), "Enter a valid 10-digit mobile number", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            fetchingForCapture = true
            requestLocationPermission()
        }
    }

    private fun requestLocationPermission() {
        val fine   = Manifest.permission.ACCESS_FINE_LOCATION
        val coarse = Manifest.permission.ACCESS_COARSE_LOCATION
        val hasPermission =
            ContextCompat.checkSelfPermission(requireContext(), fine)   == PackageManager.PERMISSION_GRANTED ||
            ContextCompat.checkSelfPermission(requireContext(), coarse) == PackageManager.PERMISSION_GRANTED
        if (hasPermission) viewModel.fetchLocation(requireContext())
        else permissionLauncher.launch(arrayOf(fine, coarse))
    }

    // ─── Confirmation dialog ──────────────────────────────────────────────────

    private fun showSaveConfirmationDialog() {
        val customer = selectedCustomer ?: return
        val mobile   = binding.etMobileCapture.text.toString().trim()
        val name     = customer.custDesc.orEmpty()

        val dialogView = LayoutInflater.from(requireContext())
            .inflate(com.khaga.mobile.quick.R.layout.dialog_save_location, null)

        dialogView.findViewById<android.widget.TextView>(com.khaga.mobile.quick.R.id.tvDialogCustomerName).text = name
        dialogView.findViewById<android.widget.TextView>(com.khaga.mobile.quick.R.id.tvDialogLat).text =
            "📍  Lat: ${"%.6f".format(capturedLat)}"
        dialogView.findViewById<android.widget.TextView>(com.khaga.mobile.quick.R.id.tvDialogLon).text =
            "📍  Lon: ${"%.6f".format(capturedLon)}"
        dialogView.findViewById<android.widget.TextView>(com.khaga.mobile.quick.R.id.tvDialogMobile).text =
            "📱  Mobile: $mobile"

        AlertDialog.Builder(requireContext())
            .setView(dialogView)
            .setPositiveButton("Save") { _, _ ->
                viewModel.updateCustomer(
                    UpdateCustomerRequest(
                        custNo     = customer.custNo.orEmpty(),
                        custDesc   = name,
                        custMobile = mobile,
                        lat        = capturedLat,
                        lon        = capturedLon,
                        address    = customer.address.orEmpty()
                    )
                )
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
}

package com.khaga.mobile.bakikhata.distr

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.khaga.mobile.bakikhata.api.model.UpdateCustomerRequest
import com.khaga.mobile.bakikhata.databinding.FragmentUpdateCustomerBinding

class UpdateCustomerFragment : Fragment() {

    private lateinit var binding: FragmentUpdateCustomerBinding
    private val viewModel: UpdateCustomerViewModel by viewModels()

    private var custNo = ""
    private var custName = ""
    private var custMobile = ""
    private var custAddress = ""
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

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentUpdateCustomerBinding.inflate(inflater, container, false)
        return binding.root
    }


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        receiveBundleData()
        fillCustomerData()

        viewModel.locationData.observe(viewLifecycleOwner) { loc ->
            loc?.let {
                custLat = it.first
                custLon = it.second
                binding.etLat.setText(custLat.toString())
                binding.etLng.setText(custLon.toString())
            }
        }

        viewModel.loadingUpdate.observe(viewLifecycleOwner) {
            binding.progressBar.visibility = if (it) View.VISIBLE else View.GONE
        }

        viewModel.updateResult.observe(viewLifecycleOwner) {
            Toast.makeText(requireContext(), it.message, Toast.LENGTH_SHORT).show()
            parentFragmentManager.popBackStack()
        }

        viewModel.errorUpdate.observe(viewLifecycleOwner) {
            Toast.makeText(requireContext(), it, Toast.LENGTH_LONG).show()
        }

        binding.btnGetLocation.setOnClickListener {
            checkLocationPermission()
        }

        binding.btnUpdateCustomer.setOnClickListener {
            updateCustomer()
        }
    }

    private fun receiveBundleData() {

        custNo = arguments?.getString("custNo") ?: ""
        custName = arguments?.getString("custDesc") ?: ""
        custMobile = arguments?.getString("custMobile") ?: ""
        custAddress = arguments?.getString("address") ?: ""
        custLat = arguments?.getDouble("lat") ?: 0.0
        custLon = arguments?.getDouble("lon") ?: 0.0
    }

    private fun fillCustomerData() {
        binding.etCustomerName.setText(custName)
        binding.etMobile.setText(custMobile)
        binding.etAddress.setText(custAddress)
        binding.etLat.setText(custLat.toString())
        binding.etLng.setText(custLon.toString())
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


    private fun updateCustomer() {

        val name = binding.etCustomerName.text.toString().trim()
        val mobile = binding.etMobile.text.toString().trim()
        val address = binding.etAddress.text.toString().trim()
        val latStr = binding.etLat.text.toString().trim()
        val lngStr = binding.etLng.text.toString().trim()

        // VALIDATION
        when {
            name.isEmpty() -> {
                binding.etCustomerName.error = "Required"
                return
            }

            mobile.length != 10 -> {
                binding.etMobile.error = "Invalid mobile number"
                return
            }

            address.isEmpty() -> {
                binding.etAddress.error = "Address required"
                return
            }

            latStr.isEmpty() || lngStr.isEmpty() -> {
                Toast.makeText(requireContext(), "Please fetch location", Toast.LENGTH_SHORT).show()
                return
            }
        }

        val req = UpdateCustomerRequest(
            custNo = custNo,
            custDesc = name,
            custMobile = mobile,
            address = address,
            //  pin = customer.pin,
            lat = latStr.toDouble(),
            lon = lngStr.toDouble()
        )

        viewModel.updateCustomer(req)
    }
}

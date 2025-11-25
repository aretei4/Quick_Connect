package com.khaga.mobile.bakikhata.distr

import android.app.AlertDialog
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.khaga.mobile.bakikhata.R
import com.khaga.mobile.bakikhata.api.model.CustomerResponse
import com.khaga.mobile.bakikhata.databinding.DirectionFragmentBinding

class DirectionFragment : Fragment() {

    private lateinit var binding: DirectionFragmentBinding
    private val viewModel: UpdateCustomerViewModel by viewModels()

    private var selectedCustomer: CustomerResponse? = null
    private var isWatcherAdded = false   // prevent multiple watchers

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        binding = DirectionFragmentBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {

        binding.btnDirection.visibility = View.GONE

        viewModel.loadCustomerList()

        observeViewModel()
        handleCustomerSelection()
        handleDirectionClick()
    }

    private fun observeViewModel() {

        viewModel.loading.observe(viewLifecycleOwner) {
            binding.progressBar.visibility = if (it) View.VISIBLE else View.GONE
        }

        viewModel.customerList.observe(viewLifecycleOwner) { list ->

            val safeList = list ?: emptyList()

            val names = safeList.mapNotNull { it.custDesc +"-"+it.custNo}

            val adapter = ArrayAdapter(
                requireContext(),
                android.R.layout.simple_dropdown_item_1line,
                names
            )

            binding.etCustomerSearch.setAdapter(adapter)
            binding.etCustomerSearch.threshold = 2
        }


        viewModel.error.observe(viewLifecycleOwner) {
            Toast.makeText(requireContext(), it, Toast.LENGTH_SHORT).show()
        }
    }

    private fun handleCustomerSelection() {
        try{


        binding.etCustomerSearch.setOnItemClickListener { parent, _, position, _ ->

            val name = parent.getItemAtPosition(position).toString().split("-")[1]
            //+"-"+it.custNo
            selectedCustomer = viewModel.customerList.value?.find { it.custNo == name }

            binding.etMobile.setText(selectedCustomer?.custMobile ?: "")

            binding.btnDirection.visibility = View.VISIBLE
        }
        }catch (e: Exception){

        }
    }

    private fun handleDirectionClick() {
        binding.btnDirection.setOnClickListener {

            val customer = selectedCustomer ?: run {
                Toast.makeText(requireContext(), "Select a customer", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val lat = customer.lat
            val lon = customer.lon

            if (lat == 0.0 || lon == 0.0) {
                showUpdateLocationDialog(customer)
            } else {
                showDirectionDialog(lat, lon)
            }
        }
    }

    private fun showUpdateLocationDialog(customer: CustomerResponse) {
        AlertDialog.Builder(requireContext())
            .setTitle("Location Not Available")
            .setMessage("Customer location missing. Do you want to update it?")
            .setPositiveButton("Update") { _, _ -> openUpdateScreen(customer) }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun openUpdateScreen(customer: CustomerResponse) {

        val fragment = UpdateCustomerFragment()

        fragment.arguments = Bundle().apply {
            putString("custNo", customer.custNo)
            putString("custDesc", customer.custDesc)
            putString("custMobile", customer.custMobile)
            putString("address", customer.address)
            putString("pin", customer.pin)
            putString("lat", customer.lat.toString())
            putString("lon", customer.lon.toString())
        }

        parentFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, fragment)
            .addToBackStack(null)
            .commit()
    }

    private fun showDirectionDialog(lat: Double, lon: Double) {
        AlertDialog.Builder(requireContext())
            .setTitle("Navigate")
            .setMessage("Open Google Maps for navigation?")
            .setPositiveButton("Open Map") { _, _ -> openGoogleMaps(lat, lon) }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun openGoogleMaps(lat: Double, lon: Double) {
        val mapIntent = Intent(
            Intent.ACTION_VIEW,
            Uri.parse("google.navigation:q=$lat,$lon")
        ).apply { setPackage("com.google.android.apps.maps") }

        if (mapIntent.resolveActivity(requireContext().packageManager) != null) {
            startActivity(mapIntent)
        } else {
            Toast.makeText(requireContext(), "Google Maps not installed", Toast.LENGTH_SHORT).show()
        }
    }
}

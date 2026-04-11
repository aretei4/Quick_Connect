package com.khaga.mobile.quick.distr.dayend

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.khaga.mobile.quick.databinding.FragmentDayEndBinding

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class DayEndFragment : Fragment() {

    private var _binding: FragmentDayEndBinding? = null
    private val binding get() = _binding!!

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
    }
        /*   fetchData()

     binding.btnEndShift.setOnClickListener {
            Toast.makeText(requireContext(), "Day End Clicked", Toast.LENGTH_SHORT).show()
        }


    private fun fetchData() {

        binding.progressBar.visibility = View.VISIBLE

        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val response = withContext(Dispatchers.IO) {
                    ApiClient.apiService.getDayEndSummary(33)
                }

                binding.progressBar.visibility = View.GONE

                if (response.isSuccessful && response.body() != null) {
                    val data = response.body()!!

                    // Orders
                    binding.tvTotalOrders.text = data.totalOrders.toString()
                    binding.tvDelivered.text = data.delivered.toString()
                    binding.tvFailed.text = data.failed.toString()

                    // Pay
                    binding.tvTotalPay.text = "₹${data.totalPay}"

                    // Payments
                    binding.tvCash.text = "₹${data.cash}"
                    binding.tvCredit.text = "₹${data.credit}"
                    binding.tvUpi.text = "₹${data.upi}"

                } else {
                    showError("Failed to load data")
                }

            } catch (e: Exception) {
                binding.progressBar.visibility = View.GONE
                showError(e.message ?: "Error")
            }
        }
    }
*/
    private fun showError(msg: String) {
        Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
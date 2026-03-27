package com.khaga.mobile.quick.distr

import android.os.Bundle
import android.view.*
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.khaga.mobile.bakikhata.distr.DeliveryViewModel
import com.khaga.mobile.quick.databinding.FragmentDeliverySummaryBinding
import com.khaga.mobile.quick.distr.Constants_Distr.DELIVEREY_ID


class DeliverySummaryFragment : Fragment() {

    private var _binding: FragmentDeliverySummaryBinding? = null
    private val binding get() = _binding!!

    private val viewModel: DeliveryViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDeliverySummaryBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        observeData()
        viewModel.fetchDeliverySummary(DELIVEREY_ID.toInt())
    }

    private fun observeData() {

        viewModel.loading.observe(viewLifecycleOwner) {
            binding.progressBar.visibility = if (it) View.VISIBLE else View.GONE
        }

        viewModel.deliveryData.observe(viewLifecycleOwner) { data ->

            // Overall
            binding.tvTotal.text = "Total: ${data.totalDeliveries}"
            binding.tvDelivered.text = "Delivered: ${data.delivered}"
            binding.tvPending.text = "Pending: ${data.pending}"
            binding.tvCancelled.text = "Cancelled: ${data.cancelled}"

            // Today
            binding.tvTodayTotal.text = "Total: ${data.todayTotal}"
            binding.tvTodayDelivered.text = "Delivered: ${data.todayDelivered}"
            binding.tvTodayPending.text = "Pending: ${data.todayPending}"
            binding.tvTodayCancelled.text = "Cancelled: ${data.todayCancelled}"
        }

        viewModel.error.observe(viewLifecycleOwner) {
            Toast.makeText(requireContext(), it, Toast.LENGTH_SHORT).show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
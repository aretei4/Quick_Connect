package com.khaga.mobile.quick.distr

import android.os.Bundle
import android.view.*
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.khaga.mobile.quick.databinding.FragmentDeliverySummaryBinding
import com.khaga.mobile.quick.distr.Constants_Distr.DELIVEREY_ID
import com.khaga.mobile.quick.util.NetworkUtils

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
        loadData()

        // Retry button on the no-internet screen
        binding.layoutNoInternet.btnRetry.setOnClickListener { loadData() }
    }

    override fun onResume() {
        super.onResume()
        // Re-check connectivity every time the screen becomes visible
        loadData()
    }

    // ── Load or show no-internet screen ──────────────────────────────────────

    private fun loadData() {
        if (!NetworkUtils.isConnected(requireContext())) {
            showNoInternet(true)
            return
        }
        showNoInternet(false)
        viewModel.fetchDeliverySummary(DELIVEREY_ID.toInt())
    }

    private fun showNoInternet(show: Boolean) {
        binding.layoutNoInternet.root.visibility = if (show) View.VISIBLE else View.GONE
        binding.scrollContent.visibility         = if (show) View.GONE   else View.VISIBLE
    }

    // ── Observe ──────────────────────────────────────────────────────────────

    private fun observeData() {
        viewModel.loading.observe(viewLifecycleOwner) {
            binding.progressBar.visibility = if (it) View.VISIBLE else View.GONE
        }

        viewModel.deliveryData.observe(viewLifecycleOwner) { data ->
            // Overall
            binding.tvTotal.text     = data.totalDeliveries.toString()
            binding.tvDelivered.text = data.delivered.toString()
            binding.tvPending.text   = data.pending.toString()
            binding.tvCancelled.text = data.cancelled.toString()

            // Today
            binding.tvTodayTotal.text     = data.todayTotal.toString()
            binding.tvTodayDelivered.text = data.todayDelivered.toString()
            binding.tvTodayPending.text   = data.todayPending.toString()
            binding.tvTodayCancelled.text = data.todayCancelled.toString()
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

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
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDeliverySummaryBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        observeData()
        setupTileClicks()
        loadData()
        binding.layoutNoInternet.btnRetry.setOnClickListener { loadData() }
    }

    override fun onResume() {
        super.onResume()
        loadData()
    }

    private fun loadData() {
        if (!NetworkUtils.isConnected(requireContext())) {
            showNoInternet(true); return
        }
        showNoInternet(false)
        viewModel.fetchDeliverySummary(DELIVEREY_ID.toLongOrNull() ?: 0L)
    }

    private fun showNoInternet(show: Boolean) {
        binding.layoutNoInternet.root.visibility = if (show) View.VISIBLE else View.GONE
        binding.scrollContent.visibility         = if (show) View.GONE   else View.VISIBLE
    }

    private fun observeData() {
        viewModel.loading.observe(viewLifecycleOwner) {
            binding.progressBar.visibility = if (it) View.VISIBLE else View.GONE
        }
        viewModel.deliveryData.observe(viewLifecycleOwner) { data ->
            binding.tvTodayTotal.text     = data.todayTotal.toString()
            binding.tvTodayDelivered.text = data.todayDelivered.toString()
            binding.tvTodayPending.text   = data.todayPending.toString()
            binding.tvTodayCancelled.text = data.todayCancelled.toString()
            binding.tvTodayNetValue.text  = fmtAmount(data.todayNetValue)
            binding.tvTodayCollected.text = fmtAmount(data.todayCollected)
        }
        viewModel.error.observe(viewLifecycleOwner) {
            Toast.makeText(requireContext(), it, Toast.LENGTH_SHORT).show()
        }
    }

    private fun setupTileClicks() {
        binding.cardTodayTotal.setOnClickListener     { navigateToList("all") }
        binding.cardTodayDelivered.setOnClickListener { navigateToList("delivered") }
        binding.cardTodayPending.setOnClickListener   { navigateToList("pending") }
        binding.cardTodayCancelled.setOnClickListener { navigateToList("cancelled") }
    }

    private fun navigateToList(filter: String) {
        (activity as? PicklistActivity)?.navigateToList(filter)
    }

    private fun fmtAmount(v: Double): String =
        java.text.NumberFormat.getCurrencyInstance(java.util.Locale("en", "IN")).format(v)

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

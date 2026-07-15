package com.khaga.mobile.quick.distr

import android.app.Dialog
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.khaga.mobile.quick.R
import com.khaga.mobile.quick.api.PicklistItem
import com.khaga.mobile.quick.databinding.FragmentListBinding
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ListFragment : Fragment() {

    private var _binding: FragmentListBinding? = null
    private val binding get() = _binding!!

    private lateinit var viewModel: PicklistViewModel
    private lateinit var adapter: PicklistAdapter
    private var fullList: List<PicklistItem> = emptyList()
    private var activeFilter: String = "all"
    private var hasExplicitFilter: Boolean = false
    private var afterAcceptReload: Boolean = false
    private var dayStartTriggeredByUser = false
    private var isDayStarted = false

    companion object {
        fun newInstance(filter: String = "all") = ListFragment().apply {
            arguments = Bundle().apply { putString("filter", filter) }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        hasExplicitFilter = arguments?.containsKey("filter") == true
        activeFilter      = arguments?.getString("filter") ?: "all"
        viewModel = ViewModelProvider(this)[PicklistViewModel::class.java]

        setupAdapter()
        setupDayStartCard()
        setupSearch()
        setupFilterChip()
        observeViewModel()

        if (hasExplicitFilter) viewModel.loadFilteredPicklists(activeFilter)
        else viewModel.loadPicklists()

        parentFragmentManager.setFragmentResultListener("delivery_completed", viewLifecycleOwner) { _, _ ->
            if (hasExplicitFilter) viewModel.loadFilteredPicklists(activeFilter)
            else viewModel.loadPicklists()
        }
    }

    // ── Adapter ──────────────────────────────────────────────────────────────
    private fun setupAdapter() {
        adapter = PicklistAdapter(
            items            = emptyList(),
            onItemClick      = { item -> openDeliveryDetails(item) },
            onDirectionClick = { item -> openDirectionForCustomer(item) },
            onAcceptClick    = { item -> viewModel.acceptAssignment(item.direId) }
        )
        binding.recyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerView.adapter        = adapter
    }

    // ── Day Start Card ────────────────────────────────────────────────────────
    private fun setupDayStartCard() {
        binding.cardDayStart.visibility     = View.VISIBLE
        binding.layoutNotStarted.visibility = View.VISIBLE
        binding.layoutDayStarted.visibility = View.GONE
        binding.progressDayStart.visibility = View.GONE

        val fmt = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
        binding.tvDayStartDate.text = fmt.format(Date())

        binding.btnStartDay.setOnClickListener {
            showConfirmDialog(
                icon         = "🌅",
                iconBgColor  = "#1565C0",
                title        = "Start Your Day?",
                message      = "This will log your shift start time.\nMake sure you are ready before proceeding.",
                confirmText  = "Yes, Start",
                confirmBgRes = R.drawable.bg_primary_btn,
                onConfirm    = {
                    dayStartTriggeredByUser = true
                    viewModel.startDay()
                }
            )
        }
    }

    private fun showDayStarted(time: String, showToast: Boolean = false) {
        binding.cardDayStart.visibility     = View.VISIBLE
        binding.layoutNotStarted.visibility = View.GONE
        binding.layoutDayStarted.visibility = View.VISIBLE
        binding.tvStartedTime.text          = "Started at $time"
        binding.progressDayStart.visibility = View.GONE
        if (showToast) {
            Toast.makeText(requireContext(), "✅ Day started at $time", Toast.LENGTH_LONG).show()
        }
    }

    private fun showDayNotStarted() {
        binding.cardDayStart.visibility     = View.VISIBLE
        binding.layoutNotStarted.visibility = View.VISIBLE
        binding.layoutDayStarted.visibility = View.GONE
        binding.progressDayStart.visibility = View.GONE
    }

    // ── Search ────────────────────────────────────────────────────────────────
    private fun setupSearch() {
        binding.editSearch.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {}
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val q = s.toString().trim()
                adapter.updateList(
                    if (q.isEmpty()) fullList
                    else fullList.filter { item ->
                        item.custDesc.contains(q, ignoreCase = true)
                            || item.invoiceNo.contains(q, ignoreCase = true)
                            || (item.direId > 0 && item.direId.toString().contains(q))
                    }
                )
            }
        })
    }

    // ── Filter chip ───────────────────────────────────────────────────────────
    private fun setupFilterChip() {
        if (activeFilter == "all") {
            binding.layoutFilterChip.visibility = View.GONE
            return
        }
        binding.layoutFilterChip.visibility = View.VISIBLE
        binding.tvFilterLabel.text = when (activeFilter) {
            "delivered"  -> "Showing: Delivered items"
            "pending"    -> "Showing: Pending items"
            "cancelled"  -> "Showing: Non-delivered items"
            "new"        -> "Showing: New assignments"
            else         -> ""
        }
        binding.btnClearFilter.setOnClickListener {
            activeFilter = "all"
            binding.layoutFilterChip.visibility = View.GONE
            adapter.updateList(fullList)
        }
    }

    // ── Observers ─────────────────────────────────────────────────────────────
    private fun observeViewModel() {
        viewModel.picklists.observe(viewLifecycleOwner) { list ->
            fullList = list
            adapter.updateList(list)
            val total    = list.sumOf { it.netValue }
            val fmtTotal = if (total == total.toLong().toDouble()) "₹${total.toLong()}" else "₹$total"
            binding.tvTotalNetValue.text        = fmtTotal
            binding.tvTotalNetValueStarted.text = fmtTotal

            if (afterAcceptReload && list.isEmpty() && !hasExplicitFilter) {
                afterAcceptReload = false
                (activity as? PicklistActivity)?.navigateToList("pending")
            } else {
                afterAcceptReload = false
            }
        }

        viewModel.loading.observe(viewLifecycleOwner) { isLoading ->
            binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
        }

        viewModel.acceptSuccess.observe(viewLifecycleOwner) { success ->
            if (success) {
                Toast.makeText(requireContext(), "Assignment accepted ✅", Toast.LENGTH_SHORT).show()
                afterAcceptReload = !hasExplicitFilter
                if (hasExplicitFilter) viewModel.loadFilteredPicklists(activeFilter)
                else viewModel.loadPicklists()
            } else {
                Toast.makeText(requireContext(), "Accept failed", Toast.LENGTH_SHORT).show()
            }
        }

        viewModel.dayStartState.observe(viewLifecycleOwner) { state ->
            when (state) {
                is DayStartUiState.Loading -> {
                    binding.cardDayStart.visibility     = View.VISIBLE
                    binding.progressDayStart.visibility = View.VISIBLE
                    binding.btnStartDay.isClickable     = false
                }
                is DayStartUiState.Started -> {
                    isDayStarted = true
                    val triggered = dayStartTriggeredByUser
                    dayStartTriggeredByUser = false
                    showDayStarted(state.time, showToast = triggered)
                }
                is DayStartUiState.NotStarted -> {
                    isDayStarted = false
                    showDayNotStarted()
                }
                is DayStartUiState.Error -> {
                    isDayStarted = false
                    dayStartTriggeredByUser = false
                    showDayNotStarted()
                    Toast.makeText(requireContext(), state.msg, Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    // ── Navigation ────────────────────────────────────────────────────────────
    private fun openDeliveryDetails(item: PicklistItem) {
        if (!isDayStarted) {
            showConfirmDialog(
                icon         = "⚠️",
                iconBgColor  = "#B45309",
                title        = "Day Not Started",
                message      = "Please start your day before\nproceeding with deliveries.",
                confirmText  = "Start Day Now",
                confirmBgRes = R.drawable.bg_primary_btn,
                onConfirm    = {
                    dayStartTriggeredByUser = true
                    viewModel.startDay()
                }
            )
            return
        }
        val fragment = DeliveryDetailsFragment().apply {
            arguments = Bundle().apply {
                putLong  ("direId",      item.direId)
                putString("invoiceNo",   item.invoiceNo)
                putString("picklistNo",  item.picklistNo)
                putString("custDesc",    item.custDesc)
                putString("customerNo",  item.customerNo)
                putString("mobile",      item.custMobile)
                putDouble("netValue",    item.netValue)
            }
        }
        parentFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, fragment)
            .addToBackStack(null)
            .commit()
    }

    private fun openDirectionForCustomer(item: PicklistItem) {
        val fragment = DirectionFragment().apply {
            arguments = Bundle().apply {
                putString("autoSelectCustNo", item.customerNo)
            }
        }
        parentFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, fragment)
            .addToBackStack(null)
            .commit()
    }

    // ── Custom confirm dialog ─────────────────────────────────────────────────
    private fun showConfirmDialog(
        icon: String,
        iconBgColor: String,
        title: String,
        message: String,
        confirmText: String,
        confirmBgRes: Int,
        onConfirm: () -> Unit
    ) {
        val dialog = Dialog(requireContext())
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        val view = LayoutInflater.from(requireContext())
            .inflate(R.layout.dialog_confirm, null)
        dialog.setContentView(view)
        dialog.window?.setLayout(
            (resources.displayMetrics.widthPixels * 0.88).toInt(),
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
        dialog.setCanceledOnTouchOutside(true)

        view.findViewById<View>(R.id.layoutDialogIcon)
            .setBackgroundColor(Color.parseColor(iconBgColor))
        view.findViewById<TextView>(R.id.tvDialogIcon).text  = icon
        view.findViewById<TextView>(R.id.tvDialogTitle).text = title
        view.findViewById<TextView>(R.id.tvDialogMessage).text = message

        val btnConfirm = view.findViewById<Button>(R.id.btnDialogConfirm)
        btnConfirm.text = confirmText
        btnConfirm.setBackgroundResource(confirmBgRes)
        btnConfirm.setOnClickListener { dialog.dismiss(); onConfirm() }

        view.findViewById<Button>(R.id.btnDialogCancel)
            .setOnClickListener { dialog.dismiss() }

        dialog.show()
    }

    override fun onResume() {
        super.onResume()
        if (!::viewModel.isInitialized) return
        if (hasExplicitFilter) viewModel.loadFilteredPicklists(activeFilter)
        else viewModel.loadPicklists()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

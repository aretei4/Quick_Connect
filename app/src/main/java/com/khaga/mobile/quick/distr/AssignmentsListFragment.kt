package com.khaga.mobile.quick.distr

import android.app.Dialog
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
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
import com.khaga.mobile.quick.databinding.FragmentAssignmentsBinding
import java.text.NumberFormat
import java.util.Locale

class AssignmentsListFragment : Fragment() {

    private var _binding: FragmentAssignmentsBinding? = null
    private val binding get() = _binding!!

    private lateinit var viewModel: PicklistViewModel
    private lateinit var adapter: AssignmentAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAssignmentsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel = ViewModelProvider(this)[PicklistViewModel::class.java]

        setupAdapter()
        setupButtons()
        observeViewModel()

        (activity as? PicklistActivity)?.hideBottomNav()
        viewModel.loadPicklists()
    }

    private fun setupAdapter() {
        adapter = AssignmentAdapter()
        binding.rvAssignments.layoutManager = LinearLayoutManager(requireContext())
        binding.rvAssignments.adapter       = adapter
    }

    private fun setupButtons() {
        binding.btnAccept.isEnabled = false
        binding.btnReject.isEnabled = false

        binding.btnAccept.setOnClickListener {
            val ids = adapter.getAllIds()
            if (ids.isEmpty()) return@setOnClickListener
            showConfirmDialog(
                icon         = "✅",
                iconColor    = "#1565C0",
                title        = "Accept All Assignments?",
                message      = "Accept all ${ids.size} assignment${if (ids.size == 1) "" else "s"}?\nThey will move to your pending list.",
                confirmText  = "Yes, Accept All",
                confirmColor = "#1565C0",
                onConfirm    = { viewModel.acceptAll(ids) }
            )
        }

        binding.btnReject.setOnClickListener {
            val ids = adapter.getAllIds()
            if (ids.isEmpty()) return@setOnClickListener
            showConfirmDialog(
                icon         = "❌",
                iconColor    = "#DC2626",
                title        = "Reject All Assignments?",
                message      = "Reject all ${ids.size} assignment${if (ids.size == 1) "" else "s"}?\nThis action cannot be undone.",
                confirmText  = "Yes, Reject All",
                confirmColor = "#DC2626",
                onConfirm    = { viewModel.rejectAll(ids) }
            )
        }
    }

    private fun observeViewModel() {
        viewModel.picklists.observe(viewLifecycleOwner) { list ->
            adapter.updateList(list)

            val total    = list.sumOf { it.netValue }
            val fmtTotal = NumberFormat.getCurrencyInstance(Locale("en", "IN")).format(total)
            binding.tvAssignmentCount.text = "${list.size} assignment${if (list.size == 1) "" else "s"}"
            binding.tvCountBadge.text      = "${list.size}"
            binding.tvTotalValue.text      = fmtTotal

            val hasItems = list.isNotEmpty()
            binding.rvAssignments.visibility = if (hasItems) View.VISIBLE else View.GONE
            binding.tvEmpty.visibility       = if (hasItems) View.GONE else View.VISIBLE
            binding.btnAccept.isEnabled      = hasItems
            binding.btnReject.isEnabled      = hasItems

            if (!hasItems) {
                (activity as? PicklistActivity)?.loadDeliverySummary()
            }
        }

        viewModel.loading.observe(viewLifecycleOwner) { isLoading ->
            binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
        }

        viewModel.acceptSuccess.observe(viewLifecycleOwner) { success ->
            if (success == true)
                Toast.makeText(requireContext(), "Assignments accepted ✅", Toast.LENGTH_SHORT).show()
            else if (success == false)
                Toast.makeText(requireContext(), "Some assignments failed to accept", Toast.LENGTH_SHORT).show()
        }

        viewModel.rejectSuccess.observe(viewLifecycleOwner) { success ->
            if (success == true)
                Toast.makeText(requireContext(), "Assignments rejected", Toast.LENGTH_SHORT).show()
            else if (success == false)
                Toast.makeText(requireContext(), "Some assignments failed to reject", Toast.LENGTH_SHORT).show()
        }
    }

    private fun showConfirmDialog(
        icon: String,
        iconColor: String,
        title: String,
        message: String,
        confirmText: String,
        confirmColor: String,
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
            .setBackgroundColor(Color.parseColor(iconColor))
        view.findViewById<TextView>(R.id.tvDialogIcon).text    = icon
        view.findViewById<TextView>(R.id.tvDialogTitle).text   = title
        view.findViewById<TextView>(R.id.tvDialogMessage).text = message

        val btnConfirm = view.findViewById<Button>(R.id.btnDialogConfirm)
        btnConfirm.text = confirmText
        btnConfirm.setBackgroundColor(Color.parseColor(confirmColor))
        btnConfirm.setOnClickListener { dialog.dismiss(); onConfirm() }

        view.findViewById<Button>(R.id.btnDialogCancel)
            .setOnClickListener { dialog.dismiss() }

        dialog.show()
    }

    override fun onResume() {
        super.onResume()
        if (::viewModel.isInitialized) viewModel.loadPicklists()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        (activity as? PicklistActivity)?.showBottomNav()
        _binding = null
    }
}

package com.khaga.mobile.bakikhata.distr



import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.khaga.mobile.bakikhata.R
import com.khaga.mobile.bakikhata.api.PicklistItem
import com.khaga.mobile.bakikhata.databinding.FragmentListBinding


class ListFragment : Fragment() {

    private var _binding: FragmentListBinding? = null
    private val binding get() = _binding!!

    private val viewModel: PicklistViewModel by viewModels()
    private lateinit var adapter: PicklistAdapter
    private var fullList: List<PicklistItem> = emptyList()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentListBinding.inflate(inflater, container, false)

        adapter = PicklistAdapter(emptyList()) { item ->
            val bundle = Bundle().apply {
                putString("picklistNo", item.picklistNo)
                putString("custDesc", item.custDesc)
                putString("customerNo", item.customerNo)
                putDouble("netValue", item.netValue)
            }
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragmentContainer, PicklistDetailsFragment().apply { arguments = bundle })
                .addToBackStack(null)
                .commit()
        }

        binding.recyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerView.adapter = adapter

        // Observe ViewModel
        viewModel.picklists.observe(viewLifecycleOwner) { list ->
            fullList = list
            adapter.updateList(list)
        }


        viewModel.loading.observe(viewLifecycleOwner) { isLoading ->
            binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
        }

        binding.editSearch.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {}
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val filtered = fullList.filter {
                    it.custDesc.contains(s.toString(), ignoreCase = true)
                }
                adapter.updateList(filtered)
            }
        })

        viewModel.loadPicklists()

        return binding.root
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

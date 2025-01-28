package com.khaga.mobile.bakikhata.transentry

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import com.khaga.mobile.bakikhata.MainActivity
import com.khaga.mobile.bakikhata.R
import com.khaga.mobile.bakikhata.databinding.FragmentBusinessEntryBinding
import com.khaga.mobile.bakikhata.util.UserDetails
import com.khaga.mobile.bakikhata.util.openDatePicker


/**
 * A simple [Fragment] subclass as the default destination in the navigation.
 */
class BusinessEntryFragment : Fragment() {

    private var _binding: FragmentBusinessEntryBinding? = null
    private val binding get() = _binding!!
    private lateinit var viewModel: TransactionEntryViewModel
    private lateinit var busDate:TextView
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        viewModel =
            ViewModelProvider(this).get(TransactionEntryViewModel::class.java)
        _binding = FragmentBusinessEntryBinding.inflate(inflater, container, false)
        viewModel.setView(binding.root,requireActivity())

        busDate = binding.edtBusDate
        busDate.setOnClickListener{
            requireActivity()!!.openDatePicker(busDate)
        }


        binding.btnSave.setOnClickListener{
            viewModel.createNewAccountHead(binding.edtAccHead.text.toString(),binding.edtBusDate.text.toString())

        }
        if((requireActivity() as MainActivity).businessId >= 0){
           viewModel.getAccountHeadList()
        }
        return binding.root

    }

    override fun onStart() {
        super.onStart()
        this.findNavController().currentDestination!!.label = UserDetails.ACC_NAME
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }


}
package com.khaga.mobile.mokhata.transentry

import android.os.Bundle
import android.text.TextUtils
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.TextView
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import com.khaga.mobile.mokhata.MainActivity
import com.khaga.mobile.mokhata.R
import com.khaga.mobile.mokhata.databinding.FragmentBusinessEntryBinding
import com.khaga.mobile.mokhata.databinding.FragmentTransactionEntryBinding
import com.khaga.mobile.mokhata.model.AccountModel
import com.khaga.mobile.mokhata.model.TransModel
import com.khaga.mobile.mokhata.util.Constants
import com.khaga.mobile.mokhata.util.UserDetails
import com.khaga.mobile.mokhata.util.openDatePicker
import com.khaga.mobile.mokhata.util.showErrorMessage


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
        if((requireActivity() as MainActivity).businessId >= 0){
            viewModel.getAccountHeadList()
        }
        busDate = binding.edtBusDate
        busDate.setOnClickListener{
            requireActivity()!!.openDatePicker(busDate)
        }


        binding.btnSave.setOnClickListener{
            viewModel.createNewAccountHead(binding.edtAccHead.text.toString(),binding.edtBusDate.text.toString())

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
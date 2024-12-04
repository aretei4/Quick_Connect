package com.khaga.mobile.mokhata.account

import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider

import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.khaga.mobile.mokhata.MainActivity
import com.khaga.mobile.mokhata.R
import com.khaga.mobile.mokhata.contact.ContactInfo
import com.khaga.mobile.mokhata.contact.checkContactPermission
import com.khaga.mobile.mokhata.contact.pickContact
import com.khaga.mobile.mokhata.contact.requestContactPermission
import com.khaga.mobile.mokhata.databinding.FragmentAccountBinding
import com.khaga.mobile.mokhata.model.AccountModel

/**
 * A simple [Fragment] subclass as the default destination in the navigation.
 */
class AccountFragment : Fragment() {

    private var _binding: FragmentAccountBinding? = null
    private lateinit var addCustomer: FloatingActionButton
    private  lateinit var accViewModel:AccountViewModel
    private val binding get() = _binding!!
    var accList:List<AccountModel> = emptyList()
    private lateinit var recyclerAccsView: RecyclerView
    private lateinit var adapter :AccountAdapter

    private lateinit var totalG:TextView
    private lateinit var totalT:TextView

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        accViewModel =
            ViewModelProvider(this).get(AccountViewModel::class.java)
        _binding = FragmentAccountBinding.inflate(inflater, container, false)
        accViewModel.setView(binding.root,requireActivity())
        addCustomer =  binding.addNewCustomer

        recyclerAccsView = binding.rcvAccsLyt
        val layoutManager = LinearLayoutManager(activity)
        recyclerAccsView.layoutManager = layoutManager
        recyclerAccsView.setHasFixedSize(true)
        adapter = AccountAdapter(context as MainActivity,accViewModel,accList)
        recyclerAccsView.adapter = adapter

        accViewModel.getAccountList((context as MainActivity).businessId)

        totalG = binding.tvTotalAmtGave
        totalT = binding.tvAmtTotalTaken

        accViewModel.accountList.observe(requireActivity(), Observer { body ->
            adapter.refreshAdapter(body)
            adapter.sumAcc(totalG,totalT)
        })

        addCustomer.setOnClickListener {
            if ( (requireActivity()).checkContactPermission()){
                //allowed
                requireActivity().pickContact()
            }
            else{
                //not allowed, request
                requireActivity().requestContactPermission()
            }

        }

        return binding.root

    }

    fun onFragmentResult(contactInfo: ContactInfo) {
   Log.d("AccountFragment","inside fragmentresult"+contactInfo.toString())
    //     val isAccExists = adapter.isAccountExits(contactInfo.contactNumber!!.trim())
     //   viewModel.createNewAccount(contactInfo,!isAccExists)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

     /*   binding.buttonFirst.setOnClickListener {
            findNavController().navigate(R.id.action_FirstFragment_to_SecondFragment)
        }*/
    }

    override fun onStart() {
        super.onStart()
        accViewModel.getAccountList((context as MainActivity).businessId)
    }
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
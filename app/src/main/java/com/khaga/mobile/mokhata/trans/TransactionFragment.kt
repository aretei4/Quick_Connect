package com.khaga.mobile.mokhata.trans

import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.khaga.mobile.mokhata.MainActivity
import com.khaga.mobile.mokhata.R
import com.khaga.mobile.mokhata.account.AccountAdapter
import com.khaga.mobile.mokhata.account.AccountViewModel
import com.khaga.mobile.mokhata.contact.ContactInfo
import com.khaga.mobile.mokhata.databinding.FragmentTransactionBinding
import com.khaga.mobile.mokhata.model.AccountModel
import com.khaga.mobile.mokhata.model.TransModel
import com.khaga.mobile.mokhata.transentry.CounterApp
import com.khaga.mobile.mokhata.transentry.FloatingButtonExample

import com.khaga.mobile.mokhata.util.Constants
import com.khaga.mobile.mokhata.util.UserDetails

/**
 * A simple [Fragment] subclass as the default destination in the navigation.
 */
class TransactionFragment : Fragment() {

    val TAG = "TransactionFragment"
    private var _binding: FragmentTransactionBinding? = null
    private lateinit var btnGave: Button
    private lateinit var btnGot: Button
    private lateinit var tvGot:TextView
    private lateinit var tvGiven:TextView
    private lateinit var tvAccTotal:TextView

    var transList: List<TransModel> = emptyList()
    private lateinit var recyclerAccsView: RecyclerView

    private val binding get() = _binding!!
    private lateinit var adapter :TransactionAdapter
    private  lateinit var transViewModel: TransactionViewModel

    private lateinit var extraView: HashMap<String, TextView>
 //   var tag:String = "TransactionFragment"

    override fun onStart() {
        super.onStart()
        transViewModel.getTransactionList("")
        if(UserDetails.ACC_ID < 0){
          //  viewModel.updateAccID(UserDetails.SLECTED_CONTACT!!)
            this.findNavController().currentDestination!!.label = UserDetails.SLECTED_CONTACT!!.contactName
        }
    }
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        transViewModel =
            ViewModelProvider(this).get(TransactionViewModel::class.java)

        _binding = FragmentTransactionBinding.inflate(inflater, container, false)
        btnGave = _binding!!.btnYougave
        btnGot = _binding!!.btnYouGot


        btnGave.setOnClickListener {
            (requireActivity() as MainActivity).navigateFragment(R.id.transEnteryFragment)
            UserDetails.transName = Constants.GIVEN
        }
        btnGot.setOnClickListener {
            (requireActivity() as MainActivity).navigateFragment(R.id.transEnteryFragment)
            UserDetails.transName = Constants.TAKEN
        }

        recyclerAccsView = binding.rcvAccTransLyt
        val layoutManager = LinearLayoutManager(activity)
        recyclerAccsView.layoutManager = layoutManager
        recyclerAccsView.setHasFixedSize(true)
        adapter = TransactionAdapter(context as MainActivity,transViewModel,transList)
        recyclerAccsView.adapter = adapter
        transViewModel.setView(binding.root,requireActivity())

        tvGot = binding.tvAmtTransTaken
        tvGiven = binding.tvTotalTransAmtGave
        tvAccTotal = binding.tvTotalAccount

        extraView = HashMap<String, TextView>()
        extraView.put(Constants.TAKEN,tvGot)
        extraView.put(Constants.GIVEN,tvGiven)
        extraView.put(Constants.TOTAL,tvAccTotal)
        adapter.setExtraView(extraView)


        transViewModel.transList.observe(requireActivity(), Observer { body ->
            adapter.refreshAdapter(body)
            adapter.sumAcc()
        })

        return binding.root

    }

    fun onFragmentResult(contactInfo: ContactInfo) {
   Log.d("AccountFragment","inside fragmentresult"+contactInfo.toString())
    //     val isAccExists = adapter.isAccountExits(contactInfo.contactNumber!!.trim())
     //   viewModel.createNewAccount(contactInfo,!isAccExists)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        Log.d(TAG,"  selected contact"+UserDetails.SLECTED_CONTACT.toString())
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
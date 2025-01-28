package com.khaga.mobile.bakikhata.transentry


import android.os.Bundle
import android.text.Editable
import android.text.TextUtils
import android.text.TextWatcher
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import com.khaga.mobile.bakikhata.R
import com.khaga.mobile.bakikhata.databinding.FragmentTransactionEntryBinding
import com.khaga.mobile.bakikhata.model.TransModel
import com.khaga.mobile.bakikhata.util.Constants
import com.khaga.mobile.bakikhata.util.Constants.Companion.paymentList
import com.khaga.mobile.bakikhata.util.UserDetails
import com.khaga.mobile.bakikhata.util.openDatePicker
import com.khaga.mobile.bakikhata.util.showErrorMessage
import java.util.*


/**
 * A simple [Fragment] subclass as the default destination in the navigation.
 */
class TransactionEntryFragment : Fragment() {

    private var _binding: FragmentTransactionEntryBinding? = null
    private val binding get() = _binding!!
    private lateinit var viewModel: TransactionEntryViewModel
    private lateinit var chkInterest: CheckBox
    private lateinit var saveButton: Button
    private lateinit var accDate: TextView
    private lateinit var accIn: EditText
    private lateinit var edtAccAmt: EditText
    private lateinit var edtAccComment: EditText
    val TAG = "TransactionEntryFragment"
    private var modeTrans = paymentList.get(0)
  //  private  var accDetails: AccountModel? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        viewModel =
            ViewModelProvider(this).get(TransactionEntryViewModel::class.java)
        _binding = FragmentTransactionEntryBinding.inflate(inflater, container, false)
        viewModel.setView(binding.root,requireActivity())

        val adapter = ArrayAdapter(requireContext(),
          android.R.layout.simple_spinner_item,paymentList)

        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.idPaymentMode.adapter = adapter
        binding.idPaymentMode.onItemSelectedListener = object: AdapterView.OnItemSelectedListener{
            override fun onItemSelected(p0: AdapterView<*>?, p1: View?, p2: Int, p3: Long) {
                Log.d(TAG,p2.toString()+"  selected "+paymentList.get(p2))
                modeTrans = paymentList.get(p2)
            }

            override fun onNothingSelected(p0: AdapterView<*>?) {
                Log.d(TAG,"Nothing selected   slected item ")
                //  navigateFragment(R.id.businessEntryFragment)
                modeTrans = paymentList.get(0)
            }
        }

        binding.edtAccInterest.addTextChangedListener(
            object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                try {
                    var roi = binding.edtAccInterest.text
                    val pamt = binding.edtAccAmt.text.toString().toDouble()
                    val rtm = Math.round((roi.toString().toDouble()/100)*pamt)
                    binding.edtInterestPm.text = "Per Month Interest  "+rtm
                }catch (e:Exception){
                    Log.e(TAG," Problem occurs  "+e.message)
                }

            }

            override fun beforeTextChanged(
                s: CharSequence?,
                start: Int,
                count: Int,
                after: Int
            ) {
                // beforeTextChanged method
            }

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                // onTextChanged method
            }
        }
        )
        return binding.root

    }

    override fun onStart() {
        super.onStart()

        if(UserDetails.ACC_ID < 0){
            viewModel.updateAccID(UserDetails.SLECTED_CONTACT!!)
            this.findNavController().currentDestination!!.label = UserDetails.SLECTED_CONTACT!!.contactName
        }else{
            this.findNavController().currentDestination!!.label = UserDetails.ACC_NAME
        }
    }
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        saveButton = binding.btnSave
        accDate = binding.edtAccDate

        chkInterest = binding.interstCheckbox
        accIn = binding.edtAccInterest
        edtAccAmt = binding.edtAccAmt
        edtAccComment = binding.edtAccComment

   //     accDetails = UserDetails.SLECTED_ACC


        accDate.setOnClickListener{
            requireActivity()!!.openDatePicker(accDate)
        }
       if(UserDetails.transName!!.equals(Constants.GIVEN)){
           saveButton.setBackgroundResource(R.color.color_acc_gave)

        }else{
           saveButton.setBackgroundResource(R.color.color_acc_got)
        }

        chkInterest.setOnCheckedChangeListener{view,isCheked->
            if(isCheked){
                accIn.visibility = View.VISIBLE
                binding.edtInterestPm.visibility = View.VISIBLE
            }else{
                accIn.visibility = View.GONE
                binding.edtInterestPm.visibility = View.GONE
            }
        }

        saveButton.setOnClickListener {
            if(validateIput()){
                var trans = TransModel(
                    null,
                    UserDetails!!.transMobileNo!!,
                    accDate.text.toString(),
                    0.00,
                    0.00,
                    edtAccComment.text.toString(),
                    0.00,
                    "",
                    modeTrans

                )
                if(UserDetails.transName.equals(Constants.GIVEN)){
                    trans.transGave =  edtAccAmt.text.toString().toDouble()
                    trans.transGot = 0.00
                }else{
                    trans.transGot =  edtAccAmt.text.toString().toDouble()
                    trans.transGave = 0.00
                }
                if(!(TextUtils.isEmpty(accIn.text.toString()))){
                    trans.transInterest = accIn.text.toString().toDouble()
                }
                trans.interestDate = accDate.text.toString()
             //   prepareAccount()

                viewModel.saveTransDetails(trans)
              //  this.findNavController().popBackStack(R.id.transactionFragment,true)
            }

        }

    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private fun validateIput():Boolean{
        if(TextUtils.isEmpty(edtAccAmt.text.toString())){
            requireActivity().showErrorMessage(binding.root,"Please Enter Amount")
            return false
        }
        if(TextUtils.isEmpty(accDate.text.toString())){
            requireActivity().showErrorMessage(binding.root,"Please Enter Valid Date")
            return false
        }
        if(TextUtils.isEmpty(edtAccComment.text.toString())){
            requireActivity().showErrorMessage(binding.root,"Please Enter Comment")
            return false
        }

        return true
    }


}
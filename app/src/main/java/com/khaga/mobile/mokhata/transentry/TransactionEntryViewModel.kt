package com.khaga.mobile.mokhata.transentry


import android.app.Activity
import android.content.ContentValues.TAG
import android.util.Log
import android.view.View
import androidx.lifecycle.viewModelScope
import com.khaga.mobile.mokhata.BaseViewModel
import com.khaga.mobile.mokhata.MainActivity
import com.khaga.mobile.mokhata.R
import com.khaga.mobile.mokhata.contact.ContactInfo
import com.khaga.mobile.mokhata.db.AccountDetailsDb
import com.khaga.mobile.mokhata.db.TransactionDetailsDb
import com.khaga.mobile.mokhata.model.TransModel
import com.khaga.mobile.mokhata.repo.AccountDetailsRepo
import com.khaga.mobile.mokhata.repo.TransactionDetailsRepo
import com.khaga.mobile.mokhata.util.UserDetails
import com.khaga.mobile.mokhata.util.Util
import com.khaga.mobile.mokhata.util.showErrorMessage
import kotlinx.coroutines.launch


class TransactionEntryViewModel: BaseViewModel() {

    fun createAccount(contactInf: ContactInfo){
        val accDetails = AccountDetailsDb(contactInf.contactName,
            0.00,0.00,0.00
            ,contactInf.contactNumber, UserDetails.userLoginId,Util.formatDate())
        viewModelScope.launch {
            AccountDetailsRepo.getInstance(context as MainActivity).saveAccountDetials(accDetails,{isSucess ->

                if(isSucess){
                    UserDetails.ACC_ID = -1
                    UserDetails.ACC_NAME = contactInf.contactName!!
                    UserDetails.ACC_MOBILENO = contactInf.contactNumber!!
                    (context as MainActivity).showErrorMessage(view,(context as Activity).getString(
                        R.string.success_msg))
                }else{
                   Log.e(TAG," some problem occurs")
                }

            }
            )
        }
    }

    fun isAccExitsOrCreate(contactInf: ContactInfo):Boolean{
        val mobileNo = contactInf.contactNumber!!
        viewModelScope.launch {
            AccountDetailsRepo.getInstance(context as MainActivity).getAccExits(mobileNo)
            { isSucess, accList ->
                if (isSucess) {
                    if(!(accList!!.isEmpty())){
                        val accDtls = accList.get(0)
                        UserDetails.ACC_ID = accDtls.id
                        UserDetails.ACC_NAME = accDtls.accName!!
                        UserDetails.ACC_MOBILENO = accDtls.accMobile!!
                    }else{
                        createAccount(contactInf)
                    }
                  //  prepareTransList(transList!!)
                } else {
                    (context as MainActivity).showErrorMessage(view as View, "record failed")
                }
            }
        }
        return false
    }
    fun saveTransDetails(trans: TransModel) {
        viewModelScope.launch {

            val transDb = TransactionDetailsDb(UserDetails.ACC_ID!!,
                UserDetails.ACC_NAME,trans.transGave,trans.transGot,
                0.00,UserDetails.ACC_MOBILENO,trans.interestDate,trans.transInterest,
            trans.transComment,UserDetails.LEDGER_ID)

            TransactionDetailsRepo.getInstance(context as MainActivity).saveTransDetials(transDb, {

                if(it){
                    (context as MainActivity).navigateBack(R.id.transactionFragment)
                  Log.d(TAG," Successfuly recorded")
                }else{
                    (context as MainActivity).showErrorMessage(view as View,(context as Activity).getString(
                        R.string.error_msg))
                    Log.d(TAG," Failure recorded")
                }

            }
            )
        }

    }
}
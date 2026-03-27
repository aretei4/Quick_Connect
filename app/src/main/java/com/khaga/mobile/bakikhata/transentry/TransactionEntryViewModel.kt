package com.khaga.mobile.quick.transentry


import android.app.Activity
import android.content.ContentValues.TAG
import android.util.Log
import android.view.View
import androidx.lifecycle.viewModelScope
import com.khaga.mobile.quick.BaseViewModel
import com.khaga.mobile.quick.MainActivity
import com.khaga.mobile.quick.R
import com.khaga.mobile.quick.contact.ContactInfo
import com.khaga.mobile.quick.db.AccountHeadDb
import com.khaga.mobile.quick.db.TransactionDetailsDb
import com.khaga.mobile.quick.model.TransModel
import com.khaga.mobile.quick.repo.AccountDetailsRepo
import com.khaga.mobile.quick.repo.TransactionDetailsRepo
import com.khaga.mobile.quick.util.UserDetails
import com.khaga.mobile.quick.util.Util
import com.khaga.mobile.quick.util.showErrorMessage
import kotlinx.coroutines.launch


class TransactionEntryViewModel: BaseViewModel() {




    fun getAccountHeadList(){

        viewModelScope.launch {
            AccountDetailsRepo.getInstance(context as MainActivity).getAccountHeadist({isSucess,accHeadList: List<AccountHeadDb>? ->

                if(isSucess){

                    if(accHeadList!!.isNotEmpty()){
                        (context as MainActivity).setBusinessAccount(accHeadList!!)

                       (context as MainActivity).navigateFragment(R.id.accountFragment)

                    }
                }else{
                    (context as MainActivity).showErrorMessage(view,(context as Activity).getString(
                        R.string.success_msg))
                    Log.e(TAG," some problem occurs")
                }

            }
            )
        }
    }

    fun createNewAccountHead(accontHead: String,accontHeadDt: String,){
        val accDetails = AccountHeadDb(accontHead,accontHeadDt,
          Util.formatDate())
        viewModelScope.launch {
            AccountDetailsRepo.getInstance(context as MainActivity).saveAccountHead(accDetails,{isSucess ->

                if(isSucess){
                    UserDetails.ACC_ID = -1
                  (context as MainActivity).showErrorMessage(view,(context as Activity).getString(
                        R.string.success_msg))
                    getAccountHeadList()
                }else{
                    Log.e(TAG," some problem occurs")
                }

            }
            )
        }
    }


    fun saveTransDetails(trans: TransModel) {
        viewModelScope.launch {

            val transDb = TransactionDetailsDb(UserDetails.ACC_ID!!,
                UserDetails.ACC_NAME,trans.transGave,trans.transGot,
                0.00,UserDetails.ACC_MOBILENO,trans.interestDate,trans.transInterest,
            trans.transComment,""+UserDetails.userLoginId,trans.transMode)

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

    fun updateAccID(accModel: ContactInfo){
        viewModelScope.launch {
            AccountDetailsRepo.getInstance(context as MainActivity).getAccExits(accModel.contactName!!, UserDetails.userLoginId)
            { isSucess, accList ->
                if (isSucess) {
                    if(!(accList!!.isEmpty())){
                        val accDtls = accList.get(0)
                        UserDetails.ACC_ID = accDtls.id
                        UserDetails.ACC_NAME = accDtls.accName!!
                        UserDetails.ACC_MOBILENO = accDtls.accMobile!!
                    }
                    //  prepareTransList(transList!!)
                } else {
                    (context as MainActivity).showErrorMessage(view as View, "record failed")
                }
            }
        }
    }
}
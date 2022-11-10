package com.khaga.mobile.mokhata.account


import android.app.Activity
import android.util.Log
import android.view.View
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.khaga.mobile.mokhata.BaseViewModel
import com.khaga.mobile.mokhata.MainActivity
import com.khaga.mobile.mokhata.R
import com.khaga.mobile.mokhata.contact.ContactInfo
import com.khaga.mobile.mokhata.db.AccountDetailsDb
import com.khaga.mobile.mokhata.model.AccountModel
import com.khaga.mobile.mokhata.repo.AccountDetailsRepo
import com.khaga.mobile.mokhata.util.Constants
import com.khaga.mobile.mokhata.util.UserDetails
import com.khaga.mobile.mokhata.util.Util
import com.khaga.mobile.mokhata.util.showErrorMessage
import kotlinx.coroutines.launch


class AccountViewModel: BaseViewModel() {
    var adapter:AccountAdapter? = null
    val accountList = MutableLiveData<List<AccountModel>>()
    val TAG = "AccountViewModel"
    fun deleteAccount(accDetails:AccountModel,addapter: AccountAdapter){

        viewModelScope.launch {
            AccountDetailsRepo.getInstance(context as MainActivity).deleteAccountDetials(accDetails)
            { isSucess->
                if (isSucess) {
                    addapter.removeAcc(accDetails)
                    (context as MainActivity).showErrorMessage(view as View, (context as Activity).getString(
                        R.string.success_msg))
                } else {
                    (context as MainActivity).showErrorMessage(view as View,  (context as Activity).getString(
                        R.string.error_msg))
                }
            }
        }
    }
    fun accountetails(accDetails:AccountModel){
        UserDetails.ACC_ID = accDetails.accId!!
        UserDetails.ACC_NAME = accDetails.accName!!
        UserDetails.ACC_MOBILENO = accDetails.accMobileNo!!
        (context as MainActivity).navigateFragment(R.id.transactionFragment)
    }
    fun getAccountList(mobileNo:String){
        val acList:List<AccountDetailsDb> = emptyList()
        viewModelScope.launch {
            AccountDetailsRepo.getInstance(context as MainActivity).getAccountList(mobileNo)
            { isSucess, acList ->
                if (isSucess) {
                    prepareAccList(acList!!)
                } else {
                    (context as MainActivity).showErrorMessage(view as View, "record failed")
                }
            }
        }
    }

    private fun prepareAccList(acList:List<AccountDetailsDb>){
    var accList = ArrayList<AccountModel>()
    var accModel:AccountModel ? = null
    for(acc in acList){
        Log.d(TAG,""+acc.id+ " accccc ****************8 "+ acc.toString())
        accModel = AccountModel(acc.id,acc.accName,acc.accMobile,acc.accGiven,acc.accTaken,0.00)
       // accModel = AccountModel(acc.id!!,)
        accList.add(accModel)
    }
    accountList.value = accList
}


}
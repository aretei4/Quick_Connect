package com.khaga.mobile.mokhata.account


import android.app.Activity
import android.content.ContentValues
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
       // if(accDetails.accId!! < 0){
        //    updateAccID(accDetails)
       // }else{
            UserDetails.ACC_ID = accDetails.accId!!
       // }

        UserDetails.ACC_NAME = accDetails.accName!!
        UserDetails.ACC_MOBILENO = accDetails.accMobileNo!!
        (context as MainActivity).navigateFragment(R.id.transactionFragment)
    }

    fun getAccountList(mobileNo:Int){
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
fun updateAccount(contactInfo: ContactInfo){

    var accModel = AccountModel(-1,contactInfo.contactName,contactInfo.contactNumber,0.00,0.00,0.00)
    var accList:List<AccountModel> = accountList.value!!
    var arrList:ArrayList<AccountModel> = ArrayList<AccountModel>(accList)
    arrList.add(accModel)
    accountList.value = arrList
    // accountList.value.
}
    fun updateAccID(contactInf: ContactInfo,onResult:(isSucess: Boolean,accDetails: AccountModel?)-> Unit){
        viewModelScope.launch {
            AccountDetailsRepo.getInstance(context as MainActivity).getAccExits(contactInf.contactNumber!!, UserDetails.userLoginId)
            { isSucess, accList ->
                if (isSucess) {
                    if(!(accList!!.isEmpty())){
                        val accDtls = accList.get(0)
                        UserDetails.ACC_ID = accDtls.id
                        UserDetails.ACC_NAME = accDtls.accName!!
                        UserDetails.ACC_MOBILENO = accDtls.accMobile!!
                        var accModel = AccountModel(accDtls.id,accDtls.accName!!,accDtls.accMobile!!,0.00,0.00,0.00)
                        onResult(true,accModel)
                    }
                    //  prepareTransList(transList!!)
                } else {
                    (context as MainActivity).showErrorMessage(view as View, "record failed")
                }
            }
        }
    }
    fun isAccExitsOrCreate(contactInf: ContactInfo,
                           onResult:(isSucess: Boolean,accDetails: AccountModel?)-> Unit){
        val mobileNo = contactInf.contactNumber!!
        viewModelScope.launch {
            AccountDetailsRepo.getInstance(context as MainActivity).getAccExits(mobileNo, UserDetails.userLoginId)
            { isSucess, accList ->
                if (isSucess) {
                    if(!(accList!!.isEmpty())){
                        val accDtls = accList.get(0)
                        UserDetails.ACC_ID = accDtls.id
                        UserDetails.ACC_NAME = accDtls.accName!!
                        UserDetails.ACC_MOBILENO = accDtls.accMobile!!
                        var accModel = AccountModel(accDtls.id,accDtls.accName!!,accDtls.accMobile!!,0.00,0.00,0.00)
                        onResult(true,accModel)
                    }else{
                        createAccount(contactInf,onResult)
                    }
                    //  prepareTransList(transList!!)
                } else {
                    (context as MainActivity).showErrorMessage(view as View, "record failed")
                }
            }
        }
       // return false
    }

    fun createAccount(contactInf: ContactInfo,
                      onResult:(isSucess: Boolean,accDetails: AccountModel?)-> Unit){
        val accDetails = AccountDetailsDb(contactInf.contactName,
            0.00,0.00,0.00
            ,contactInf.contactNumber, UserDetails.userLoginId,Util.formatDate())
        viewModelScope.launch {
            AccountDetailsRepo.getInstance(context as MainActivity).saveAccountDetials(accDetails,{isSucess ->

                if(isSucess){
                    updateAccID(contactInf,onResult)
                  /*  (context as MainActivity).showErrorMessage(view,(context as Activity).getString(
                        R.string.success_msg))*/

                }else{
                    Log.e(ContentValues.TAG," some problem occurs")
                }

            }
            )
        }
    }
}
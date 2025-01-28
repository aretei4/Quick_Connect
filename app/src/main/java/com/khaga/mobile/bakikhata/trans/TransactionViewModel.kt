package com.khaga.mobile.bakikhata.trans

import android.app.Activity
import android.util.Log
import android.view.View
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.khaga.mobile.bakikhata.BaseViewModel
import com.khaga.mobile.bakikhata.MainActivity
import com.khaga.mobile.bakikhata.R
import com.khaga.mobile.bakikhata.db.TransactionDetailsDb
import com.khaga.mobile.bakikhata.model.TransModel
import com.khaga.mobile.bakikhata.repo.TransactionDetailsRepo
import com.khaga.mobile.bakikhata.util.showErrorMessage
import kotlinx.coroutines.launch
import java.util.*
import kotlin.collections.ArrayList


class TransactionViewModel: BaseViewModel() {
    var adapter:TransactionAdapter? = null
    var transList = MutableLiveData<List<TransModel>>()
    val TAG = "TransactionViewModel"
    fun getTransactionList(mobileNo:String){
        val transList:List<TransactionDetailsDb> = emptyList()
        viewModelScope.launch {
            TransactionDetailsRepo.getInstance(context as MainActivity).getTransList(mobileNo)
            { isSucess, transList ->
                if (isSucess) {
                    prepareTransList(transList!!)
                } else {
                    (context as MainActivity).showErrorMessage(view as View, "record failed")
                }
            }
        }
    }
    private fun prepareTransList(traList:List<TransactionDetailsDb> ){
        var transLs = ArrayList<TransModel>()
        var transModel:TransModel ? = null
        for(trans in traList){
        Log.d(TAG,"   "+trans.toString())
            transModel = TransModel(""+trans.id,trans.accMobile,
               trans.lastUpdate ,trans.accGiven,trans.accTaken,trans.transComm,trans.roi
                ,trans.lastUpdate,trans.modeTrans)
            transLs.add(transModel)
        }
        transList.value = transLs
    }

    fun deleteTrans(transDetails: TransModel, addapter: TransactionAdapter){
        viewModelScope.launch {
        TransactionDetailsRepo.getInstance(context as MainActivity).deleteTransDetials(transDetails, {isSucess ->
            if(isSucess){

              //  addapter.removeAcc(transDetails)
                (context as MainActivity).showErrorMessage(view as View,(context as Activity).getString(
                    R.string.success_msg))
            }else{
                (context as MainActivity).showErrorMessage(view as View,(context as Activity).getString(
                    R.string.error_msg))
            }

        })
        }
    }
    fun interestTrans(transDetails:TransModel){

    }
}
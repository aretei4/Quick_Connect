package com.khaga.mobile.mokhata.trans

import android.app.Activity
import android.content.ContentValues.TAG
import android.os.Bundle
import android.util.Log
import android.view.View
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.Observer
import androidx.lifecycle.viewModelScope
import com.google.android.material.snackbar.Snackbar
import com.khaga.mobile.mokhata.BaseViewModel
import com.khaga.mobile.mokhata.MainActivity
import com.khaga.mobile.mokhata.R
import com.khaga.mobile.mokhata.db.AccountDetailsDb
import com.khaga.mobile.mokhata.db.TransactionDetailsDb
import com.khaga.mobile.mokhata.model.AccountModel
import com.khaga.mobile.mokhata.model.TransModel
import com.khaga.mobile.mokhata.repo.AccountDetailsRepo
import com.khaga.mobile.mokhata.repo.TransactionDetailsRepo
import com.khaga.mobile.mokhata.util.showErrorMessage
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
                ,trans.lastUpdate)
            transLs.add(transModel)
        }
        transList.value = transLs
    }

    fun deleteTrans(transDetails: TransModel, addapter: TransactionAdapter){
        viewModelScope.launch {
        TransactionDetailsRepo.getInstance(context as MainActivity).deleteTransDetials(transDetails, {isSucess ->
            if(isSucess){
                addapter.removeAcc(transDetails)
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
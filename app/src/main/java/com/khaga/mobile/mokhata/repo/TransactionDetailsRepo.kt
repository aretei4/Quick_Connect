package com.khaga.mobile.mokhata.repo

import android.app.Activity
import android.util.Log
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.khaga.mobile.mokhata.BaseActivity
import com.khaga.mobile.mokhata.db.AccountDetailsDb
import com.khaga.mobile.mokhata.db.MoKhataDatabase
import com.khaga.mobile.mokhata.db.TransactionDetailsDb
import com.khaga.mobile.mokhata.model.TransModel
import com.khaga.mobile.mokhata.util.UserDetails
import java.util.ArrayList

class TransactionDetailsRepo(val activity: Activity) {
    private lateinit var moKhataDb: MoKhataDatabase
    val TAG = "AccountDetailsRepo"
    companion object{
        private var INSTANCE:TransactionDetailsRepo?= null
        fun getInstance(activity: Activity)= INSTANCE?:TransactionDetailsRepo(activity).also{

            INSTANCE = it
        }
    }

    suspend fun saveTransDetials(transDetails: TransactionDetailsDb?,onResult:(isSucess: Boolean)-> Unit){
        moKhataDb = (activity as BaseActivity).getAppDb()
        try{
            val transDao = moKhataDb.transactionDetailsDao()
            val accDao = moKhataDb.accountDetailsDao()
            var list: ArrayList<TransactionDetailsDb> = ArrayList<TransactionDetailsDb>()
            list.add(transDetails!!)
            transDao.insertAll(list)
            Log.d(TAG,"   account slect "+UserDetails.ACC_ID)
            accDao.updateAccbalance(UserDetails.ACC_ID,
            UserDetails.ACC_GIVEN_AMT!!+transDetails!!.accGiven!!,
            UserDetails.ACC_TAKEN_AMT!!+transDetails!!.accTaken!!
                ,UserDetails.ACC_TOTAL_AMT!!)
            onResult(true)
    }catch (e:Exception){
        Log.e(TAG," PROBLEM "+e.printStackTrace())
        e.printStackTrace()
        onResult(false)
        }
    }
    suspend fun deleteTransDetials(transDetails: TransModel,onResult:(isSucess: Boolean)-> Unit){
        moKhataDb = (activity as BaseActivity).getAppDb()
        try{
            val transDao = moKhataDb.transactionDetailsDao()
            transDao.delete(transDetails.id!!.toInt())

            onResult(true)
        }catch (e:Exception){
            onResult(false)
        }
    }

    suspend fun getTransList(mobileNo:String,
                               onResult:(isSucess: Boolean,transDetails: List<TransactionDetailsDb>?)-> Unit){
        moKhataDb = (activity as BaseActivity).getAppDb()
        try{
            val transDao = moKhataDb.transactionDetailsDao()
        //   val totalGiven = transDao.totalTrans(UserDetails.ACC_ID)
          //  val totalTaken = transDao.totalTaken(UserDetails.ACC_ID)
            //Log.d(TAG,""+totalGiven+" Total Given amount "+totalTaken+ " for account id "+UserDetails.ACC_ID)
            val transList:List<TransactionDetailsDb> = transDao.getAll(UserDetails.ACC_ID)
            onResult(true,transList)
        }catch (e:Exception){
            Log.e(TAG," exce[tion "+e.printStackTrace())
            onResult(false,null)
        }
    }

}
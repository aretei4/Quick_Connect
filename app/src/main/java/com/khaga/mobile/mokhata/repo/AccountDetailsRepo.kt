package com.khaga.mobile.mokhata.repo

import android.app.Activity
import android.content.ContentValues
import android.util.Log
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.khaga.mobile.mokhata.BaseActivity
import com.khaga.mobile.mokhata.db.AccountDetailsDb
import com.khaga.mobile.mokhata.db.AccountHeadDb
import com.khaga.mobile.mokhata.db.MoKhataDatabase
import com.khaga.mobile.mokhata.db.TransactionDetailsDb
import com.khaga.mobile.mokhata.model.AccountModel
import com.khaga.mobile.mokhata.util.UserDetails
import java.util.ArrayList

class AccountDetailsRepo(val activity: Activity) {
    private lateinit var moKhataDb: MoKhataDatabase
    val TAG = "AccountDetailsRepo"
    companion object{
        private var INSTANCE:AccountDetailsRepo?= null
        fun getInstance(activity: Activity)= INSTANCE?:AccountDetailsRepo(activity).also{

            INSTANCE = it
        }
    }

    suspend fun getAccountHeadist(
        onResult:(isSucess: Boolean,transDetails: List<AccountHeadDb>?)-> Unit){
        moKhataDb = (activity as BaseActivity).getAppDb()
        try{
            val transDao = moKhataDb.accountHeadDao()
            val transList:List<AccountHeadDb> = transDao.getAll()
            onResult(true,transList)
        }catch (e:Exception){
            Log.e(ContentValues.TAG," exce[tion "+e.printStackTrace())
            onResult(false,null)
        }
    }

    suspend fun saveAccountHead(accHead: AccountHeadDb?, onResult:(isSucess: Boolean)-> Unit){
        moKhataDb = (activity as BaseActivity).getAppDb()
        try{
            val accDao = moKhataDb.accountHeadDao()
            var list: ArrayList<AccountHeadDb> = ArrayList<AccountHeadDb>()
            list.add(accHead!!)
            accDao.insertAll(list)
            onResult(true)
        }catch (e:Exception){
            onResult(false)
        }
    }

    suspend fun saveAccountDetials(accDetails: AccountDetailsDb,onResult:(isSucess: Boolean)-> Unit){
        moKhataDb = (activity as BaseActivity).getAppDb()
        try{
            val accDao = moKhataDb.accountDetailsDao()
            var list: ArrayList<AccountDetailsDb> = ArrayList<AccountDetailsDb>()
            list.add(accDetails!!)
            accDao.insertAll(list)
            onResult(true)
    }catch (e:Exception){
        Log.e(TAG,"  error occurs "+e.message)
        onResult(false)
        }
    }
    suspend fun deleteAccountDetials(accDetails: AccountModel, onResult:(isSucess: Boolean)-> Unit){
        moKhataDb = (activity as BaseActivity).getAppDb()
        try{
            val accDao = moKhataDb.accountDetailsDao()
            val transDao = moKhataDb.transactionDetailsDao()
            accDao.delete(accDetails.accId!!)
            transDao.deleteAccTrans(UserDetails.ACC_ID!!.toInt())
            onResult(true)
        }catch (e:Exception){
            onResult(false)
        }
    }

    suspend fun getAccountList(mobileNo:Int,
                               onResult:(isSucess: Boolean,accDetails: List<AccountDetailsDb>?)-> Unit){
        moKhataDb = (activity as BaseActivity).getAppDb()
        try{
            val accDao = moKhataDb.accountDetailsDao()
            val acList:List<AccountDetailsDb> = accDao.getAll(mobileNo)
            onResult(true,acList)
        }catch (e:Exception){
            Log.e(TAG," exce[tion "+e.printStackTrace())
            onResult(false,null)
        }
    }

    suspend fun getAccExits(mobileNo:String,businessId:Int,
                               onResult:(isSucess: Boolean,accDetails: List<AccountDetailsDb>?)-> Unit){
        moKhataDb = (activity as BaseActivity).getAppDb()
        try{
            val accDao = moKhataDb.accountDetailsDao()
            val acList:List<AccountDetailsDb> = accDao.getAccountExits(mobileNo,businessId)
            onResult(true,acList)
        }catch (e:Exception){
            Log.e(TAG," exce[tion "+e.printStackTrace())
            onResult(false,null)
        }
    }

}
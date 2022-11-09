package com.khaga.mobile.mokhata.db

import androidx.lifecycle.LiveData
import androidx.room.*
import com.khaga.mobile.mokhata.model.TransModel

@Dao
interface TransactionDetailsDao {

    @Query("SELECT * FROM TransactionDetails  where accId=:accId")
    suspend fun getAll(accId:Int?): List<TransactionDetailsDb>


    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(appDb: List<TransactionDetailsDb>)

    @Query("DELETE  FROM TransactionDetails WHERE Id=:transId")
    suspend fun delete(transId:Int)

    @Query("DELETE  FROM TransactionDetails WHERE accId=:accId")
    suspend fun deleteAccTrans(accId:Int)

    /* @Query("SELECT SUM('accGiven')  FROM TransactionDetails where accId=:accId ")
     suspend fun totalTrans(accId:Int?): Double

     @Query("SELECT SUM('accTaken')  FROM TransactionDetails where accId=:accId ")
     suspend fun totalTaken(accId:Int?): LiveData<Double>


     @Query("UPDATE AccountDetails SET orgname=:orgName,orgmobile=:orgMobile,empid=:empId,empname=:empName,empmobile=:empMobile,seckey=:secKey")
     suspend fun update(orgName:String?,
                        orgMobile:String?,
                        empId:Int?,
                        empName:String?,
                        empMobile:String?,
                        secKey:String
                        )
 */
}

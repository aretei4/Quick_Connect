package com.khaga.mobile.bakikhata.db

import androidx.room.*

@Dao
interface AccountDetailsDao {

    @Query("SELECT * FROM AccountDetails where loginId=:loginId")
    suspend fun getAll(loginId:Int): List<AccountDetailsDb>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(appDb: List<AccountDetailsDb>)

    @Query("DELETE  FROM AccountDetails where id = :accId ")
    suspend fun delete(accId:Int)
;
    @Query("SELECT * FROM AccountDetails where accMobile =:mobileno AND loginId = :businessId")
    suspend fun getAccountExits(mobileno:String,businessId:Int): List<AccountDetailsDb>

    @Query("UPDATE AccountDetails SET accGiven=:accG,accTaken= :accT,prevBalance=:accP where id =:accId")
    suspend fun updateAccbalance(accId:Int,
    accG:Double,
    accT:Double,
    accP:Double
    )
/*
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

package com.khaga.mobile.bakikhata.db

import androidx.room.*

@Dao
interface AccountHeadDao {

    @Query("SELECT * FROM AccountHead")
    suspend fun getAll(): List<AccountHeadDb>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(appDb: List<AccountHeadDb>)

    @Query("DELETE  FROM AccountHead where achId = :achId ")
    suspend fun delete(achId:Int)

}

package com.khaga.mobile.bakikhata.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase


@Database(entities = [AccountDetailsDb::class,TransactionDetailsDb::class,AccountHeadDb::class], version = 6, exportSchema = false)
abstract class MoKhataDatabase : RoomDatabase() {
    abstract fun accountDetailsDao(): AccountDetailsDao
    abstract fun transactionDetailsDao(): TransactionDetailsDao
    abstract fun accountHeadDao(): AccountHeadDao


    companion object{
        @Volatile
        private var instance:MoKhataDatabase?= null
        fun getDataBase(context: Context):MoKhataDatabase{
            val temInstace = instance
            if(temInstace !=null){
                return temInstace
            }
            synchronized(this){
                val INSTANCETEMP = Room.databaseBuilder(
                    context.applicationContext,
                    MoKhataDatabase::class.java,
                    "mokhata_database.db"
                ) .addMigrations()
                    .build()
                instance = INSTANCETEMP
            }
            return instance!!
        }
    }


}

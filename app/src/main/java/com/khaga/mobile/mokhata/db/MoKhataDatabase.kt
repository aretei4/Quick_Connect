package com.khaga.mobile.mokhata.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase


@Database(entities = [AccountDetailsDb::class,TransactionDetailsDb::class], version = 3)
abstract class MoKhataDatabase : RoomDatabase() {
    abstract fun accountDetailsDao(): AccountDetailsDao
    abstract fun transactionDetailsDao(): TransactionDetailsDao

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
                ) .fallbackToDestructiveMigration()
                    .build()
                instance = INSTANCETEMP
            }
            return instance!!
        }
    }
}

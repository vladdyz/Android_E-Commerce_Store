package com.vlad.example.vladislavzolotukhin_e_commercestore

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [Shoe::class, Cart::class], version = 2)
abstract class AppDatabase : RoomDatabase() {
    abstract fun shoeDao() : ShoeDao
    abstract fun cartDao() : CartDao

    companion object {
        // correction made to make sure only one database exists, do not create multiple!
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                // implementation taken from code example in lecture
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "product-database"
                ).fallbackToDestructiveMigration().build()
                INSTANCE = instance
                instance
            }
        }
    }
}
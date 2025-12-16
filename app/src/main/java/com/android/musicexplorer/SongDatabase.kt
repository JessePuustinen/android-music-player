package com.android.musicexplorer

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [Biisi::class], version = 1)
abstract class BiisiTietokanta : RoomDatabase() {
    abstract fun biisiDao(): BiisiDao

    companion object {
        @Volatile
        private var INSTANSSI: BiisiTietokanta? = null

        fun getInstance(konteksti: Context): BiisiTietokanta {
            return INSTANSSI ?: synchronized(this) {
                val instanssi = Room.databaseBuilder(
                    konteksti.applicationContext,
                    BiisiTietokanta::class.java,
                    "Biisitietokanta.db"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANSSI = instanssi
                instanssi
            }
        }
    }
}
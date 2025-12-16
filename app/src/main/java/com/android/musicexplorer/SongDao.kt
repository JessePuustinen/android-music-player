package com.android.musicexplorer

import androidx.lifecycle.LiveData
import androidx.room.*

@Dao
interface BiisiDao {
    @Query("SELECT * FROM biisi")
    fun haeKaikki(): LiveData<List<Biisi>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun lisaa(biisi: Biisi)

    @Update
    fun paivita(biisi: Biisi)

    @Query("SELECT * FROM biisi WHERE onSuosikki = 1")
    fun haeSuosikit(): LiveData<List<Biisi>>

    @Delete
    fun poista(biisi: Biisi)
}
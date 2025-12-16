package com.android.musicexplorer

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "biisi")
data class Biisi(
    @PrimaryKey(autoGenerate = true)
    val id: Long? = null,
    val nimi: String,
    val tyylilaji: String,
    val kestoSekunteina: Int,
    val arvosana: Float,
    val toistoKerrat: Int,
    val onSuosikki: Boolean,
    val uri: String
)
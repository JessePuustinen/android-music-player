package com.android.musicexplorer

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.findNavController
import androidx.navigation.ui.setupWithNavController

import com.google.android.material.bottomnavigation.BottomNavigationView

class PaaToiminto : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val navigointiOhjain = findNavController(R.id.nav_host_fragment)
        val alaNavigointiNakyma = findViewById<BottomNavigationView>(R.id.bottom_nav)
        alaNavigointiNakyma.setupWithNavController(navigointiOhjain)

        val biisiDao = BiisiTietokanta.getInstance(this).biisiDao()
        lisaaOletusBiisit(this, biisiDao)
    }

    private fun lisaaOletusBiisit(konteksti: android.content.Context, biisiDao: BiisiDao) {
        biisiDao.haeKaikki().observe(this) { olemassaOlevatBiisit ->
            if (olemassaOlevatBiisit.isNullOrEmpty()) {
                val oletusBiisit = listOf(
                    Biisi(
                        nimi = "JoJoTesti1",
                        tyylilaji = "Pop",
                        kestoSekunteina = 120,
                        arvosana = 4.5f,
                        toistoKerrat = 0,
                        onSuosikki = false,
                        uri = "android.resource://${konteksti.packageName}/${R.raw.song1}"
                    ),
                    Biisi(
                        nimi = "JoJoTesti2",
                        tyylilaji = "Rock",
                        kestoSekunteina = 150,
                        arvosana = 4.0f,
                        toistoKerrat = 0,
                        onSuosikki = false,
                        uri = "android.resource://${konteksti.packageName}/${R.raw.song2}"
                    )
                )
                Thread {
                    oletusBiisit.forEach { biisiDao.lisaa(it) }
                }.start()
            }
        }
    }
}
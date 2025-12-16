package com.android.musicexplorer

import android.content.Context
import android.content.SharedPreferences
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.fragment.app.Fragment

class ProfiiliFragmentti : Fragment() {

    private lateinit var biisiDao: BiisiDao
    private lateinit var jaetutAsetukset: SharedPreferences

    private lateinit var kayttajaNimiTeksti: TextView
    private lateinit var muokkaaNimiKentta: EditText
    private lateinit var tallennaNimiNappi: Button

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        val nakyma = inflater.inflate(R.layout.fragment_profile, container, false)

        kayttajaNimiTeksti = nakyma.findViewById(R.id.text_user_name)
        muokkaaNimiKentta = nakyma.findViewById(R.id.edit_text_name)
        tallennaNimiNappi = nakyma.findViewById(R.id.button_save_name)

        val kokonaisAikaTeksti = nakyma.findViewById<TextView>(R.id.total_time)
        val biisienMaaraTeksti = nakyma.findViewById<TextView>(R.id.total_songs)
        val toistojenMaaraTeksti = nakyma.findViewById<TextView>(R.id.total_played)

        jaetutAsetukset = requireContext().getSharedPreferences("kayttaja_asetukset", Context.MODE_PRIVATE)
        val tallennettuNimi = jaetutAsetukset.getString("kayttaja_nimi", null)

        kayttajaNimiTeksti.setOnClickListener {
            muokkaaNimiKentta.setText(kayttajaNimiTeksti.text)
            kayttajaNimiTeksti.visibility = View.GONE
            muokkaaNimiKentta.visibility = View.VISIBLE
            tallennaNimiNappi.visibility = View.VISIBLE
        }

        if (!tallennettuNimi.isNullOrBlank()) {

            kayttajaNimiTeksti.text = tallennettuNimi
            kayttajaNimiTeksti.visibility = View.VISIBLE
            muokkaaNimiKentta.visibility = View.GONE
            tallennaNimiNappi.visibility = View.GONE
        } else {

            muokkaaNimiKentta.visibility = View.VISIBLE
            tallennaNimiNappi.visibility = View.VISIBLE
            kayttajaNimiTeksti.visibility = View.GONE
        }



        tallennaNimiNappi.setOnClickListener {
            val uusiNimi = muokkaaNimiKentta.text.toString()
            if (uusiNimi.isNotBlank()) {
                jaetutAsetukset.edit().putString("kayttaja_nimi", uusiNimi).apply()
                kayttajaNimiTeksti.text = uusiNimi
                kayttajaNimiTeksti.visibility = View.VISIBLE
                muokkaaNimiKentta.visibility = View.GONE
                tallennaNimiNappi.visibility = View.GONE
            }
        }

        biisiDao = BiisiTietokanta.getInstance(requireContext()).biisiDao()
        biisiDao.haeKaikki().observe(viewLifecycleOwner) { biisit ->
            val biisienMaara = biisit.size
            val toistojenMaara = biisit.sumOf { it.toistoKerrat }
            val kokonaisSekunnit = biisit.sumOf { it.toistoKerrat * it.kestoSekunteina }

            val paivat = kokonaisSekunnit / 86400
            val tunnit = (kokonaisSekunnit % 86400) / 3600
            val minuutit = (kokonaisSekunnit % 3600) / 60
            val sekunnit = kokonaisSekunnit % 60

            kokonaisAikaTeksti.text = getString(R.string.total_time_format, paivat, tunnit, minuutit, sekunnit)
            biisienMaaraTeksti.text = getString(R.string.total_songs_format, biisienMaara)
            toistojenMaaraTeksti.text = getString(R.string.total_played_format, toistojenMaara)
        }

        return nakyma
    }
}

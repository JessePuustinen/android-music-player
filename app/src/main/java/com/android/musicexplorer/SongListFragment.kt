package com.android.musicexplorer

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.media.MediaMetadataRetriever
import android.media.MediaPlayer
import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
import android.view.*
import android.widget.Button
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import java.io.File
import java.io.FileOutputStream

class BiisiListaFragmentti : Fragment() {

    private lateinit var sovitin: BiisiSovitin
    private lateinit var biisiDao: BiisiDao
    private var mediasoitin: MediaPlayer? = null
    private var nykyinenBiisi: Biisi? = null
    private var soitetaan: Boolean = false

    private val audioValitsinLaukaisin = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { tulos ->
        if (tulos.resultCode == Activity.RESULT_OK) {
            tulos.data?.data?.let { uri ->
                lisaaBiisiUrilla(uri)
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        val nakyma = inflater.inflate(R.layout.fragment_song_list, container, false)

        val kierratysNakyma = nakyma.findViewById<RecyclerView>(R.id.recycler_view)
        biisiDao = BiisiTietokanta.getInstance(requireContext()).biisiDao()

        sovitin = BiisiSovitin(
            suosikkiKlikattu = { biisi -> vaihdaSuosikki(biisi) },
            soittoPausiKlikattu = { biisi -> vaihdaSoittoPausi(biisi) },
            poistoKlikattu = { biisi -> poistaBiisi(biisi) },
            nykyinenBiisiId = nykyinenBiisi?.id,
            soitetaan = soitetaan
        )
        kierratysNakyma.adapter = sovitin
        kierratysNakyma.layoutManager = LinearLayoutManager(requireContext())

        val nappiValitseAudio = nakyma.findViewById<Button>(R.id.button_pick_audio)
        nappiValitseAudio.setOnClickListener {
            avaaAudioValitsin()
        }

        biisiDao.haeKaikki().observe(viewLifecycleOwner) {
            sovitin.submitList(it)
        }

        return nakyma
    }

    private fun avaaAudioValitsin() {
        val aikomus = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "*/*"
            putExtra(Intent.EXTRA_MIME_TYPES, arrayOf("audio/*", "video/mp4"))
        }
        audioValitsinLaukaisin.launch(aikomus)
    }

    private fun lisaaBiisiUrilla(uri: Uri) {
        val konteksti = requireContext()
        val metaDataHakija = MediaMetadataRetriever()
        try {
            metaDataHakija.setDataSource(konteksti, uri)
            val nimi = haeTiedostonimi(uri)
            val kestoMs = metaDataHakija.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toIntOrNull() ?: 0
            val tyylilaji = metaDataHakija.extractMetadata(MediaMetadataRetriever.METADATA_KEY_GENRE) ?: "Unknown"
            val kestoSekunteina = kestoMs / 1000

            val kopioituPolku = kopioiTiedosto(konteksti, uri, nimi)
            if (kopioituPolku == null) {
                Toast.makeText(konteksti, "Epäonnistui", Toast.LENGTH_SHORT).show()
                return
            }

            val uusiBiisi = Biisi(
                nimi = nimi,
                tyylilaji = tyylilaji,
                kestoSekunteina = kestoSekunteina,
                arvosana = 0f,
                toistoKerrat = 0,
                onSuosikki = false,
                uri = kopioituPolku
            )

            Thread {
                biisiDao.lisaa(uusiBiisi)
            }.start()

            Toast.makeText(konteksti, "Lisätty: $nimi", Toast.LENGTH_SHORT).show()

        } catch (e: Exception) {
            Toast.makeText(konteksti, "Epäonnistui", Toast.LENGTH_SHORT).show()
            e.printStackTrace()
        } finally {
            metaDataHakija.release()
        }
    }

    private fun haeTiedostonimi(uri: Uri): String {
        var nimi = "Tuntematon"
        val kursori = requireContext().contentResolver.query(uri, null, null, null, null)
        kursori?.use {
            if (it.moveToFirst()) {
                val indeksi = it.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (indeksi >= 0) {
                    nimi = it.getString(indeksi)
                }
            }
        }
        return nimi
    }

    private fun vaihdaSuosikki(biisi: Biisi) {
        val paivitettyBiisi = biisi.copy(onSuosikki = !biisi.onSuosikki)
        Thread {
            biisiDao.paivita(paivitettyBiisi)
        }.start()
    }

    private fun poistaBiisi(biisi: Biisi) {
        Thread {
            biisiDao.poista(biisi)
        }.start()
    }

    private fun vaihdaSoittoPausi(biisi: Biisi) {
        if (biisi.uri.endsWith(".mp4", ignoreCase = true)) {
            mediasoitin?.pause()
            soitetaan = false
            nykyinenBiisi = null
            sovitin.notifyDataSetChanged()

            val nippu = Bundle().apply {
                putString("video_uri", biisi.uri)
            }
            findNavController().navigate(R.id.videoPlayerFragment, nippu)
            return
        }

        if (nykyinenBiisi?.id == biisi.id && soitetaan) {
            mediasoitin?.pause()
            soitetaan = false
        } else if (nykyinenBiisi?.id == biisi.id && !soitetaan) {
            mediasoitin?.start()
            soitetaan = true
        } else {
            mediasoitin?.release()
            mediasoitin = null
            try {
                mediasoitin = MediaPlayer().apply {
                    if (biisi.uri.startsWith("android.resource://")) {
                        setDataSource(requireContext(), Uri.parse(biisi.uri))
                    } else {
                        setDataSource(biisi.uri)
                    }
                    prepare()
                    start()
                }
                soitetaan = true
                nykyinenBiisi = biisi

                val paivitettyBiisi = biisi.copy(toistoKerrat = biisi.toistoKerrat + 1)
                Thread {
                    biisiDao.paivita(paivitettyBiisi)
                }.start()

            } catch (e: Exception) {
                e.printStackTrace()
                Toast.makeText(requireContext(), "Virhe toistossa: ${e.message}", Toast.LENGTH_SHORT).show()
                soitetaan = false
                nykyinenBiisi = null
            }
        }

        paivitaSovitin()
    }

    private fun paivitaSovitin() {
        sovitin = BiisiSovitin(
            suosikkiKlikattu = { b -> vaihdaSuosikki(b) },
            soittoPausiKlikattu = { b -> vaihdaSoittoPausi(b) },
            poistoKlikattu = { b -> poistaBiisi(b) },
            nykyinenBiisiId = nykyinenBiisi?.id,
            soitetaan = soitetaan
        )
        view?.findViewById<RecyclerView>(R.id.recycler_view)?.adapter = sovitin
        biisiDao.haeKaikki().observe(viewLifecycleOwner) {
            sovitin.submitList(it)
        }
    }

    private fun kopioiTiedosto(konteksti: Context, uri: Uri, tiedostonimi: String): String? {
        try {
            val syoteVirta = konteksti.contentResolver.openInputStream(uri) ?: return null
            val tiedosto = File(konteksti.filesDir, tiedostonimi)
            val ulosVirta = FileOutputStream(tiedosto)
            syoteVirta.use { syote ->
                ulosVirta.use { ulos ->
                    syote.copyTo(ulos)
                }
            }
            return tiedosto.absolutePath
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return null
    }

    override fun onDestroy() {
        super.onDestroy()
        mediasoitin?.release()
        mediasoitin = null
    }
}

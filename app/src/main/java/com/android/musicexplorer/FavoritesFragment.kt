package com.android.musicexplorer

import android.media.MediaPlayer
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class SuosikitFragmentti : Fragment() {

    private lateinit var sovitin: BiisiSovitin
    private lateinit var biisiDao: BiisiDao
    private var mediasoitin: MediaPlayer? = null
    private var nykyinenBiisi: Biisi? = null
    private var soitetaan: Boolean = false

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        val nakyma = inflater.inflate(R.layout.fragment_favorites, container, false)
        val kierratysNakyma = nakyma.findViewById<RecyclerView>(R.id.recycler_view)
        biisiDao = BiisiTietokanta.getInstance(requireContext()).biisiDao()

        sovitin = BiisiSovitin(
            suosikkiKlikattu = { biisi -> vaihdaSuosikki(biisi) },
            soittoPausiKlikattu = { biisi -> vaihdaSoittoPausiTaiToistaVideo(biisi) },
            poistoKlikattu = null,
            nykyinenBiisiId = nykyinenBiisi?.id,
            soitetaan = soitetaan
        )
        kierratysNakyma.adapter = sovitin
        kierratysNakyma.layoutManager = LinearLayoutManager(requireContext())

        biisiDao.haeSuosikit().observe(viewLifecycleOwner) {
            sovitin.submitList(it)
        }

        return nakyma
    }

    private fun vaihdaSuosikki(biisi: Biisi) {
        val paivitettyBiisi = biisi.copy(onSuosikki = !biisi.onSuosikki)
        Thread {
            biisiDao.paivita(paivitettyBiisi)
        }.start()
    }

    private fun vaihdaSoittoPausiTaiToistaVideo(biisi: Biisi) {
        if (biisi.uri.endsWith(".mp4", ignoreCase = true)) {
            mediasoitin?.pause()
            soitetaan = false
            nykyinenBiisi = null
            sovitin.notifyDataSetChanged()

            val nippu = Bundle().apply {
                putString("video_uri", biisi.uri)
            }
            findNavController().navigate(R.id.videoPlayerFragment, nippu)
        } else {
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
                } catch (e: Exception) {
                    e.printStackTrace()
                    soitetaan = false
                    nykyinenBiisi = null
                }
            }
            paivitaSovitin()
        }
    }

    private fun paivitaSovitin() {
        sovitin = BiisiSovitin(
            suosikkiKlikattu = { b -> vaihdaSuosikki(b) },
            soittoPausiKlikattu = { b -> vaihdaSoittoPausiTaiToistaVideo(b) },
            poistoKlikattu = null,
            nykyinenBiisiId = nykyinenBiisi?.id,
            soitetaan = soitetaan
        )
        view?.findViewById<RecyclerView>(R.id.recycler_view)?.adapter = sovitin
        biisiDao.haeSuosikit().observe(viewLifecycleOwner) {
            sovitin.submitList(it)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        mediasoitin?.release()
        mediasoitin = null
    }
}

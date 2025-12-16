package com.android.musicexplorer

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView

class BiisiSovitin(
    private val suosikkiKlikattu: (Biisi) -> Unit,
    private val soittoPausiKlikattu: (Biisi) -> Unit,
    private val poistoKlikattu: ((Biisi) -> Unit)? = null,
    private val nykyinenBiisiId: Long? = null,
    private val soitetaan: Boolean = false
) : ListAdapter<Biisi, BiisiSovitin.BiisiNakymaPidin>(ErotusTakaisinsoitto()) {

    inner class BiisiNakymaPidin(val nakyma: View) : RecyclerView.ViewHolder(nakyma) {
        private val nimiTeksti = nakyma.findViewById<TextView>(R.id.title)
        private val tyylilajiTeksti = nakyma.findViewById<TextView>(R.id.genre)
        private val kestoTeksti = nakyma.findViewById<TextView>(R.id.duration)
        private val suosikkiNappi = nakyma.findViewById<ImageButton>(R.id.button_favorite)
        private val soittoNappi = nakyma.findViewById<ImageButton>(R.id.button_play)
        private val poistoNappi = nakyma.findViewById<ImageButton>(R.id.button_delete)

        fun sido(biisi: Biisi) {
            nimiTeksti.text = biisi.nimi
            tyylilajiTeksti.text = biisi.tyylilaji
            kestoTeksti.text = "${biisi.kestoSekunteina} s"

            val suosikkiKuvake = if (biisi.onSuosikki) R.drawable.ic_star_filled else R.drawable.ic_star_outline
            suosikkiNappi.setImageResource(suosikkiKuvake)
            suosikkiNappi.setOnClickListener { suosikkiKlikattu(biisi) }

            if (biisi.id == nykyinenBiisiId && soitetaan && !biisi.uri.endsWith(".mp4", ignoreCase = true)) {
                soittoNappi.setImageResource(R.drawable.ic_pause)
                soittoNappi.contentDescription = nakyma.context.getString(R.string.pause)
            } else {
                soittoNappi.setImageResource(R.drawable.ic_play_arrow)
                soittoNappi.contentDescription = nakyma.context.getString(R.string.play)
            }

            soittoNappi.setOnClickListener { soittoPausiKlikattu(biisi) }

            if (poistoKlikattu != null) {
                poistoNappi.visibility = View.VISIBLE
                poistoNappi.setOnClickListener { poistoKlikattu.invoke(biisi) }
            } else {
                poistoNappi.visibility = View.GONE
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BiisiNakymaPidin {
        val nakyma = LayoutInflater.from(parent.context).inflate(R.layout.item_song, parent, false)
        return BiisiNakymaPidin(nakyma)
    }

    override fun onBindViewHolder(holder: BiisiNakymaPidin, position: Int) {
        holder.sido(getItem(position))
    }

    class ErotusTakaisinsoitto : DiffUtil.ItemCallback<Biisi>() {
        override fun areItemsTheSame(vanhaBiisi: Biisi, uusiBiisi: Biisi): Boolean =
            vanhaBiisi.id == uusiBiisi.id

        override fun areContentsTheSame(vanhaBiisi: Biisi, uusiBiisi: Biisi): Boolean = vanhaBiisi == uusiBiisi
    }
}



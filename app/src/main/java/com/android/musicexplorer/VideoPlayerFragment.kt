package com.android.musicexplorer

import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.widget.Toolbar
import android.widget.VideoView
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController

class VideoSoitinFragmentti : Fragment() {

    private lateinit var videoNakyma: VideoView
    private lateinit var tyokaluPalkki: Toolbar

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        val nakyma = inflater.inflate(R.layout.fragment_video_player, container, false)

        tyokaluPalkki = nakyma.findViewById(R.id.toolbar)
        videoNakyma = nakyma.findViewById(R.id.video_view)

        tyokaluPalkki.title = "Video Soitin"
        tyokaluPalkki.setNavigationIcon(R.drawable.ic_arrow_back)
        tyokaluPalkki.setNavigationOnClickListener {
            findNavController().popBackStack()
        }

        asennaVideoSoitin()

        return nakyma
    }

    private fun asennaVideoSoitin() {
        val videoUriMerkkijono = arguments?.getString("video_uri")
        videoUriMerkkijono?.let {
            val uri = Uri.parse(it)
            videoNakyma.setVideoURI(uri)
            videoNakyma.setOnPreparedListener { mp ->
                mp.isLooping = true
                videoNakyma.start()
            }

            videoNakyma.setOnClickListener {
                if (videoNakyma.isPlaying) videoNakyma.pause()
                else videoNakyma.start()
            }
        }
    }

    override fun onPause() {
        super.onPause()
        if (videoNakyma.isPlaying) videoNakyma.pause()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        videoNakyma.stopPlayback()
    }
}

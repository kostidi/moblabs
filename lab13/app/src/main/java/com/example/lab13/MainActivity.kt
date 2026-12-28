package com.example.lab13

import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.MediaController
import android.widget.VideoView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var videoView: VideoView
    private var playbackPosition: Int = 0
    private var videoAspectRatio: Float = 16f / 9f

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        videoView = findViewById(R.id.videoView)

        if (savedInstanceState != null) {
            playbackPosition = savedInstanceState.getInt("playback_position", 0)
        }

        videoView.setVideoURI(
            Uri.parse("android.resource://$packageName/${R.raw.video}")
        )
        videoView.setMediaController(MediaController(this))

        videoView.setOnPreparedListener { mp ->
            val vw = mp.videoWidth
            val vh = mp.videoHeight
            if (vw > 0 && vh > 0) {
                videoAspectRatio = vw.toFloat() / vh.toFloat()
            }
            adjustVideoSize()
            if (playbackPosition > 0) videoView.seekTo(playbackPosition)
            videoView.start()
        }

        videoView.addOnLayoutChangeListener { _, l, t, r, b, ol, ot, or, ob ->
            if ((r - l) != (or - ol) || (b - t) != (ob - ot)) {
                adjustVideoSize()
            }
        }

        videoView.requestFocus()
    }

    private fun adjustVideoSize() {
        val container = videoView.parent as View
        val cw = container.width
        val ch = container.height
        if (cw == 0 || ch == 0) return

        val containerRatio = cw.toFloat() / ch.toFloat()
        val params = videoView.layoutParams

        if (videoAspectRatio > containerRatio) {
            params.width = cw
            params.height = (cw / videoAspectRatio).toInt()
        } else {
            params.width = (ch * videoAspectRatio).toInt()
            params.height = ch
        }
        videoView.layoutParams = params
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt("playback_position", videoView.currentPosition)
    }

    override fun onPause() {
        super.onPause()
        playbackPosition = videoView.currentPosition
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu, menu)
        return super.onCreateOptionsMenu(menu)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == R.id.about) {
            val dialog = AlertDialog.Builder(this)
            try {
                dialog.setMessage(
                    title.toString() + " версия " +
                            packageManager.getPackageInfo(packageName, 0).versionName +
                            "\r\n\nПрограмма с примером воспроизведения видео" +
                            "\r\n\nАвтор - Камышанов К.А., гр. БОМ41ПИА"
                )
            } catch (e: PackageManager.NameNotFoundException) {
                e.printStackTrace()
            }
            dialog.setTitle("О программе")
            dialog.setNeutralButton("OK") { d, _ -> d.dismiss() }
            dialog.setIcon(R.mipmap.ic_launcher_round)
            dialog.create().show()
        }
        return super.onOptionsItemSelected(item)
    }
}
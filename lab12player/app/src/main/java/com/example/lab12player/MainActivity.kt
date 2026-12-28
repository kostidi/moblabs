package com.example.lab12player

import android.content.pm.PackageManager
import android.media.MediaPlayer
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.Menu
import android.view.MenuItem
import android.widget.ImageButton
import android.widget.SeekBar
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {
    // список треков из res/raw и их названия на экране
    private val tracks = intArrayOf(R.raw.track1, R.raw.track2, R.raw.track3)
    private val names = arrayOf("Track 1", "Track 2", "Track 3")
    private var index = 0
    private var player: MediaPlayer? = null

    private lateinit var trackTitle: TextView
    private lateinit var timeText: TextView
    private lateinit var seekBar: SeekBar
    private lateinit var playButton: ImageButton
    private val handler = Handler(Looper.getMainLooper())

    // раз в полсекунды обновляет ползунок и время
    private val updater = object : Runnable {
        override fun run() {
            player?.let {
                seekBar.progress = it.currentPosition
                timeText.text = formatTime(it.currentPosition) + " / " + formatTime(it.duration)
            }
            handler.postDelayed(this, 500)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        trackTitle = findViewById(R.id.trackTitle)
        timeText = findViewById(R.id.timeText)
        seekBar = findViewById(R.id.seekBar)
        playButton = findViewById(R.id.playButton)

        // кнопки: назад, пауза/воспроизведение, вперёд
        findViewById<ImageButton>(R.id.prevButton).setOnClickListener { previousTrack() }
        findViewById<ImageButton>(R.id.nextButton).setOnClickListener { nextTrack() }
        playButton.setOnClickListener { togglePlay() }

        // перемотка пальцем по ползунку
        seekBar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(sb: SeekBar, progress: Int, fromUser: Boolean) {
                if (fromUser) player?.seekTo(progress)
            }
            override fun onStartTrackingTouch(sb: SeekBar) {}
            override fun onStopTrackingTouch(sb: SeekBar) {}
        })

        loadTrack(false)       // первый трек готов, но не играет
        handler.post(updater)
    }

    // загружает трек с номером index; autoPlay - сразу включить
    private fun loadTrack(autoPlay: Boolean) {
        player?.release()
        player = MediaPlayer.create(this, tracks[index])
        val p = player ?: return
        trackTitle.text = names[index]
        seekBar.max = p.duration
        seekBar.progress = 0
        timeText.text = "0:00 / " + formatTime(p.duration)
        // когда трек закончился - включаем следующий
        p.setOnCompletionListener { nextTrack() }
        if (autoPlay) p.start()
        updatePlayIcon()
    }

    private fun togglePlay() {
        player?.let {
            if (it.isPlaying) it.pause() else it.start()
        }
        updatePlayIcon()
    }

    private fun nextTrack() {
        index = (index + 1) % tracks.size
        loadTrack(true)
    }

    private fun previousTrack() {
        index = (index - 1 + tracks.size) % tracks.size
        loadTrack(true)
    }

    // на кнопке рисуем "пауза", пока играет, и "играть", пока стоит
    private fun updatePlayIcon() {
        playButton.setImageResource(
            if (player?.isPlaying == true) android.R.drawable.ic_media_pause
            else android.R.drawable.ic_media_play
        )
    }

    private fun formatTime(ms: Int): String {
        val seconds = ms / 1000
        return "%d:%02d".format(seconds / 60, seconds % 60)
    }

    override fun onDestroy() {
        handler.removeCallbacks(updater)
        player?.release()
        player = null
        super.onDestroy()
    }

    // ---------- меню «О программе» ----------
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
                            "\r\n\nПростой аудиоплеер на MediaPlayer" +
                            "\r\n\nАвтор - Камышанов К.А., гр. БОМ41ПИА"
                )
            } catch (e: PackageManager.NameNotFoundException) {
                e.printStackTrace()
            }
            dialog.setTitle("О программе")
            dialog.setNeutralButton("OK") { dialogInterface, _ ->
                dialogInterface.dismiss()
            }
            dialog.setIcon(R.mipmap.ic_launcher_round)
            dialog.create().show()
        }
        return super.onOptionsItemSelected(item)
    }
}
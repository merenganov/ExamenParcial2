package com.example.reproductor

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.os.Bundle
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.SeekBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import java.util.Timer
import java.util.TimerTask

class PlayerActivity : AppCompatActivity() {

    private lateinit var tvTitle: TextView
    private lateinit var tvArtist: TextView
    private lateinit var imgAlbum: ImageView
    private lateinit var btnPlayPause: ImageButton
    private lateinit var btnNext: ImageButton
    private lateinit var btnPrev: ImageButton
    private lateinit var seekBar: SeekBar

    private var currentSongIndex = 0
    private var songList: List<Song> = listOf()
    private var timer: Timer? = null

    companion object {
        var instance: PlayerActivity? = null
        var player: ExoPlayer? = null
        var currentSongTitle: String? = null
        var currentSongArtist: String? = null
        var currentSongImage: Int? = null
        var isPlaying: Boolean = false
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        instance = this
        if (player == null) {
            player = ExoPlayer.Builder(this).build()
        }
        setContentView(R.layout.activity_player)


        tvTitle = findViewById(R.id.tvSongTitle)
        tvArtist = findViewById(R.id.tvArtist)
        imgAlbum = findViewById(R.id.imgAlbum)
        btnPlayPause = findViewById(R.id.btnPlayPause)
        btnNext = findViewById(R.id.btnNext)
        btnPrev = findViewById(R.id.btnPrev)
        seekBar = findViewById(R.id.seekBar)


        val title = intent.getStringExtra("title")
        val artist = intent.getStringExtra("artist")
        val fileResId = intent.getIntExtra("fileResId", 0)
        val imageResId = intent.getIntExtra("imageResId", 0)



        if(title !=null && fileResId !=1){
            currentSongTitle = title
            currentSongArtist = artist
            currentSongImage = imageResId

        }

        tvTitle.text = title
        tvArtist.text = artist
        imgAlbum.setImageResource(imageResId)


        songList = listOf(
            Song("Du Hast", "Rammstein", R.raw.duhast, R.drawable.duhastr),
            Song("Father Hog", "ROT", R.raw.fatherhog, R.drawable.pig),
            Song("This is Halloween", "Marilyn Manson", R.raw.hallowen, R.drawable.hallowen),
            Song("Death Before Designer", "Kim Dracula", R.raw.dbd, R.drawable.dracula),
            Song("Supremacy", "Muse", R.raw.supremacy, R.drawable.muse),
            Song("Mercury", "Ghostemane", R.raw.mercury, R.drawable.ghost)
        )

        currentSongIndex = songList.indexOfFirst { it.title == title }


        if (player == null) {
            player = ExoPlayer.Builder(this).build()
        }

        playSong(fileResId)


        btnPlayPause.setOnClickListener {
            player?.let {
                if (it.isPlaying) {
                    it.pause()
                    isPlaying = false
                    btnPlayPause.setImageResource(android.R.drawable.ic_media_play)
                } else {
                    it.play()
                    isPlaying = true
                    btnPlayPause.setImageResource(android.R.drawable.ic_media_pause)
                }
            }
        }


        btnNext.setOnClickListener { nextSong() }
        btnPrev.setOnClickListener { prevSong() }

        setupSeekBar()
    }


    private fun playSong(fileResId: Int) {
        val mediaItem = MediaItem.fromUri("android.resource://$packageName/$fileResId")
        player?.apply {
            setMediaItem(mediaItem)
            prepare()
            play()
        }
        isPlaying = true
        btnPlayPause.setImageResource(android.R.drawable.ic_media_pause)
        updateWidget()
    }

    fun nextSong() {
        currentSongIndex = (currentSongIndex + 1) % songList.size
        val song = songList[currentSongIndex]
        updateUIAndPlay(song)
        updateWidget()
    }

    fun prevSong() {
        currentSongIndex = if (currentSongIndex - 1 < 0) songList.size - 1 else currentSongIndex - 1
        val song = songList[currentSongIndex]
        updateUIAndPlay(song)
        updateWidget()
    }

    private fun updateUIAndPlay(song: Song) {
        tvTitle.text = song.title
        tvArtist.text = song.artist
        imgAlbum.setImageResource(song.imageResId)
        playSong(song.fileResId)
        currentSongTitle = song.title
        currentSongArtist = song.artist
        currentSongImage = song.imageResId

    }

    private fun setupSeekBar() {
        timer = Timer()
        timer!!.scheduleAtFixedRate(object : TimerTask() {
            override fun run() {
                runOnUiThread {
                    if (player != null && player!!.isPlaying) {
                        seekBar.max = player!!.duration.toInt()
                        seekBar.progress = player!!.currentPosition.toInt()
                    }
                }
            }
        }, 0, 500)

        seekBar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                if (fromUser) player?.seekTo(progress.toLong())
            }

            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })
    }
    private fun updateWidget() {
        val manager = AppWidgetManager.getInstance(this)
        val ids = manager.getAppWidgetIds(ComponentName(this, PlayerWidget::class.java))
        for (id in ids) {
            PlayerWidget.updateAppWidget(this, manager, id)
        }
    }
    override fun onResume() {
        super.onResume()


        if (currentSongTitle != null) {
            tvTitle.text = currentSongTitle
            tvArtist.text = currentSongArtist
            imgAlbum.setImageResource(currentSongImage ?: R.drawable.ic_music_note)
        }
    }


    override fun onDestroy() {
        super.onDestroy()

        if (!isChangingConfigurations) return
        player?.release()
        player = null
    }
}

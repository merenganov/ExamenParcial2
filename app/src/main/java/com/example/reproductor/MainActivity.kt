package com.example.reproductor

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class MainActivity : AppCompatActivity() {

    private lateinit var songList: List<Song>
    private lateinit var recyclerView: RecyclerView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_main)

        recyclerView = findViewById(R.id.recyclerSongs)


        songList = listOf(
            Song("Du Hast", "Rammstein", R.raw.duhast, R.drawable.duhastr),
            Song("Father Hog", "ROT", R.raw.fatherhog, R.drawable.pig),
            Song("This is Halloween", "Marilyn Manson", R.raw.hallowen, R.drawable.hallowen),
            Song("Death Before Designer", "Kim Dracula", R.raw.dbd, R.drawable.dracula),
            Song("Supremacy", "Muse", R.raw.supremacy, R.drawable.muse),
            Song("Mercury", "Ghostemane", R.raw.mercury, R.drawable.ghost)
        )


        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = SongAdapter(songList) { selectedSong ->

            val intent = Intent(this, PlayerActivity::class.java)
            intent.putExtra("title", selectedSong.title)
            intent.putExtra("artist", selectedSong.artist)
            intent.putExtra("fileResId", selectedSong.fileResId)
            intent.putExtra("imageResId", selectedSong.imageResId)
            startActivity(intent)
        }
    }
}

package com.example.musicapp;

import android.media.MediaPlayer;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.SeekBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private MediaPlayer mediaPlayer;
    private int currentSongIndex = 0;
    private boolean isPlaying = false;

    private ImageView albumArt;
    private TextView songTitle, artistName;
    private SeekBar seekBar;

    // Playlist (songs + album art + artist)
    int[] songs = {R.raw.song1, R.raw.song2, R.raw.song3};

    int[] albumImages = {R.drawable.album1, R.drawable.album2, R.drawable.album3};
    String[] titles = {"Song One", "Song Two", "Song Three"};
    String[] artists = {"Artist A", "Artist B", "Artist C"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Button btnPlayPause = findViewById(R.id.btnPlayPause);
        Button btnNext = findViewById(R.id.btnNext);
        Button btnPrevious = findViewById(R.id.btnPrevious);
        Button btnStop = findViewById(R.id.btnStop);
        albumArt = findViewById(R.id.albumArt);
        songTitle = findViewById(R.id.songTitle);
        artistName = findViewById(R.id.artistName);
        seekBar = findViewById(R.id.seekBar);

        // Initialize media player
        loadSong();

        // Update seekBar max when song is loaded
        mediaPlayer.setOnPreparedListener(mp -> seekBar.setMax(mediaPlayer.getDuration()));

        // Play / Pause
        btnPlayPause.setOnClickListener(v -> {
            if (isPlaying) {
                mediaPlayer.pause();
                btnPlayPause.setText("▶ Play");
                isPlaying = false;
            } else {
                mediaPlayer.start();
                btnPlayPause.setText("⏸ Pause");
                isPlaying = true;
            }
        });

        // Next
        btnNext.setOnClickListener(v -> {
            changeSong(1, btnPlayPause);
        });

        // Previous
        btnPrevious.setOnClickListener(v -> {
            changeSong(-1, btnPlayPause);
        });

        // Stop
        btnStop.setOnClickListener(v -> {
            if (mediaPlayer.isPlaying()) {
                mediaPlayer.stop();
                mediaPlayer = MediaPlayer.create(this, songs[currentSongIndex]); // reset player
                btnPlayPause.setText("▶ Play");
                isPlaying = false;
            }
        });

        // Handle seekBar drag
        seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (fromUser && mediaPlayer != null) {
                    mediaPlayer.seekTo(progress);
                }
            }

            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });
    }

    // Function to change songs (next/prev)
    private void changeSong(int direction, Button btnPlayPause) {
        if (mediaPlayer.isPlaying()) mediaPlayer.stop();
        mediaPlayer.release();

        currentSongIndex = (currentSongIndex + direction + songs.length) % songs.length;
        loadSong();
        mediaPlayer.start();
        btnPlayPause.setText("⏸ Pause");
        isPlaying = true;
    }

    private void loadSong() {
        if (mediaPlayer != null) {
            mediaPlayer.release();
        }
        mediaPlayer = MediaPlayer.create(this, songs[currentSongIndex]);
        albumArt.setImageResource(albumImages[currentSongIndex]);
        songTitle.setText("Now Playing: " + titles[currentSongIndex]);
        artistName.setText(artists[currentSongIndex]);

        // Reset seekBar max when new song loads
        mediaPlayer.setOnPreparedListener(mp -> seekBar.setMax(mediaPlayer.getDuration()));
    }

    @Override
    protected void onDestroy() {
        if (mediaPlayer != null) {
            if (mediaPlayer.isPlaying()) mediaPlayer.stop();
            mediaPlayer.release();
            mediaPlayer = null;
        }
        super.onDestroy();
    }
}

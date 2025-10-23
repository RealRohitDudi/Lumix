package com.lumix.app

import android.os.Bundle
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.lumix.app.databinding.ActivityEditorBinding
import com.google.android.exoplayer2.ExoPlayer
import com.google.android.exoplayer2.MediaItem
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class EditorActivity : AppCompatActivity() {
    private lateinit var binding: ActivityEditorBinding
    private val vm: EditorViewModel by viewModels()
    private lateinit var player: ExoPlayer

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEditorBinding.inflate(layoutInflater)
        setContentView(binding.root)

        player = ExoPlayer.Builder(this).build()
        binding.playerView.player = player

        val videoUri = intent?.data ?: return
        val mediaItem = MediaItem.fromUri(videoUri)
        player.setMediaItem(mediaItem)
        player.prepare()

        binding.playButton.setOnClickListener {
            if (player.isPlaying) player.pause() else player.play()
        }

        binding.exportButton.setOnClickListener {
            val startMs = vm.startMs.value ?: 0L
            val endMs = vm.endMs.value ?: player.duration.coerceAtLeast(0L)
            vm.exportTrimmed(this, videoUri, startMs, endMs)
        }

        vm.exportState.observe(this) { state ->
            when (state) {
                is ExportState.InProgress -> binding.progressBar.progress = (state.progress * 100).toInt()
                is ExportState.Success -> Toast.makeText(this,"Exported: ${state.file}",Toast.LENGTH_LONG).show()
                is ExportState.Failed  -> Toast.makeText(this,"Export failed: ${state.error}",Toast.LENGTH_LONG).show()
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        player.release()
    }
}

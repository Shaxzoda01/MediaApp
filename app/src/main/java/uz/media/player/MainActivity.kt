package uz.media.player

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
import android.widget.Button
import android.widget.MediaController
import android.widget.TextView
import android.widget.Toast
import android.widget.VideoView

class MainActivity : Activity() {

    private lateinit var videoView: VideoView
    private lateinit var tvName: TextView
    private val pickCode = 1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        videoView = findViewById(R.id.videoView)
        tvName = findViewById(R.id.tvName)
        videoView.setMediaController(MediaController(this).also { it.setAnchorView(videoView) })

        findViewById<Button>(R.id.btnPick).setOnClickListener {
            val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                addCategory(Intent.CATEGORY_OPENABLE)
                type = "*/*"
                putExtra(Intent.EXTRA_MIME_TYPES, arrayOf("audio/*", "video/*"))
            }
            startActivityForResult(intent, pickCode)
        }
        findViewById<Button>(R.id.btnPlay).setOnClickListener { videoView.start() }
        findViewById<Button>(R.id.btnPause).setOnClickListener { videoView.pause() }
        findViewById<Button>(R.id.btnStop).setOnClickListener {
            videoView.pause()
            videoView.seekTo(0)
        }
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == pickCode && resultCode == RESULT_OK) {
            val uri: Uri = data?.data ?: return
            tvName.text = fileName(uri)
            videoView.setVideoURI(uri)
            videoView.setOnErrorListener { _, _, _ ->
                Toast.makeText(this, "Faylni o'ynatib bo'lmadi", Toast.LENGTH_SHORT).show()
                true
            }
            videoView.start()
        }
    }

    private fun fileName(uri: Uri): String {
        contentResolver.query(uri, null, null, null, null)?.use { c ->
            val i = c.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (c.moveToFirst() && i >= 0) return c.getString(i)
        }
        return uri.lastPathSegment ?: "Noma'lum fayl"
    }
}

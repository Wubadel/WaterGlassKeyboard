package com.example.socialvideodownloader

import android.app.Activity
import android.app.DownloadManager
import android.content.Context
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import android.view.Gravity
import android.view.inputmethod.InputMethodManager
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.EditText
import android.graphics.Typeface
import android.graphics.Color
import android.text.InputType
import android.widget.Toast

class MainActivity : Activity() {
    private lateinit var urlInput: EditText
    private lateinit var status: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(28, 36, 28, 24)
            setBackgroundColor(Color.rgb(247, 249, 252))
        }

        val title = TextView(this).apply {
            text = "Social Video Downloader"
            textSize = 25f
            setTextColor(Color.rgb(25, 35, 55))
            typeface = Typeface.DEFAULT_BOLD
        }
        root.addView(title)

        val subtitle = TextView(this).apply {
            text = "Download direct video links you own or have permission to save."
            textSize = 15f
            setTextColor(Color.DKGRAY)
            setPadding(0, 12, 0, 22)
        }
        root.addView(subtitle)

        urlInput = EditText(this).apply {
            hint = "Paste a direct video URL (https://...)"
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_URI
            singleLine = true
            setPadding(16, 14, 16, 14)
            setBackgroundColor(Color.WHITE)
        }
        root.addView(urlInput, LinearLayout.LayoutParams(-1, -2))

        val downloadButton = Button(this).apply {
            text = "Download video"
            setOnClickListener { startDownload() }
        }
        val buttonParams = LinearLayout.LayoutParams(-1, -2)
        buttonParams.topMargin = 18
        root.addView(downloadButton, buttonParams)

        status = TextView(this).apply {
            text = "Downloads are saved in your phone's Downloads folder."
            textSize = 14f
            setTextColor(Color.rgb(70, 80, 95))
            setPadding(0, 22, 0, 0)
        }
        root.addView(status)

        val note = TextView(this).apply {
            text = "Works with direct HTTP/HTTPS video file links. It does not extract videos from social-media pages, bypass access controls, or download DRM-protected streams."
            textSize = 13f
            setTextColor(Color.GRAY)
            setPadding(0, 24, 0, 0)
        }
        root.addView(note)

        setContentView(root)
    }

    private fun startDownload() {
        val raw = urlInput.text.toString().trim()
        val uri = runCatching { Uri.parse(raw) }.getOrNull()
        if (uri == null || (uri.scheme != "https" && uri.scheme != "http") || uri.host.isNullOrBlank()) {
            urlInput.error = "Enter a valid direct HTTP or HTTPS video URL"
            return
        }

        (getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager)
            .hideSoftInputFromWindow(urlInput.windowToken, 0)

        try {
            val request = DownloadManager.Request(uri)
                .setTitle("Video download")
                .setDescription("Downloading to Downloads")
                .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                .setAllowedOverMetered(true)
                .setAllowedOverRoaming(false)
                .setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, makeFileName(uri))

            val manager = getSystemService(DOWNLOAD_SERVICE) as DownloadManager
            manager.enqueue(request)
            status.text = "Download started. Check the notification or Downloads folder."
            Toast.makeText(this, "Download started", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            status.text = "Could not start download: ${e.localizedMessage ?: "Unknown error"}"
        }
    }

    private fun makeFileName(uri: Uri): String {
        val last = uri.lastPathSegment?.substringAfterLast('/')?.takeIf {
            it.isNotBlank() && it.contains('.') && it.length <= 100
        }
        return last ?: "video_${System.currentTimeMillis()}.mp4"
    }
}

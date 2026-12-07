package sch.id.smkba.upinexambro

import android.annotation.SuppressLint
import android.app.ActivityManager
import android.content.Context
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.view.ActionMode
import android.view.View
import android.view.WindowManager
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.ImageButton
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat

class MainActivity : AppCompatActivity() {

    private lateinit var webView: WebView

    companion object {
        private const val EXAM_URL = "https://upin.smkba.sch.id"
        private val ALLOWED_HOSTS = setOf(
            "upin.smkba.sch.id",
            "localhost",
            "127.0.0.1"
        )
    }

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Blokir screenshot, screen recording, & pratinjau kartu Recent Apps
        window.setFlags(
            WindowManager.LayoutParams.FLAG_SECURE,
            WindowManager.LayoutParams.FLAG_SECURE
        )
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

        setContentView(R.layout.activity_main)
        hideSystemBars()

        webView = findViewById(R.id.webView)
        val btnReload: ImageButton = findViewById(R.id.btnReload)
        val btnExit: ImageButton = findViewById(R.id.btnExit)

        webView.settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            databaseEnabled = true
            cacheMode = WebSettings.LOAD_DEFAULT
            mediaPlaybackRequiresUserGesture = false
            useWideViewPort = true
            loadWithOverviewMode = true
            setSupportZoom(false)
            builtInZoomControls = false
            displayZoomControls = false
            userAgentString = "$userAgentString UPINExamBro/1.0"
        }

        webView.overScrollMode = View.OVER_SCROLL_NEVER
        webView.isLongClickable = false
        webView.setOnLongClickListener { true }

        webView.webChromeClient = WebChromeClient()
        webView.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(
                view: WebView?,
                request: WebResourceRequest?
            ): Boolean {
                val uri = request?.url ?: return false
                return !isAllowedUri(uri)
            }

            override fun onPageFinished(view: WebView?, url: String?) {
                super.onPageFinished(view, url)
                view?.evaluateJavascript(
                    """
                    (function() {
                      if (!document.getElementById('upin-nocopy-style')) {
                        var s = document.createElement('style');
                        s.id = 'upin-nocopy-style';
                        s.textContent = '*:not(input):not(textarea) { -webkit-user-select: none !important; user-select: none !important; -webkit-touch-callout: none !important; }';
                        document.head && document.head.appendChild(s);
                      }
                    })();
                    """.trimIndent(),
                    null
                )
            }
        }

        btnReload.setOnClickListener {
            webView.reload()
        }

        btnExit.setOnClickListener {
            confirmExitExam()
        }

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (webView.canGoBack()) {
                    webView.goBack()
                } else {
                    confirmExitExam()
                }
            }
        })

        webView.loadUrl(EXAM_URL)
    }

    private fun isAllowedUri(uri: Uri): Boolean {
        val host = uri.host ?: return false
        if (ALLOWED_HOSTS.contains(host)) return true
        // Izinkan IP LAN sekolah (192.168.x.x atau 10.x.x.x) jika ujian lokal
        if (host.startsWith("192.168.") || host.startsWith("10.")) return true
        Toast.makeText(this, "Akses ke situs luar ($host) diblokir!", Toast.LENGTH_SHORT).show()
        return false
    }

    private fun ensureLockTask() {
        try {
            val am = getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                if (am.lockTaskModeState == ActivityManager.LOCK_TASK_MODE_NONE) {
                    startLockTask()
                }
            } else {
                @Suppress("DEPRECATION")
                if (!am.isInLockTaskMode) {
                    startLockTask()
                }
            }
        } catch (_: Exception) {
            // Di perangkat yang menolak startLockTask otomatis, aplikasi tetap berjalan dengan FLAG_SECURE
        }
    }

    private fun hideSystemBars() {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        WindowInsetsControllerCompat(window, window.decorView).apply {
            systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            hide(WindowInsetsCompat.Type.systemBars())
        }
    }

    private fun confirmExitExam() {
        AlertDialog.Builder(this)
            .setTitle("Keluar dari UPIN ExamBro?")
            .setMessage("Pastikan Anda sudah menekan tombol Selesaikan Ujian sebelum keluar dari aplikasi.")
            .setPositiveButton("Keluar") { _, _ ->
                try {
                    stopLockTask()
                } catch (_: Exception) {
                }
                finishAffinity()
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    override fun onActionModeStarted(mode: ActionMode?) {
        super.onActionModeStarted(mode)
        // Tutup menu Copy/Cut/Share bawaan Android WebView secara paksa
        mode?.finish()
    }

    override fun onResume() {
        super.onResume()
        hideSystemBars()
        ensureLockTask()
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) {
            hideSystemBars()
        }
    }
}

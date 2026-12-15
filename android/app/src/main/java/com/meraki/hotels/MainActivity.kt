package com.meraki.hotels

import android.annotation.SuppressLint
import android.content.ActivityNotFoundException
import android.content.Intent
import android.graphics.Bitmap
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.webkit.CookieManager
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.ProgressBar
import android.widget.TextView
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import com.google.android.material.button.MaterialButton

class MainActivity : AppCompatActivity() {

    private lateinit var webView: WebView
    private lateinit var progressBar: ProgressBar
    private lateinit var splashOverlay: View
    private lateinit var errorOverlay: View
    private lateinit var errorMessage: TextView
    private lateinit var retryButton: MaterialButton

    private var hasLoadedSuccessfully = false
    private var triedLocalFallback = false

    companion object {
        private const val REMOTE_URL = "https://trivo-m.vercel.app/"
        private const val LOCAL_URL = "file:///android_asset/www/index.html"
    }

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        webView = findViewById(R.id.webView)
        progressBar = findViewById(R.id.progressBar)
        splashOverlay = findViewById(R.id.splashOverlay)
        errorOverlay = findViewById(R.id.errorOverlay)
        errorMessage = findViewById(R.id.errorMessage)
        retryButton = findViewById(R.id.retryButton)

        configureWebView()
        setupBackNavigation()

        retryButton.setOnClickListener {
            errorOverlay.isVisible = false
            hasLoadedSuccessfully = false
            triedLocalFallback = false
            loadHome()
        }

        if (savedInstanceState != null) {
            webView.restoreState(savedInstanceState)
            splashOverlay.isVisible = false
        } else {
            loadHome()
        }
    }

    @SuppressLint("SetJavaScriptEnabled")
    private fun configureWebView() {
        val settings = webView.settings
        settings.javaScriptEnabled = true
        settings.domStorageEnabled = true
        settings.databaseEnabled = true
        settings.loadsImagesAutomatically = true
        settings.useWideViewPort = true
        settings.loadWithOverviewMode = true
        settings.setSupportZoom(false)
        settings.builtInZoomControls = false
        settings.displayZoomControls = false
        settings.mediaPlaybackRequiresUserGesture = false
        settings.mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
        settings.cacheMode = WebSettings.LOAD_DEFAULT
        settings.allowFileAccess = true
        settings.allowContentAccess = true
        settings.userAgentString = settings.userAgentString + " TrivoMApp/1.0"

        CookieManager.getInstance().setAcceptCookie(true)
        CookieManager.getInstance().setAcceptThirdPartyCookies(webView, true)

        webView.scrollBarStyle = View.SCROLLBARS_INSIDE_OVERLAY
        webView.isVerticalScrollBarEnabled = false
        webView.isHorizontalScrollBarEnabled = false

        webView.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
                val uri = request.url
                val scheme = uri.scheme?.lowercase() ?: return false

                if (scheme == "tel" || scheme == "mailto" || scheme == "sms" || scheme == "whatsapp") {
                    openExternal(uri)
                    return true
                }

                if (scheme == "file") {
                    return false
                }

                if (scheme == "https" || scheme == "http") {
                    val host = uri.host?.lowercase() ?: ""
                    // Keep the main experience inside the app; open unrelated external links in browser.
                    val isAppHost = host.contains("trivo-m.vercel.app") ||
                        host.contains("trivom.com")
                    val isAssetHost = host.contains("fonts.googleapis.com") ||
                        host.contains("fonts.gstatic.com") ||
                        host.contains("images.unsplash.com") ||
                        host.contains("cdn.tailwindcss.com")

                    return if (isAppHost || isAssetHost) {
                        false
                    } else {
                        openExternal(uri)
                        true
                    }
                }

                return false
            }

            override fun onPageStarted(view: WebView, url: String?, favicon: Bitmap?) {
                super.onPageStarted(view, url, favicon)
                progressBar.isVisible = true
                progressBar.progress = 5
                // Keep splash visible until first successful load; hide error when retrying.
                if (hasLoadedSuccessfully) {
                    errorOverlay.isVisible = false
                }
            }

            override fun onPageFinished(view: WebView, url: String?) {
                super.onPageFinished(view, url)
                progressBar.isVisible = false
                if (!errorOverlay.isVisible) {
                    hasLoadedSuccessfully = true
                    splashOverlay.animate()
                        .alpha(0f)
                        .setDuration(250L)
                        .withEndAction {
                            splashOverlay.isVisible = false
                            splashOverlay.alpha = 1f
                        }
                        .start()
                }
            }

            override fun onReceivedError(
                view: WebView,
                request: WebResourceRequest,
                error: WebResourceError
            ) {
                super.onReceivedError(view, request, error)
                // Only handle main-frame failures to avoid showing error for subresource issues.
                if (!request.isForMainFrame) return

                val failingUrl = request.url?.toString() ?: ""

                // If remote fails, fall back to the bundled local experience once.
                if (!triedLocalFallback && failingUrl.startsWith("http")) {
                    triedLocalFallback = true
                    view.post { view.loadUrl(LOCAL_URL) }
                    return
                }

                showError()
            }
        }

        webView.webChromeClient = object : WebChromeClient() {
            override fun onProgressChanged(view: WebView, newProgress: Int) {
                progressBar.progress = newProgress
                progressBar.isVisible = newProgress < 100
            }
        }
    }

    private fun loadHome() {
        showSplash()
        // Load the bundled Trivo-M mobile app UI for a fast, native-feeling experience.
        triedLocalFallback = true
        webView.loadUrl(LOCAL_URL)
    }

    private fun showSplash() {
        errorOverlay.isVisible = false
        if (!hasLoadedSuccessfully) {
            splashOverlay.alpha = 1f
            splashOverlay.isVisible = true
        }
    }

    private fun showError() {
        progressBar.isVisible = false
        splashOverlay.isVisible = false
        errorMessage.text = getString(R.string.no_connection)
        errorOverlay.isVisible = true
    }

    private fun isNetworkAvailable(): Boolean {
        val cm = getSystemService(CONNECTIVITY_SERVICE) as ConnectivityManager
        val network = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(network) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    private fun openExternal(uri: Uri) {
        try {
            val intent = Intent(Intent.ACTION_VIEW, uri)
            startActivity(intent)
        } catch (_: ActivityNotFoundException) {
            // No handler available; ignore safely.
        }
    }

    private fun setupBackNavigation() {
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                when {
                    errorOverlay.isVisible -> finish()
                    webView.canGoBack() -> webView.goBack()
                    else -> finish()
                }
            }
        })
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        webView.saveState(outState)
    }

    override fun onDestroy() {
        webView.apply {
            stopLoading()
            webViewClient = WebViewClient()
            webChromeClient = null
            destroy()
        }
        super.onDestroy()
    }
}

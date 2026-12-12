package com.vaibhavpandey.divyabuzzlibrary

import android.annotation.SuppressLint
import android.app.Activity
import android.app.DownloadManager
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.URLUtil
import android.webkit.ValueCallback
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Button
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import android.window.OnBackInvokedDispatcher
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout

class MainActivity : Activity() {

    private lateinit var swipeRefresh: SwipeRefreshLayout
    private lateinit var webView: WebView
    private lateinit var progressBar: ProgressBar
    private lateinit var offlineLayout: FrameLayout
    private lateinit var splashLayout: FrameLayout

    private var filePathCallback: ValueCallback<Array<Uri>>? = null
    private var hasMainFrameError = false
    private var splashDismissed = false

    private val websiteUrl = "https://divyabuzzlibrary.vercel.app/"
    private val allowedHost = "divyabuzzlibrary.vercel.app"

    companion object {
        private const val FILE_CHOOSER_REQUEST_CODE = 1001
        private const val COLOR_BG = "#FAFAFA"
        private const val COLOR_TEXT_PRIMARY = "#18181B"
        private const val COLOR_TEXT_SECONDARY = "#52525B"
        private const val COLOR_ACCENT = "#DC2626"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = FrameLayout(this).apply {
            setBackgroundColor(Color.parseColor(COLOR_BG))
        }

        ViewCompat.setOnApplyWindowInsetsListener(root) { view, windowInsets ->
            val systemBars = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars())
            val ime = windowInsets.getInsets(WindowInsetsCompat.Type.ime())
            view.setPadding(
                systemBars.left,
                systemBars.top,
                systemBars.right,
                maxOf(systemBars.bottom, ime.bottom)
            )
            WindowInsetsCompat.CONSUMED
        }

        webView = WebView(this)
        configureWebView(webView)

        swipeRefresh = SwipeRefreshLayout(this).apply {
            setColorSchemeColors(Color.parseColor(COLOR_ACCENT))
            setProgressBackgroundColorSchemeColor(Color.WHITE)
            setOnChildScrollUpCallback { _, _ -> webView.scrollY > 0 }
            setOnRefreshListener {
                hasMainFrameError = false
                if (webView.url.isNullOrBlank() || webView.url == "about:blank") {
                    webView.loadUrl(websiteUrl)
                } else {
                    webView.reload()
                }
            }
            addView(
                webView,
                ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
            )
        }

        progressBar = ProgressBar(
            this,
            null,
            android.R.attr.progressBarStyleHorizontal
        ).apply {
            max = 100
            progressTintList = ColorStateList.valueOf(Color.parseColor(COLOR_ACCENT))
            progressBackgroundTintList = ColorStateList.valueOf(Color.TRANSPARENT)
            visibility = View.GONE
        }

        offlineLayout = buildOfflineView()
        splashLayout = buildSplashView()

        root.addView(
            swipeRefresh,
            FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )
        )

        root.addView(
            progressBar,
            FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                dpToPx(3)
            )
        )

        root.addView(
            offlineLayout,
            FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )
        )

        root.addView(
            splashLayout,
            FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )
        )

        setContentView(root)
        configureSystemBars()
        registerBackNavigation()

        // Safety fallback so splash never blocks the WebView if a third-party resource stalls
        splashLayout.postDelayed({ dismissSplash(immediate = false) }, 2200L)

        if (savedInstanceState != null) {
            dismissSplash(immediate = true)
            val restored = webView.restoreState(savedInstanceState)
            if (restored == null) {
                loadInitialUrl()
            }
        } else {
            loadInitialUrl()
        }
    }

    private fun configureSystemBars() {
        try {
            WindowCompat.setDecorFitsSystemWindows(window, false)
            @Suppress("DEPRECATION")
            window.statusBarColor = Color.parseColor(COLOR_BG)
            @Suppress("DEPRECATION")
            window.navigationBarColor = Color.parseColor(COLOR_BG)
            val controller = WindowInsetsControllerCompat(window, window.decorView)
            controller.isAppearanceLightStatusBars = true
            controller.isAppearanceLightNavigationBars = true
        } catch (_: Exception) {
            // Fall back safely to manifest theme defaults
        }
    }

    @SuppressLint("SetJavaScriptEnabled")
    private fun configureWebView(view: WebView) {
        view.setBackgroundColor(Color.parseColor(COLOR_BG))
        view.overScrollMode = View.OVER_SCROLL_NEVER

        with(view.settings) {
            javaScriptEnabled = true
            domStorageEnabled = true
            loadsImagesAutomatically = true
            useWideViewPort = true
            loadWithOverviewMode = true
            cacheMode = WebSettings.LOAD_DEFAULT
            mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
            mediaPlaybackRequiresUserGesture = false
            javaScriptCanOpenWindowsAutomatically = true
            setSupportZoom(false)
            builtInZoomControls = false
            displayZoomControls = false
        }

        val cookieManager = CookieManager.getInstance()
        cookieManager.setAcceptCookie(true)
        cookieManager.setAcceptThirdPartyCookies(view, true)

        view.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(
                view: WebView?,
                request: WebResourceRequest?
            ): Boolean {
                val uri = request?.url ?: return false
                val scheme = uri.scheme?.lowercase() ?: return false

                if (scheme == "http" || scheme == "https") {
                    val host = uri.host?.lowercase()
                    if (host == allowedHost || host?.endsWith(".$allowedHost") == true) {
                        return false
                    }
                    openExternalUri(uri)
                    return true
                }

                if (scheme == "about") {
                    return false
                }

                if (scheme == "intent") {
                    try {
                        val intent = Intent.parseUri(uri.toString(), Intent.URI_INTENT_SCHEME)
                        if (intent.resolveActivity(packageManager) != null) {
                            startActivity(intent)
                        } else {
                            intent.getStringExtra("browser_fallback_url")?.let { fallback ->
                                openExternalUri(Uri.parse(fallback))
                            }
                        }
                    } catch (_: Exception) {
                        // Ignore malformed intent URIs
                    }
                    return true
                }

                openExternalUri(uri)
                return true
            }

            override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                hasMainFrameError = false
                offlineLayout.visibility = View.GONE
            }

            override fun onReceivedError(
                view: WebView?,
                request: WebResourceRequest?,
                error: WebResourceError?
            ) {
                if (request?.isForMainFrame == true) {
                    hasMainFrameError = true
                    swipeRefresh.isRefreshing = false
                    progressBar.visibility = View.GONE
                    offlineLayout.visibility = View.VISIBLE
                    dismissSplash(immediate = true)
                }
            }

            override fun onPageCommitVisible(view: WebView?, url: String?) {
                if (!hasMainFrameError) {
                    dismissSplash(immediate = false)
                }
            }

            override fun onPageFinished(view: WebView?, url: String?) {
                swipeRefresh.isRefreshing = false
                progressBar.visibility = View.GONE
                if (!hasMainFrameError) {
                    offlineLayout.visibility = View.GONE
                }
                dismissSplash(immediate = false)
                try {
                    CookieManager.getInstance().flush()
                } catch (_: Exception) {
                    // Ignore cookie flush errors on restricted WebView environments
                }
            }
        }

        view.webChromeClient = object : WebChromeClient() {
            override fun onProgressChanged(view: WebView?, newProgress: Int) {
                progressBar.progress = newProgress
                progressBar.visibility = if (newProgress in 1..99 && !hasMainFrameError) {
                    View.VISIBLE
                } else {
                    View.GONE
                }
                if (newProgress >= 75 && !hasMainFrameError) {
                    dismissSplash(immediate = false)
                }
            }

            override fun onShowFileChooser(
                webView: WebView?,
                filePathCallback: ValueCallback<Array<Uri>>?,
                fileChooserParams: FileChooserParams?
            ): Boolean {
                this@MainActivity.filePathCallback?.onReceiveValue(null)
                this@MainActivity.filePathCallback = filePathCallback

                return try {
                    val intent = fileChooserParams?.createIntent() ?: Intent(Intent.ACTION_GET_CONTENT).apply {
                        addCategory(Intent.CATEGORY_OPENABLE)
                        type = "*/*"
                    }
                    @Suppress("DEPRECATION")
                    startActivityForResult(intent, FILE_CHOOSER_REQUEST_CODE)
                    true
                } catch (_: ActivityNotFoundException) {
                    this@MainActivity.filePathCallback = null
                    Toast.makeText(
                        this@MainActivity,
                        getString(R.string.file_chooser_error),
                        Toast.LENGTH_SHORT
                    ).show()
                    false
                }
            }
        }

        view.setDownloadListener { url, userAgent, contentDisposition, mimeType, _ ->
            handleDownload(url, userAgent, contentDisposition, mimeType)
        }
    }

    private fun buildOfflineView(): FrameLayout {
        val container = FrameLayout(this).apply {
            setBackgroundColor(Color.parseColor(COLOR_BG))
            visibility = View.GONE
            isClickable = true
            isFocusable = true
        }

        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dpToPx(32), dpToPx(32), dpToPx(32), dpToPx(32))
        }

        val title = TextView(this).apply {
            text = getString(R.string.offline_title)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 20f)
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.parseColor(COLOR_TEXT_PRIMARY))
            gravity = Gravity.CENTER
        }

        val message = TextView(this).apply {
            text = getString(R.string.offline_message)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f)
            setTextColor(Color.parseColor(COLOR_TEXT_SECONDARY))
            gravity = Gravity.CENTER
            setPadding(0, dpToPx(10), 0, dpToPx(24))
        }

        val buttonBg = GradientDrawable().apply {
            setColor(Color.parseColor(COLOR_ACCENT))
            cornerRadius = dpToPx(10).toFloat()
        }

        val retryButton = Button(this).apply {
            text = getString(R.string.retry_button)
            isAllCaps = false
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f)
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.WHITE)
            background = buttonBg
            setPadding(dpToPx(28), dpToPx(12), dpToPx(28), dpToPx(12))
            setOnClickListener {
                retryLoading()
            }
        }

        content.addView(title)
        content.addView(message)
        content.addView(retryButton)

        container.addView(
            content,
            FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )
        )

        val credit = TextView(this).apply {
            text = getString(R.string.made_by)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f)
            setTextColor(Color.parseColor(COLOR_TEXT_SECONDARY))
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, dpToPx(24))
        }
        container.addView(
            credit,
            FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT,
                FrameLayout.LayoutParams.WRAP_CONTENT,
                Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL
            )
        )

        return container
    }

    private fun buildSplashView(): FrameLayout {
        val container = FrameLayout(this).apply {
            setBackgroundColor(Color.parseColor(COLOR_BG))
            isClickable = true
            isFocusable = true
        }

        val centerContent = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dpToPx(32), dpToPx(32), dpToPx(32), dpToPx(32))
        }

        val appTitle = TextView(this).apply {
            text = getString(R.string.app_name)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 24f)
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.parseColor(COLOR_TEXT_PRIMARY))
            gravity = Gravity.CENTER
        }

        val spinner = ProgressBar(this).apply {
            indeterminateTintList = ColorStateList.valueOf(Color.parseColor(COLOR_ACCENT))
            setPadding(0, dpToPx(20), 0, 0)
        }

        centerContent.addView(appTitle)
        centerContent.addView(spinner)

        container.addView(
            centerContent,
            FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )
        )

        val credit = TextView(this).apply {
            text = getString(R.string.made_by)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f)
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.parseColor(COLOR_TEXT_SECONDARY))
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, dpToPx(28))
        }

        container.addView(
            credit,
            FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT,
                FrameLayout.LayoutParams.WRAP_CONTENT,
                Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL
            )
        )

        return container
    }

    private fun dismissSplash(immediate: Boolean) {
        if (splashDismissed || !::splashLayout.isInitialized) return
        splashDismissed = true
        if (immediate) {
            splashLayout.visibility = View.GONE
        } else {
            splashLayout.animate()
                .alpha(0f)
                .setDuration(250L)
                .withEndAction { splashLayout.visibility = View.GONE }
                .start()
        }
    }

    private fun loadInitialUrl() {
        hasMainFrameError = false
        offlineLayout.visibility = View.GONE
        webView.loadUrl(websiteUrl)
    }

    private fun retryLoading() {
        hasMainFrameError = false
        offlineLayout.visibility = View.GONE
        val currentUrl = webView.url
        if (currentUrl.isNullOrBlank() || currentUrl == "about:blank") {
            webView.loadUrl(websiteUrl)
        } else {
            webView.reload()
        }
    }

    private fun openExternalUri(uri: Uri) {
        try {
            val intent = Intent(Intent.ACTION_VIEW, uri).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            startActivity(intent)
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(this, getString(R.string.no_app_found), Toast.LENGTH_SHORT).show()
        }
    }

    private fun handleDownload(
        url: String,
        userAgent: String?,
        contentDisposition: String?,
        mimeType: String?
    ) {
        val uri = Uri.parse(url)
        val scheme = uri.scheme?.lowercase()
        if (scheme != "http" && scheme != "https") {
            openExternalUri(uri)
            return
        }

        try {
            val fileName = URLUtil.guessFileName(url, contentDisposition, mimeType)
            val request = DownloadManager.Request(uri).apply {
                setMimeType(mimeType)
                CookieManager.getInstance().getCookie(url)?.let { cookie ->
                    addRequestHeader("Cookie", cookie)
                }
                if (!userAgent.isNullOrBlank()) {
                    addRequestHeader("User-Agent", userAgent)
                }
                setTitle(fileName)
                setDescription(getString(R.string.downloading_file))
                setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, fileName)
            }

            val dm = getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
            dm.enqueue(request)
            Toast.makeText(
                this,
                getString(R.string.downloading_named_file, fileName),
                Toast.LENGTH_SHORT
            ).show()
        } catch (_: Exception) {
            openExternalUri(uri)
        }
    }

    private fun registerBackNavigation() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            onBackInvokedDispatcher.registerOnBackInvokedCallback(
                OnBackInvokedDispatcher.PRIORITY_DEFAULT
            ) {
                if (::webView.isInitialized && webView.canGoBack()) {
                    webView.goBack()
                } else {
                    finish()
                }
            }
        }
    }

    @Suppress("DEPRECATION")
    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        if (::webView.isInitialized && webView.canGoBack()) {
            webView.goBack()
        } else {
            super.onBackPressed()
        }
    }

    @Suppress("DEPRECATION")
    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        if (requestCode == FILE_CHOOSER_REQUEST_CODE) {
            val results = WebChromeClient.FileChooserParams.parseResult(resultCode, data)
            filePathCallback?.onReceiveValue(results)
            filePathCallback = null
            return
        }
        super.onActivityResult(requestCode, resultCode, data)
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        if (::webView.isInitialized) {
            webView.saveState(outState)
        }
    }

    override fun onPause() {
        super.onPause()
        CookieManager.getInstance().flush()
        if (::webView.isInitialized) {
            webView.onPause()
        }
    }

    override fun onResume() {
        super.onResume()
        if (::webView.isInitialized) {
            webView.onResume()
        }
    }

    override fun onDestroy() {
        filePathCallback?.onReceiveValue(null)
        filePathCallback = null
        if (::webView.isInitialized) {
            (webView.parent as? ViewGroup)?.removeView(webView)
            webView.stopLoading()
            webView.destroy()
        }
        super.onDestroy()
    }

    private fun dpToPx(dp: Int): Int {
        return TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP,
            dp.toFloat(),
            resources.displayMetrics
        ).toInt()
    }
}

package com.divyabuzzlibrary.wrapper

import android.app.Activity
import android.os.Bundle
import android.view.View
import android.view.WindowManager
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.FrameLayout
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Button
import android.graphics.Color
import android.view.Gravity

class MainActivity : Activity() {

    private lateinit var webView: WebView
    private lateinit var progressBar: ProgressBar
    private lateinit var offlineLayout: FrameLayout

    private val websiteUrl = "https://divyabuzzlibrary.vercel.app/"
    private val allowedHost = "divyabuzzlibrary.vercel.app"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.setFlags(
            WindowManager.LayoutParams.FLAG_FULLSCREEN,
            WindowManager.LayoutParams.FLAG_FULLSCREEN
        )

        val root = FrameLayout(this)

        webView = WebView(this)
        webView.settings.javaScriptEnabled = true
        webView.settings.domStorageEnabled = true
        webView.settings.loadsImagesAutomatically = true
        webView.settings.useWideViewPort = true
        webView.settings.loadWithOverviewMode = true

        progressBar = ProgressBar(
            this, null, android.R.attr.progressBarStyleHorizontal
        )

        offlineLayout = FrameLayout(this)
        offlineLayout.setBackgroundColor(Color.WHITE)
        offlineLayout.visibility = View.GONE

        val message = TextView(this)
        message.text = "Internet connection nahi hai."
        message.textSize = 18f
        message.setTextColor(Color.BLACK)
        message.gravity = Gravity.CENTER

        val retryButton = Button(this)
        retryButton.text = "Retry"
        retryButton.setOnClickListener {
            offlineLayout.visibility = View.GONE
            webView.reload()
        }

        val offlineContent = android.widget.LinearLayout(this)
        offlineContent.orientation = android.widget.LinearLayout.VERTICAL
        offlineContent.gravity = Gravity.CENTER
        offlineContent.addView(message)
        offlineContent.addView(retryButton)

        offlineLayout.addView(
            offlineContent,
            FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )
        )

        root.addView(
            webView,
            FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )
        )

        root.addView(
            progressBar,
            FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                8
            )
        )

        root.addView(
            offlineLayout,
            FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )
        )

        setContentView(root)

        webView.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(
                view: WebView?,
                request: WebResourceRequest?
            ): Boolean {
                val uri = request?.url ?: return true
                return uri.host != allowedHost
            }

            override fun onReceivedError(
                view: WebView?,
                request: WebResourceRequest?,
                error: android.webkit.WebResourceError?
            ) {
                if (request?.isForMainFrame == true) {
                    offlineLayout.visibility = View.VISIBLE
                }
            }

            override fun onPageFinished(view: WebView?, url: String?) {
                progressBar.visibility = View.GONE
                offlineLayout.visibility = View.GONE
            }
        }

        webView.webChromeClient = object : WebChromeClient() {
            override fun onProgressChanged(view: WebView?, progress: Int) {
                progressBar.progress = progress
                progressBar.visibility =
                    if (progress < 100) View.VISIBLE else View.GONE
            }
        }

        webView.loadUrl(websiteUrl)
    }

    override fun onBackPressed() {
        if (::webView.isInitialized && webView.canGoBack()) {
            webView.goBack()
        } else {
            super.onBackPressed()
        }
    }

    override fun onDestroy() {
        if (::webView.isInitialized) {
            webView.destroy()
        }
        super.onDestroy()
    }
}

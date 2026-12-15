package com.example.padelapp

import android.annotation.SuppressLint
import android.os.Bundle
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.appcompat.app.AppCompatActivity

class WebPaymentActivity : AppCompatActivity() {

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(
        savedInstanceState: Bundle?
    ) {
        super.onCreate(savedInstanceState)

        val webView = WebView(this)
        setContentView(webView)

        val url =
            intent.getStringExtra("PAYMENT_URL")
                ?: ""

        webView.settings.javaScriptEnabled =
            true

        webView.webViewClient =
            WebViewClient()

        webView.loadUrl(url)
    }
}
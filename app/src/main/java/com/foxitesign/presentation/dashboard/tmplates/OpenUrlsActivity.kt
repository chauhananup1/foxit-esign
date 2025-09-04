package com.foxitesign.presentation.dashboard.tmplates

import android.content.Intent
import android.graphics.Bitmap
import android.net.http.SslError
import android.os.Bundle
import android.webkit.*
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.foxitesign.R
import com.foxitesign.presentation.dashboard.DashboardActivity
import org.koin.android.ext.android.inject
import xyz.database.SharedPreferenceManager
import xyz.utils.extensions.doGone
import xyz.utils.extensions.doVisible
import xyz.utils.extensions.hideProgressDialog
import xyz.utils.extensions.showProgressDialog

class OpenUrlsActivity : AppCompatActivity() {

    private val preferenceManager: SharedPreferenceManager by inject()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_open_urls)

        val webView = findViewById<WebView>(R.id.webView)
        val homeBtnTv = findViewById<TextView>(R.id.homeBtnTv)
        val pageTitle = findViewById<TextView>(R.id.pageTitle)
        val closeImg = findViewById<ImageView>(R.id.closeImg)
        WebStorage.getInstance().deleteAllData()

//        // Clear all the cookies
//        CookieManager.getInstance().removeAllCookies(null)
//        CookieManager.getInstance().flush()
//
//        webView.clearCache(true);
//        webView.clearFormData()
//        webView.clearHistory()
//        webView.clearSslPreferences()

        webView.settings.javaScriptEnabled = true
        webView.settings.javaScriptCanOpenWindowsAutomatically = true
        webView.settings.domStorageEnabled = true
        webView.settings.allowFileAccess = true
        webView.settings.loadWithOverviewMode = true
        webView.settings.useWideViewPort = true
        webView.settings.builtInZoomControls = true
        webView.settings.pluginState = WebSettings.PluginState.ON
        webView.settings.mediaPlaybackRequiresUserGesture = false
        CookieManager.getInstance().setAcceptCookie(true)
        CookieManager.getInstance().setAcceptThirdPartyCookies(webView, true)
        val customWebViewClient = MyWebViewClient()
        webView.webViewClient = customWebViewClient
        webView.loadUrl(preferenceManager.getUrl()!!)


        if (preferenceManager.getFromSettingPage()) {
            homeBtnTv.doGone()
            closeImg.doVisible()
            pageTitle.text = preferenceManager.getSettingType()
        } else if (preferenceManager.getSettingType().equals("FromDocumentPage")) {
            homeBtnTv.doGone()
            closeImg.doVisible()
        } else if (preferenceManager.getSettingType().equals("SendDocumentPage")) {
            homeBtnTv.doVisible()
            closeImg.doGone()
            pageTitle.text = getString(R.string.signature)
        }


        homeBtnTv.setOnClickListener {

            preferenceManager.setFromTemplate("")
            preferenceManager.setDocumentType("")
            preferenceManager.setFromSettingPage(false)
            preferenceManager.setUrl("")
            val intent = Intent(this, DashboardActivity::class.java)
            startActivity(intent)
            finishAffinity()
        }

        closeImg.setOnClickListener {

            onBackPressed()
        }


    }

    inner class MyWebViewClient : WebViewClient() {

        override fun shouldOverrideUrlLoading(view: WebView, url: String?): Boolean {
            view.loadUrl(url!!)
            return true
        }

        override fun onReceivedSslError(view: WebView?, handler: SslErrorHandler, error: SslError?) {
            val builder = AlertDialog.Builder(this@OpenUrlsActivity)

            val message = when (error?.primaryError) {
                SslError.SSL_UNTRUSTED -> "The certificate authority is not trusted."
                SslError.SSL_EXPIRED -> "The certificate has expired."
                SslError.SSL_IDMISMATCH -> "The certificate Hostname mismatch."
                SslError.SSL_NOTYETVALID -> "The certificate is not yet valid."
                SslError.SSL_DATE_INVALID -> "The date of the certificate is invalid"
                else -> "A generic error occurred"
            }

            builder.setTitle("SSL Certificate Error")
            builder.setMessage(message)

            builder.setPositiveButton("Continue") { _,_ -> handler.proceed() }
            builder.setNegativeButton("Cancel") { _,_ -> handler.cancel() }

            val dialog = builder.create()
            dialog.show()
        }
        override fun onPageStarted(view: WebView?, url: String?, facIcon: Bitmap?) {
            //SHOW LOADING IF IT ISNT ALREADY VISIBLE

            showProgressDialog()
        }

        override fun onPageFinished(view: WebView?, url: String?) {
            hideProgressDialog()
        }


    }
}
package com.foxitesign.presentation.authorization.login

import android.annotation.SuppressLint
import android.annotation.TargetApi
import android.content.Context
import android.content.Intent
import android.net.http.SslError
import android.net.http.SslError.*
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.View
import android.webkit.*
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.FragmentActivity
import com.foxitesign.R
import com.foxitesign.databinding.WebviewLoginFragmentBinding
import com.foxitesign.presentation.authorization.AuthorizationActivity
import com.foxitesign.presentation.dashboard.DashboardActivity
import org.koin.android.ext.android.inject
import org.koin.androidx.viewmodel.ext.android.viewModel
import xyz.core.auth.domain.AuthFailure
import xyz.core.domain.Failure
import xyz.database.SharedPreferenceManager
import xyz.utils.base.BaseFragment
import xyz.utils.extensions.hideProgressDialog
import xyz.utils.extensions.showProgressDialog
import java.net.URLEncoder

class WebViewLoginFragment : BaseFragment<WebviewLoginFragmentBinding>() {
    private var isFrom: String = ""
    private val preferenceManager: SharedPreferenceManager by inject()
    private val viewModel by viewModel<LoginViewModel>()
    private val viewModelEsign by viewModel<LoginViewModelEsign>()
    override fun getLayoutRes(): Int = R.layout.webview_login_fragment

    override fun onFragmentAttach(context: Context) {
        isFrom = requireArguments().getString("LoginType")!!

    }

    override fun activityCreated() {
        viewModel.failure.observe(this) {
            when (it) {
                is Failure.ServerError -> showError(resources.getString(R.string.internet_error))
                is Failure.NetworkConnection -> showError(it.message)
                is AuthFailure.UnknownError -> showError(it.message)
                is Failure.DataBaseError -> showError(it.message)
                else -> showError(resources.getString(R.string.internet_error))
            }
        }
        viewModel.loader.observe(this) {
            //if (it) showProgressDialog() else hideProgressDialog()
        }

        viewModel.loginUser.observe(this) {

            preferenceManager.setToken(it.access_token)
            viewModelEsign.getEsignToken(it.access_token)

        }


        viewModelEsign.failure.observe(this) {
            when (it) {
                is Failure.ServerError -> showError(it.message)
                is Failure.NetworkConnection -> showError(it.message)
                is AuthFailure.UnknownError -> showError(it.message)
                is Failure.DataBaseError -> showError(it.message)
                else -> showError("Server Error")
            }
        }
        viewModelEsign.loader.observe(this) {
            if (it) showProgressDialog() else hideProgressDialog()
        }



        viewModelEsign.loginEsignUser.observe(this) {
            hideProgressDialog()
            if (it.access_token != null) {
                preferenceManager.setLoggedIn(true)
                preferenceManager.setApiUrl("")
                preferenceManager.setApiUrl(it.instance_url)
                preferenceManager.setEsignToken(it.access_token)
                val intent = Intent(context, DashboardActivity::class.java)
                requireContext().startActivity(intent)
                requireActivity().finishAffinity()
            } else {
                showAlert("Service Temporarily unavailable.Please try again later")
            }

        }
    }

    private fun showAlert(message: String) {
        val builder = AlertDialog.Builder(requireContext(), R.style.Theme_Custom_Dialog)
            .create()
        val view = layoutInflater.inflate(R.layout.alert_dialog, null)
        val button = view.findViewById<TextView>(R.id.button)
        val messageTv = view.findViewById<TextView>(R.id.messageTv)
        messageTv.text = message
        builder.setView(view)
        button.setOnClickListener {
            val intent = Intent(context, AuthorizationActivity::class.java)
            requireContext().startActivity(intent)
            requireActivity().finishAffinity()
            builder.dismiss()
        }
        builder.setCanceledOnTouchOutside(false)
        builder.show()
    }

    private fun showError(message: String?) {
        if (message!!.contains("Invalid data")) {
            // showSnackBar(message)
        } else {
            //showSnackBar(message)
        }
    }


    @SuppressLint("SetJavaScriptEnabled")
    override fun onViewReady(savedInstanceState: Bundle?) {


        // Clear all the Application Cache, Web SQL Database and the HTML5 Web Storage
        WebStorage.getInstance().deleteAllData()

        // Clear all the cookies
        CookieManager.getInstance().removeAllCookies(null)
        CookieManager.getInstance().flush()

        binding.webView.clearCache(true)
        binding.webView.clearFormData()
        binding.webView.clearHistory()
        binding.webView.clearSslPreferences()

        binding.webView.settings.javaScriptEnabled = true
        binding.webView.settings.javaScriptCanOpenWindowsAutomatically = true
        binding.webView.settings.domStorageEnabled = true
        binding.webView.settings.allowFileAccess = true

        // onPageFinished and override Url loading.
        val customWebViewClient =
            CustomWebViewClient(binding, preferenceManager, requireActivity(), viewModel)
        binding.webView.settings.userAgentString = "Chrome/87.0.4 Mobile"
        val url: String
        when (isFrom) {

            "LoginButton" -> {
                url = URLEncoder.encode("hf=0&darkmode=0&hideGoogle=1&jumpSignup=0", "UTF-8")
                binding.webView.loadUrl("https://account.foxit.com/cas/oauth2/authorize?client_id=d8bd1402-1328-4f8e-b0b7-67faec39cdfc&response_type=code&redirect_uri=FoxiteSign://login&param=$url")
            }
            "GoogleBtnLogin" -> {
                binding.webView.loadUrl("https://account.foxit.com/cas/oauth2/authorize?client_id=d8bd1402-1328-4f8e-b0b7-67faec39cdfc&response_type=code&redirect_uri=FoxiteSign://login&param=type=google")
            }
            "CreateNewAccount" -> {
                url = URLEncoder.encode("hf=0&darkmode=0&hideGoogle=0&jumpSignup=1", "UTF-8")
                binding.webView.loadUrl("https://account.foxit.com/cas/oauth2/authorize?client_id=d8bd1402-1328-4f8e-b0b7-67faec39cdfc&response_type=code&redirect_uri=FoxiteSign://login&param=$url")
            }
        }
        binding.webView.webViewClient = customWebViewClient
        setListeners()
    }

    class CustomWebViewClient(
        var binding: WebviewLoginFragmentBinding,
        private val preferenceManager: SharedPreferenceManager,
        var requireActivity: FragmentActivity,
        private val viewModel: LoginViewModel,
    ) : WebViewClient() {


        @Deprecated("Deprecated in Java")
        override fun shouldInterceptRequest(view: WebView?, url: String?): WebResourceResponse? {
            val intercept = shouldInterceptResult(url)
            return if (intercept.first) {
                intercept.second
            } else {
                super.shouldInterceptRequest(view, url)
            }
        }

        @TargetApi(Build.VERSION_CODES.N)
        override fun shouldInterceptRequest(
            view: WebView?,
            request: WebResourceRequest?,
        ): WebResourceResponse? {
            val intercept = shouldInterceptResult(request?.url?.toString())
            return if (intercept.first) {
                intercept.second
            } else {
                super.shouldInterceptRequest(view, request)
            }
        }

        private fun shouldInterceptResult(url: String?): Pair<Boolean, WebResourceResponse?> {
            Log.e("Url", "$url")
            val authorizationCode: String?
            val authorizationCodeFinal: String?
            if (url!!.contains("foxitesign://login?code")) {

                requireActivity.runOnUiThread {
                    binding.webView.visibility = View.INVISIBLE
                }

                authorizationCode = url.split("=")[1]
                val re = Regex("[^A-Za-z0-9 ]")
                authorizationCodeFinal = re.replace(authorizationCode, "")

                Log.e("AuthorizationCode", authorizationCodeFinal)
                preferenceManager.setAuthorizationCode(authorizationCodeFinal)

                requireActivity.runOnUiThread {
                    viewModel.getToken(authorizationCodeFinal)
                }
            }
            return Pair(false, null)
        }

        override fun onReceivedSslError(view: WebView?, handler: SslErrorHandler, error: SslError?) {
            val builder = AlertDialog.Builder(requireActivity)

            val message = when (error?.primaryError) {
                SSL_UNTRUSTED -> "The certificate authority is not trusted."
                SSL_EXPIRED -> "The certificate has expired."
                SSL_IDMISMATCH -> "The certificate Hostname mismatch."
                SSL_NOTYETVALID -> "The certificate is not yet valid."
                SSL_DATE_INVALID -> "The date of the certificate is invalid"
                else -> "A generic error occurred"
            }

            builder.setTitle("SSL Certificate Error")
            builder.setMessage(message)

            builder.setPositiveButton("Continue") { _,_ -> handler.proceed() }
            builder.setNegativeButton("Cancel") { _,_ -> handler.cancel() }

            val dialog = builder.create()
            dialog.show()
        }
    }

    private fun setListeners() {
        binding.closeImg.setOnClickListener {
            requireActivity().onBackPressed()
        }
        //findNavController().navigate(R.id.action_loginFragment_to_webViewLoginFragment)
    }
}
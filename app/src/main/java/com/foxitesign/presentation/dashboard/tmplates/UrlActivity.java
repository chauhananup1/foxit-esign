package com.foxitesign.presentation.dashboard.tmplates;

import android.app.Activity;
import android.app.ProgressDialog;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.View;
import android.webkit.CookieManager;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.foxitesign.R;
import com.foxitesign.presentation.dashboard.DashboardActivity;

import xyz.database.SharedPreferenceManager;

public class UrlActivity extends AppCompatActivity {

    WebView webView;
    TextView homeBtnTv, pageTitle;
    ImageView closeImg;
    private ValueCallback<Uri> mUploadMessage;
    public ValueCallback<Uri[]> uploadMessage;
    public static final int REQUEST_SELECT_FILE = 100;
    private final static int FILECHOOSER_RESULTCODE = 1;
    private SharedPreferenceManager preferenceManager;
    ProgressDialog progressDialoge;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_url);
        preferenceManager = new SharedPreferenceManager(this);
        progressDialoge = new ProgressDialog(this, R.style.AppCompatAlertDialogStyle);
        progressDialoge.setMessage("Please wait...");

        webView = findViewById(R.id.webView);
        homeBtnTv = findViewById(R.id.homeBtnTv);
        pageTitle = findViewById(R.id.pageTitle);
        closeImg = findViewById(R.id.closeImg);
        if (preferenceManager.getFromSettingPage()) {
            homeBtnTv.setVisibility(View.GONE);
            closeImg.setVisibility(View.VISIBLE);
            pageTitle.setText(preferenceManager.getSettingType());
        } else if (preferenceManager.getSettingType().equals("FromDocumentPage")) {
            homeBtnTv.setVisibility(View.GONE);
            closeImg.setVisibility(View.VISIBLE);
        } else if (preferenceManager.getSettingType().equals("SendDocumentPage")) {

            homeBtnTv.setVisibility(View.VISIBLE);
            closeImg.setVisibility(View.GONE);
            pageTitle.setText(getString(R.string.signature));
        }
        homeBtnTv.setOnClickListener(v -> {
            preferenceManager.setFromTemplate("");
            preferenceManager.setDocumentType("");
            preferenceManager.setFromSettingPage(false);
            preferenceManager.setUrl("");
            Intent i = new Intent(UrlActivity.this, DashboardActivity.class);
            startActivity(i);
            finishAffinity();
        });

        closeImg.setOnClickListener(v -> onBackPressed());

        webView.getSettings().setDomStorageEnabled(true);
        webView.getSettings().setLoadWithOverviewMode(true);
        webView.getSettings().setUseWideViewPort(true);
        webView.getSettings().setBuiltInZoomControls(true);
        webView.getSettings().setPluginState(WebSettings.PluginState.ON);
        webView.getSettings().setJavaScriptEnabled(true);
        webView.getSettings().setMediaPlaybackRequiresUserGesture(false);
        CookieManager.getInstance().setAcceptCookie(true);
        CookieManager.getInstance().setAcceptThirdPartyCookies(webView, true);
        webView.loadUrl(preferenceManager.getUrl());


        webView.setWebChromeClient(new WebChromeClient() {

            public void onProgressChanged(WebView view, int progress) {
                if (!isFinishing()) {
                    progressDialoge.show();
                }

                if (progress == 100 && progressDialoge.isShowing())
                    progressDialoge.dismiss();
            }

            // For 3.0+ Devices (Start)
            // onActivityResult attached before constructor
            protected void openFileChooser(ValueCallback uploadMsg, String acceptType) {
                mUploadMessage = uploadMsg;
                Intent i = new Intent(Intent.ACTION_GET_CONTENT);
                i.addCategory(Intent.CATEGORY_OPENABLE);
                i.setType("image/*");
                startActivityForResult(Intent.createChooser(i, "File Browser"), FILECHOOSER_RESULTCODE);
            }


            // For Lollipop 5.0+ Devices
            public boolean onShowFileChooser(WebView mWebView, ValueCallback<Uri[]> filePathCallback, WebChromeClient.FileChooserParams fileChooserParams) {
                if (uploadMessage != null) {
                    uploadMessage.onReceiveValue(null);
                    uploadMessage = null;
                }

                uploadMessage = filePathCallback;

                Intent intent = null;
                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP) {
                    intent = fileChooserParams.createIntent();
                }
                try {
                    startActivityForResult(intent, REQUEST_SELECT_FILE);
                } catch (ActivityNotFoundException e) {
                    uploadMessage = null;
                    return false;
                }
                return true;
            }

            //For Android 4.1 only
            protected void openFileChooser(ValueCallback<Uri> uploadMsg, String acceptType, String capture) {
                mUploadMessage = uploadMsg;
                Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
                intent.addCategory(Intent.CATEGORY_OPENABLE);
                intent.setType("image/*");
                startActivityForResult(Intent.createChooser(intent, "File Browser"), FILECHOOSER_RESULTCODE);
            }

            protected void openFileChooser(ValueCallback<Uri> uploadMsg) {
                mUploadMessage = uploadMsg;
                Intent i = new Intent(Intent.ACTION_GET_CONTENT);
                i.addCategory(Intent.CATEGORY_OPENABLE);
                i.setType("image/*");
                startActivityForResult(Intent.createChooser(i, "File Chooser"), FILECHOOSER_RESULTCODE);
            }
        });

        webView.setWebViewClient(new xWebViewClient());
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent intent) {
        super.onActivityResult(requestCode, resultCode, intent);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            if (requestCode == REQUEST_SELECT_FILE) {
                if (uploadMessage == null)
                    return;
                uploadMessage.onReceiveValue(WebChromeClient.FileChooserParams.parseResult(resultCode, intent));
                uploadMessage = null;
            }
        } else if (requestCode == FILECHOOSER_RESULTCODE) {
            if (null == mUploadMessage)
                return;
            // Use MainActivity.RESULT_OK if you're implementing WebView inside Fragment
            // Use RESULT_OK only if you're implementing WebView inside an Activity
            Uri result = intent == null || resultCode != UrlActivity.RESULT_OK ? null : intent.getData();
            mUploadMessage.onReceiveValue(result);
            mUploadMessage = null;
        }

    }


    private static class xWebViewClient extends WebViewClient {
        @Override
        public boolean shouldOverrideUrlLoading(WebView view, String url) {
            view.loadUrl(url);
            return true;
        }
    }


    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {

        if (keyCode == KeyEvent.KEYCODE_BACK && webView.canGoBack()) {
            webView.goBack();
            return true;
        }

        return super.onKeyDown(keyCode, event);
    }

    @Override
    protected void onStop() {

        if (progressDialoge != null) {
            progressDialoge.dismiss();
        }
        super.onStop();
    }

    @Override
    protected void onDestroy() {
        if (progressDialoge != null) {
            progressDialoge.dismiss();
        }
        super.onDestroy();
    }
}
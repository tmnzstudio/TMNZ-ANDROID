package com.tmnzstudio.platinum;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.Typeface;
import android.net.Uri;
import android.view.Gravity;
import android.view.View;
import android.webkit.*;
import android.widget.*;
import java.util.Locale;

public class MainActivity extends Activity {

    private WebView webView;
    private LinearLayout splash;
    private ValueCallback<Uri[]> fileCallback;

    private static final int FILE_REQUEST = 1001;

    private static final String WEBSITE =
        "https://tmnz3.onrender.com/";

    private static final int BLACK =
        Color.rgb(16, 17, 20);

    private static final int GOLD =
        Color.rgb(212, 175, 55);

    @Override
    protected void attachBaseContext(Context base) {
        Configuration config = new Configuration(
            base.getResources().getConfiguration()
        );
        config.setLocale(Locale.ENGLISH);
        super.attachBaseContext(
            base.createConfigurationContext(config)
        );
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        getWindow().setStatusBarColor(BLACK);
        getWindow().setNavigationBarColor(BLACK);

        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(BLACK);

        webView = new WebView(this);
        webView.setBackgroundColor(BLACK);

        root.addView(webView,
            new FrameLayout.LayoutParams(-1, -1));

        splash = new LinearLayout(this);
        splash.setOrientation(LinearLayout.VERTICAL);
        splash.setGravity(Gravity.CENTER);
        splash.setBackgroundColor(BLACK);
        splash.setPadding(24, 24, 24, 24);

        ImageView logo = new ImageView(this);
        logo.setImageResource(R.drawable.ic_launcher);

        int logoSize = (int) (
            120 * getResources()
            .getDisplayMetrics().density
        );

        splash.addView(logo,
            new LinearLayout.LayoutParams(
                logoSize, logoSize
            ));

        TextView title = new TextView(this);
        title.setText("TMNZ");
        title.setTextColor(GOLD);
        title.setTextSize(42);
        title.setTypeface(
            Typeface.DEFAULT, Typeface.BOLD
        );
        title.setGravity(Gravity.CENTER);
        splash.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText("MUSIC STUDIO PLATINUM");
        subtitle.setTextColor(Color.WHITE);
        subtitle.setTextSize(18);
        subtitle.setGravity(Gravity.CENTER);
        splash.addView(subtitle);

        TextView slogan = new TextView(this);
        slogan.setText(
            "Your imagination. Your music."
        );
        slogan.setTextColor(GOLD);
        slogan.setTextSize(15);
        slogan.setGravity(Gravity.CENTER);
        slogan.setPadding(0, 24, 0, 24);
        splash.addView(slogan);

        ProgressBar progress = new ProgressBar(this);
        progress.setIndeterminateTintList(
            android.content.res.ColorStateList
                .valueOf(GOLD)
        );
        splash.addView(progress);

        TextView loading = new TextView(this);
        loading.setText("Loading Platinum Studio...");
        loading.setTextColor(Color.LTGRAY);
        loading.setPadding(0, 20, 0, 0);
        splash.addView(loading);

        root.addView(splash,
            new FrameLayout.LayoutParams(-1, -1));

        setContentView(root);

        WebSettings settings = webView.getSettings();

        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setAllowFileAccess(false);
        settings.setAllowContentAccess(true);
        settings.setMediaPlaybackRequiresUserGesture(true);
        settings.setUseWideViewPort(true);
        settings.setLoadWithOverviewMode(true);
        settings.setTextZoom(100);
        settings.setSupportZoom(false);
        settings.setBuiltInZoomControls(false);
        settings.setDisplayZoomControls(false);
        settings.setMixedContentMode(
            WebSettings.MIXED_CONTENT_NEVER_ALLOW
        );

        CookieManager.getInstance()
            .setAcceptCookie(true);

        webView.setWebChromeClient(
            new WebChromeClient() {

                @Override
                public boolean onShowFileChooser(
                    WebView view,
                    ValueCallback<Uri[]> callback,
                    FileChooserParams params
                ) {

                    if (fileCallback != null) {
                        fileCallback.onReceiveValue(null);
                    }

                    fileCallback = callback;

                    try {
                        startActivityForResult(
                            params.createIntent(),
                            FILE_REQUEST
                        );
                    } catch (Exception e) {
                        fileCallback.onReceiveValue(null);
                        fileCallback = null;

                        Toast.makeText(
                            MainActivity.this,
                            "Unable to open file picker",
                            Toast.LENGTH_SHORT
                        ).show();
                    }

                    return true;
                }
            }
        );

        webView.setWebViewClient(
            new WebViewClient() {

                @Override
                public void onPageFinished(
                    WebView view, String url
                ) {
                    super.onPageFinished(view, url);
                    splash.setVisibility(View.GONE);
                }

                @Override
                public boolean shouldOverrideUrlLoading(
                    WebView view,
                    WebResourceRequest request
                ) {
                    Uri uri = request.getUrl();

                    if ("https".equals(uri.getScheme())
                        && "tmnz3.onrender.com"
                            .equals(uri.getHost())) {
                        return false;
                    }

                    if ("https".equals(uri.getScheme())) {
                        openExternal(uri);
                    }

                    return true;
                }
            }
        );

        webView.setDownloadListener(
            (url, agent, disposition, mime, length) -> {

                Uri uri = Uri.parse(url);

                if ("https".equals(uri.getScheme())) {
                    openExternal(uri);
                } else {
                    Toast.makeText(
                        this,
                        "Download unavailable",
                        Toast.LENGTH_SHORT
                    ).show();
                }
            }
        );

        webView.loadUrl(WEBSITE);

        splash.postDelayed(() ->
            splash.setVisibility(View.GONE),
            15000
        );
    }

    private void openExternal(Uri uri) {
        try {
            startActivity(
                new Intent(Intent.ACTION_VIEW, uri)
            );
        } catch (Exception e) {
            Toast.makeText(
                this,
                "Unable to open link",
                Toast.LENGTH_SHORT
            ).show();
        }
    }

    @Override
    protected void onActivityResult(
        int requestCode,
        int resultCode,
        Intent data
    ) {
        super.onActivityResult(
            requestCode, resultCode, data
        );

        if (requestCode == FILE_REQUEST
            && fileCallback != null) {

            fileCallback.onReceiveValue(
                WebChromeClient.FileChooserParams
                    .parseResult(resultCode, data)
            );

            fileCallback = null;
        }
    }

    @Override
    public void onBackPressed() {
        if (webView.canGoBack()) {
            webView.goBack();
        } else {
            super.onBackPressed();
        }
    }
                }

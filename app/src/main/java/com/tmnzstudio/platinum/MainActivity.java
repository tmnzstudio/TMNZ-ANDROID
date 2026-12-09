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
    private LinearLayout splash, shell, nav;
    private ScrollView home;
    private TextView[] navItems;
    private String pendingTab, pendingTool;
    private boolean ready = false;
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

        shell = new LinearLayout(this);
        shell.setOrientation(LinearLayout.VERTICAL);
        root.addView(shell, new FrameLayout.LayoutParams(-1,-1));
        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.VERTICAL);
        header.setPadding(dp(18),dp(10),dp(18),dp(10));
        header.addView(text("TMNZ",30,GOLD));
        header.addView(text("PLATINUM COMMERCIAL PRO",12,GOLD));
        shell.addView(header);
        FrameLayout content = new FrameLayout(this);
        shell.addView(content,new LinearLayout.LayoutParams(-1,0,1));
        content.addView(webView,new FrameLayout.LayoutParams(-1,-1));
        home = buildHome();
        content.addView(home,new FrameLayout.LayoutParams(-1,-1));
        nav = new LinearLayout(this);
        nav.setBackgroundColor(Color.rgb(27,29,35));
        String[] names={"Home","Studio","Credits","Account"};
        String[] icons={"⌂","♫","▣","◎"};
        navItems=new TextView[4];
        for(int i=0;i<4;i++) {
            final int index=i;
            TextView item=text(icons[i]+"\n"+names[i],14,Color.LTGRAY);
            item.setGravity(Gravity.CENTER);
            nav.addView(item,new LinearLayout.LayoutParams(0,dp(64),1));
            navItems[i]=item;
            item.setOnClickListener(v->{if(index==0) showHome(); else openStudio(index==1?"Audio Studio":"Account & Payments",index==2?"Credits":null,index);});
        }
        shell.addView(nav);
        showHome();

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
        settings.setLoadWithOverviewMode(false);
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
                    ready=true;
                    if(pendingTab!=null) selectWebTab();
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

    private int dp(int n) { return Math.round(n*getResources().getDisplayMetrics().density); }
    private TextView text(String value,int size,int color) {
        TextView t=new TextView(this); t.setText(value); t.setTextSize(size); t.setTextColor(color); return t;
    }
    private android.graphics.drawable.GradientDrawable tileBackground() {
        android.graphics.drawable.GradientDrawable d=new android.graphics.drawable.GradientDrawable();
        d.setColor(Color.rgb(32,34,41)); d.setCornerRadius(dp(14)); d.setStroke(dp(1),Color.rgb(75,65,43)); return d;
    }
    private ScrollView buildHome() {
        ScrollView scroll=new ScrollView(this); scroll.setBackgroundColor(BLACK);
        LinearLayout body=new LinearLayout(this); body.setOrientation(1); body.setPadding(dp(16),dp(12),dp(16),dp(20)); scroll.addView(body);
        TextView credits=text("Credits & secure payments  ›",18,GOLD); credits.setPadding(dp(16),dp(20),dp(16),dp(20)); credits.setBackground(tileBackground()); body.addView(credits); credits.setOnClickListener(v->openStudio("Account & Payments","Credits",2));
        TextView welcome=text("Welcome to your studio",24,Color.WHITE); welcome.setPadding(0,dp(24),0,dp(6)); body.addView(welcome); body.addView(text("Create. Produce. Master.",15,Color.LTGRAY));
        String[] labels={"Music AI","Master PRO","10-Band EQ","Bass Boost","Noise Reduction","Audio Extractor","Speech Studio","Audio Converter","Trim Audio","Volume Boost"};
        String[] symbols={"♫","◉","≋","◈","∿","▷","♩","⇄","✂","◖"};
        String[] tabs={"English AI","Audio Studio","Audio Studio","Audio Studio","Audio Studio","Video Audio Extractor","Speech Studio","Audio Studio","Audio Studio","Audio Studio"};
        String[] tools={null,"Master PRO","Equalizer","Bass Boost","Noise Reduction",null,null,"Convert","Trim","Volume Boost"};
        for(int i=0;i<labels.length;i+=2){
            LinearLayout row=new LinearLayout(this); body.addView(row,new LinearLayout.LayoutParams(-1,-2));
            for(int j=i;j<Math.min(i+2,labels.length);j++){
                final int k=j; LinearLayout tile=new LinearLayout(this); tile.setOrientation(1); tile.setGravity(Gravity.CENTER); tile.setBackground(tileBackground());
                LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,dp(104),1); lp.setMargins(dp(4),dp(8),dp(4),0); row.addView(tile,lp);
                TextView symbol=text(symbols[j],30,GOLD); symbol.setGravity(Gravity.CENTER); tile.addView(symbol);
                TextView label=text(labels[j],15,Color.WHITE); label.setGravity(Gravity.CENTER); tile.addView(label);
                tile.setContentDescription(labels[j]); tile.setOnClickListener(v->openStudio(tabs[k],tools[k],1));
            }
        }
        return scroll;
    }
    private void highlight(int selected){ if(navItems!=null) for(int i=0;i<navItems.length;i++) if(navItems[i]!=null) navItems[i].setTextColor(i==selected?GOLD:Color.LTGRAY); }
    private void showHome(){ pendingTab=null; pendingTool=null; home.setVisibility(View.VISIBLE); webView.setVisibility(View.INVISIBLE); highlight(0); }
    private void openStudio(String tab,String tool,int index){ home.setVisibility(View.GONE); webView.setVisibility(View.VISIBLE); highlight(index); pendingTab=tab; pendingTool=tool; if(ready) selectWebTab(); }
    private void selectWebTab(){
        if(pendingTab==null)return;
        String tab=org.json.JSONObject.quote(pendingTab), tool=org.json.JSONObject.quote(pendingTool==null?"":pendingTool);
        String js="(function(){const tab="+tab+",tool="+tool+";let n=0;function run(){const b=[...document.querySelectorAll('button[role=tab],.tab-nav button')].find(x=>x.textContent.trim()===tab);if(!b){if(n++<60)setTimeout(run,250);return;}b.click();setTimeout(()=>{if(!tool)return;const visible=x=>x.getClientRects().length>0;const items=[...document.querySelectorAll('label,button,summary,h1,h2,h3,h4')].filter(visible);let e=items.find(x=>x.textContent.trim()===tool);if(!e&&tool==='Credits')e=items.find(x=>x.textContent.trim()==='My credits');if(!e&&tool==='Volume Boost')e=items.find(x=>x.textContent.trim().includes('Volume Boost'));if(e){if(e.querySelector('input[type=radio]'))e.click();e.scrollIntoView({block:'center'});}},350);}run();})()";
        webView.evaluateJavascript(js,null);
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
        if (home.getVisibility()!=View.VISIBLE) {
            showHome();
        } else if (webView.canGoBack()) {
            webView.goBack();
        } else {
            super.onBackPressed();
        }
    }
                }

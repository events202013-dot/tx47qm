package sg.onecommunity.eventmap;

import android.app.Activity;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;
import android.view.WindowManager;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

/* The TV event map as a full-screen app.
   It opens the live website, so changes made to the website still reach the screen.
   If the website cannot be reached (no internet, or it takes longer than 10 seconds),
   it opens the copy of the map that is built into this app instead. */
public class MainActivity extends Activity {
    static final String LIVE = "https://event-tv.events202013.workers.dev/";
    static final String BUILT_IN = "file:///android_asset/www/index.html";
    WebView web;
    boolean usingBuiltIn = false, liveLoaded = false;
    final Handler handler = new Handler(Looper.getMainLooper());

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        web = new WebView(this);
        web.setBackgroundColor(Color.rgb(255, 247, 236));
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setAllowFileAccess(true);
        s.setAllowFileAccessFromFileURLs(true);
        s.setMediaPlaybackRequiresUserGesture(false);
        s.setLoadWithOverviewMode(false);
        s.setUseWideViewPort(false);
        s.setSupportZoom(false);
        s.setBuiltInZoomControls(false);
        s.setTextZoom(100);
        web.setWebViewClient(new WebViewClient() {
            @Override public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest r) {
                return true; // stay on the map: links do not open anything else
            }
            @Override public void onReceivedError(WebView v, WebResourceRequest r, WebResourceError e) {
                if (r.isForMainFrame()) useBuiltIn();
            }
            @Override public void onPageFinished(WebView v, String url) {
                if (url != null && url.startsWith("https://")) liveLoaded = true;
                hideBars();
                // tell the page the real screen size, so the map fits the whole screen
                for (int ms : new int[]{100, 600, 1500, 4000}) handler.postDelayed(() -> sendSize(url), ms);
            }
        });
        setContentView(web);
        hideBars();
        web.loadUrl(LIVE);
        handler.postDelayed(() -> { if (!liveLoaded) useBuiltIn(); }, 10000);
    }

    void sendSize(String url) {
        float d = getResources().getDisplayMetrics().density;
        int w = Math.round(web.getWidth() / d), h = Math.round(web.getHeight() / d);
        if (w < 10 || h < 10) return;
        web.evaluateJavascript("window.APP_W=" + w + ";window.APP_H=" + h
            + ";window.dispatchEvent(new Event('resize'));APP_W+'x'+APP_H+' inner '+innerWidth+'x'+innerHeight",
            r -> Log.i("EventMap", url + " " + r));
    }

    @Override protected void onResume() { super.onResume(); handler.postDelayed(() -> sendSize(web.getUrl()), 300); }

    void useBuiltIn() {
        if (usingBuiltIn) return;
        usingBuiltIn = true;
        web.stopLoading();
        web.loadUrl(BUILT_IN);
    }

    void hideBars() {
        View d = getWindow().getDecorView();
        d.setSystemUiVisibility(View.SYSTEM_UI_FLAG_LAYOUT_STABLE | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
            | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
            | View.SYSTEM_UI_FLAG_FULLSCREEN | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY);
    }

    @Override public void onWindowFocusChanged(boolean f) { super.onWindowFocusChanged(f); if (f) hideBars(); }
    @Override public void onBackPressed() { /* the back button does nothing, so visitors cannot leave the map */ }
}

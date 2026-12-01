package pl.tvplayer.pilot;

import android.app.Activity;
import android.graphics.Color;
import android.os.Bundle;
import android.view.KeyEvent;
import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.util.Collections;
import android.webkit.JavascriptInterface;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

/** Pilot do TV Player: laczy sie z laptopem przez Wi-Fi. */
public class MainActivity extends Activity {
    private WebView web;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        web = new WebView(this);
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setAllowFileAccess(true);
        s.setAllowFileAccessFromFileURLs(true);
        s.setAllowUniversalAccessFromFileURLs(true);
        s.setCacheMode(WebSettings.LOAD_NO_CACHE);
        web.setWebViewClient(new WebViewClient());
        web.addJavascriptInterface(new Net(), "AndroidNet");
        web.setBackgroundColor(Color.rgb(13, 15, 20));
        setContentView(web);
        web.loadUrl("file:///android_asset/index.html");
    }

    /** Podaje adresy IP telefonu (Wi-Fi i hotspot), zeby pilot wiedzial, gdzie szukac laptopa. */
    static class Net {
        @JavascriptInterface
        public String ips() {
            StringBuilder sb = new StringBuilder();
            try {
                for (NetworkInterface ni : Collections.list(NetworkInterface.getNetworkInterfaces())) {
                    if (!ni.isUp() || ni.isLoopback()) continue;
                    for (InetAddress a : Collections.list(ni.getInetAddresses())) {
                        if (a instanceof Inet4Address && !a.isLoopbackAddress()) {
                            if (sb.length() > 0) sb.append(',');
                            sb.append(a.getHostAddress());
                        }
                    }
                }
            } catch (Exception e) { }
            return sb.toString();
        }
    }

    @Override
    public void onBackPressed() {
        if (web.canGoBack()) web.goBack(); else super.onBackPressed();
    }

    /** Fizyczne przyciski glosnosci w telefonie zmieniaja glosnosc na laptopie. */
    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (keyCode == KeyEvent.KEYCODE_VOLUME_UP || keyCode == KeyEvent.KEYCODE_VOLUME_DOWN) {
            String cmd = keyCode == KeyEvent.KEYCODE_VOLUME_UP ? "volup" : "voldown";
            web.evaluateJavascript("fetch('/api/cmd',{method:'POST',headers:{'Content-Type':'application/json'},"
                + "body:JSON.stringify({cmd:'" + cmd + "'})}).catch(function(){});"
                + "if(navigator.vibrate)navigator.vibrate(15)", null);
            return true;
        }
        return super.onKeyDown(keyCode, event);
    }

    @Override
    public boolean onKeyUp(int keyCode, KeyEvent event) {
        if (keyCode == KeyEvent.KEYCODE_VOLUME_UP || keyCode == KeyEvent.KEYCODE_VOLUME_DOWN) return true;
        return super.onKeyUp(keyCode, event);
    }
}

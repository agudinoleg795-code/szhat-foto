package ru.agudin.szhatfoto;

import android.os.Bundle;
import android.os.Environment;
import android.util.Base64;
import android.webkit.JavascriptInterface;
import android.webkit.WebView;
import android.widget.Toast;
import com.getcapacitor.BridgeActivity;
import com.yandex.mobile.ads.common.*;
import com.yandex.mobile.ads.interstitial.*;
import java.io.*;

public class MainActivity extends BridgeActivity {
    private static final String AD_ID = "R-M-20670175-1";
    private InterstitialAd mAd;
    private InterstitialAdLoader mLoader;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        YandexAds.initialize(this, () -> {});
        mLoader = new InterstitialAdLoader(this);
        loadAd();

        WebView wv = getBridge().getWebView();
        wv.addJavascriptInterface(new JSBridge(), "Android");
        wv.setDownloadListener((url, ua, cd, mime, len) -> {
            if (url != null && url.startsWith("blob:")) {
                wv.evaluateJavascript("(function(){var x=new XMLHttpRequest();x.open('GET','" + url + "',true);x.responseType='blob';x.onload=function(){var r=new FileReader();r.readAsDataURL(x.response);r.onloadend=function(){Android.saveFile(r.result,'" + mime + "');}};x.send();})();", null);
            }
        });
    }

    private void loadAd() {
        mLoader.loadAd(new AdRequest.Builder(AD_ID).build(), new InterstitialAdLoadListener() {
            @Override public void onAdLoaded(InterstitialAd ad) {
                mAd = ad;
                mAd.setAdEventListener(new InterstitialAdEventListener() {
                    @Override public void onAdShown() {}
                    @Override public void onAdFailedToShow(AdError e) { mAd = null; loadAd(); }
                    @Override public void onAdDismissed() { mAd = null; loadAd(); }
                    @Override public void onAdClicked() {}
                    @Override public void onAdImpression(ImpressionData d) {}
                });
            }
            @Override public void onAdFailedToLoad(AdRequestError e) { mAd = null; }
        });
    }

    public class JSBridge {
        @JavascriptInterface public void showInterstitial() {
            runOnUiThread(() -> { if (mAd != null) mAd.show(MainActivity.this); else loadAd(); });
        }
        @JavascriptInterface public void saveFile(String b64, String mime) {
            try {
                byte[] data = Base64.decode(b64.substring(b64.indexOf(",") + 1), Base64.DEFAULT);
                String name = "compressed_" + System.currentTimeMillis() + (mime != null && mime.contains("png") ? ".png" : ".jpg");
                File f = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), name);
                try (FileOutputStream fos = new FileOutputStream(f)) { fos.write(data); }
                runOnUiThread(() -> Toast.makeText(MainActivity.this, "Сохранено: " + name, Toast.LENGTH_LONG).show());
            } catch (Exception e) {
                runOnUiThread(() -> Toast.makeText(MainActivity.this, "Ошибка сохранения", Toast.LENGTH_SHORT).show());
            }
        }
    }
            }
            

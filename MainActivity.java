package ru.agudin.szhatfoto;

import android.os.Bundle;
import android.os.Environment;
import android.util.Base64;
import android.webkit.JavascriptInterface;
import android.webkit.WebView;
import android.widget.Toast;

import com.getcapacitor.BridgeActivity;
import com.yandex.mobile.ads.common.AdError;
import com.yandex.mobile.ads.common.AdRequestConfiguration;
import com.yandex.mobile.ads.common.AdRequestError;
import com.yandex.mobile.ads.common.ImpressionData;
import com.yandex.mobile.ads.common.MobileAds;
import com.yandex.mobile.ads.interstitial.InterstitialAd;
import com.yandex.mobile.ads.interstitial.InterstitialAdEventListener;
import com.yandex.mobile.ads.interstitial.InterstitialAdLoadListener;
import com.yandex.mobile.ads.interstitial.InterstitialAdLoader;

import java.io.File;
import java.io.FileOutputStream;

public class MainActivity extends BridgeActivity {
    private static final String AD_UNIT_ID = "R-M-20670175-1";
    private InterstitialAd interstitialAd = null;
    private InterstitialAdLoader interstitialAdLoader = null;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        MobileAds.initialize(this, () -> {});

        interstitialAdLoader = new InterstitialAdLoader(this);
        interstitialAdLoader.setAdLoadListener(new InterstitialAdLoadListener() {
            @Override
            public void onAdLoaded(InterstitialAd ad) {
                interstitialAd = ad;
                interstitialAd.setAdEventListener(new InterstitialAdEventListener() {
                    @Override
                    public void onAdShown() {}
                    @Override
                    public void onAdFailedToShow(AdError adError) {
                        interstitialAd = null;
                        loadInterstitial();
                    }
                    @Override
                    public void onAdDismissed() {
                        interstitialAd = null;
                        loadInterstitial();
                    }
                    @Override
                    public void onAdClicked() {}
                    @Override
                    public void onAdImpression(ImpressionData impressionData) {}
                });
            }

            @Override
            public void onAdFailedToLoad(AdRequestError adRequestError) {
                interstitialAd = null;
            }
        });

        loadInterstitial();

        WebView webView = getBridge().getWebView();
        webView.addJavascriptInterface(new WebAppInterface(), "Android");
        webView.setDownloadListener((url, userAgent, contentDisposition, mimetype, contentLength) -> {
            if (url != null && url.startsWith("blob:")) {
                webView.evaluateJavascript(
                    "(function(){var xhr=new XMLHttpRequest();xhr.open('GET','" + url + "',true);xhr.responseType='blob';xhr.onload=function(){var r=new FileReader();r.readAsDataURL(xhr.response);r.onloadend=function(){Android.saveBase64File(r.result,'" + mimetype + "');}};xhr.send();})();",
                    null
                );
            }
        });
    }

    private void loadInterstitial() {
        if (interstitialAdLoader != null) {
            AdRequestConfiguration config = new AdRequestConfiguration.Builder(AD_UNIT_ID).build();
            interstitialAdLoader.loadAd(config);
        }
    }

    public class WebAppInterface {
        @JavascriptInterface
        public void showInterstitial() {
            runOnUiThread(() -> {
                if (interstitialAd != null) {
                    interstitialAd.show(MainActivity.this);
                } else {
                    loadInterstitial();
                }
            });
        }

        @JavascriptInterface
        public void saveBase64File(String base64Data, String mimeType) {
            try {
                String pureBase64 = base64Data.substring(base64Data.indexOf(",") + 1);
                byte[] bytes = Base64.decode(pureBase64, Base64.DEFAULT);
                String ext = (mimeType != null && mimeType.contains("png")) ? "png" : "jpg";
                String fileName = "compressed_" + System.currentTimeMillis() + "." + ext;
                File dir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
                if (!dir.exists()) dir.mkdirs();
                File file = new File(dir, fileName);
                FileOutputStream fos = new FileOutputStream(file);
                fos.write(bytes);
                fos.close();
                runOnUiThread(() -> Toast.makeText(MainActivity.this, "Сохранено в Загрузки: " + fileName, Toast.LENGTH_LONG).show());
            } catch (Exception e) {
                runOnUiThread(() -> Toast.makeText(MainActivity.this, "Ошибка сохранения файла", Toast.LENGTH_SHORT).show());
            }
        }
    }
  }
          

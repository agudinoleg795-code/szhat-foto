    private void loadInterstitial() {
        if (interstitialAdLoader != null) {
            AdRequest request = new AdRequest.Builder(AD_UNIT_ID).build();
            interstitialAdLoader.loadAd(request, new InterstitialAdLoadListener() {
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

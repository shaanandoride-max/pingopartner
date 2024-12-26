package com.pingo.partner.ads;

import android.app.Activity;
import android.app.ProgressDialog;
import android.os.Handler;
import android.os.Looper;

import com.facebook.ads.RewardedVideoAd;
import com.google.android.gms.ads.interstitial.InterstitialAd;
import com.google.android.gms.ads.rewarded.RewardedAd;


public class AdCode {

    public static final String TAG = "adsDebugMode";
    public static InterstitialAd mInterstitialAd;

    public static RewardedAd rewardedAd;

    public static RewardedAd admob_rewarded;
    public static RewardedVideoAd fb_rewarded;
    public static int clicks = 1;
    public static String FACEBOOK = "facebook";
    public static String ADMOB = "admob";

    public static void showIntWithLoader(Activity activity, AdCallBack adCallBack) {

        AdsPref adsPref = new AdsPref(activity);

        if (adsPref.getAdStatus() && adsPref.isInterAd()) {

            try {
                if (AdCode.mInterstitialAd != null) {

                    ProgressDialog progressDialog = new ProgressDialog(activity);
                    progressDialog.setMessage("Ads Showing Please Wait...");
                    progressDialog.setCancelable(false);
                    progressDialog.setCanceledOnTouchOutside(false);
                    progressDialog.show();

                    new Handler(Looper.getMainLooper()).postDelayed(() -> {
                        progressDialog.dismiss();
                        showIntAds(activity, adCallBack);
                    }, 1000);

                } else {
                    adCallBack.notLoaded();
                }

            } catch (Exception e) {
                if (AdCode.mInterstitialAd != null) {
                    showIntAds(activity, adCallBack);
                } else {
                    adCallBack.notLoaded();
                }
            }
        } else {
            adCallBack.notLoaded();
        }
    }


    public static void showIntAds(Activity activity, AdCallBack adCallBack) {

        AdsPref adsPref = new AdsPref(activity);

        if (adsPref.getAdStatus() || adsPref.isInterAd()) {
            if (adsPref.getPrimaryAds().contains(ADMOB)) {
                Admob.showInt(activity, new AdCallBack() {
                    @Override
                    public void onDismiss() {
                        adCallBack.onDismiss();
                    }
                    @Override
                    public void notLoaded() {
                        /*Facebook.showInt(activity, new AdCallBack() {
                            @Override
                            public void onDismiss() {
                                adCallBack.onDismiss();
                            }

                            @Override
                            public void notLoaded() {
                                adCallBack.notLoaded();
                            }
                        }, true);*/
                    }
                }, true);
            }
        }
    }

}

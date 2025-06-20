package com.pingo.partner.ads;

import android.app.Activity;
import android.app.ProgressDialog;
import android.os.Handler;
import android.os.Looper;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.Display;
import android.view.View;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RatingBar;
import android.widget.RelativeLayout;
import android.widget.TextView;
import com.pingo.partner.R;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.facebook.ads.NativeAdLayout;
import com.google.android.gms.ads.AdError;
import com.google.android.gms.ads.AdListener;
import com.google.android.gms.ads.AdLoader;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.AdSize;
import com.google.android.gms.ads.AdView;
import com.google.android.gms.ads.FullScreenContentCallback;
import com.google.android.gms.ads.LoadAdError;
import com.google.android.gms.ads.MobileAds;
import com.google.android.gms.ads.OnUserEarnedRewardListener;
import com.google.android.gms.ads.interstitial.InterstitialAd;
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback;
import com.google.android.gms.ads.nativead.NativeAd;
import com.google.android.gms.ads.nativead.NativeAdOptions;
import com.google.android.gms.ads.nativead.NativeAdView;
import com.google.android.gms.ads.rewarded.RewardItem;
import com.google.android.gms.ads.rewarded.RewardedAd;
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback;
import com.pingo.partner.helper.Pref;
import com.pingo.partner.util.Constants;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Set;


public class Admob {


    public static InterstitialAd mInterstitialAd;

    public static Map<Integer, NativeAd> adCache = new HashMap<>();



    public static void setBanner(Activity context, LinearLayout bannerContainer) {

        if (Constants.ADMOB_BANNER_AD.length() > 10) {
            AdView mAdView = new AdView(context);
            AdSize adSize = getAdSize(context);
            mAdView.setAdSize(adSize);
            mAdView.setAdUnitId(Constants.ADMOB_BANNER_AD);
            AdRequest adRequest = new AdRequest.Builder().build();
            bannerContainer.addView(mAdView);
            mAdView.loadAd(adRequest);
        }
    }

    public static void setBanner(Activity context, LinearLayout bannerContainer, boolean isNotBackup) {

        AdsPref adsPref = new AdsPref(context);


        AdView mAdView = new AdView(context);
        AdSize adSize = getAdSize(context);
        mAdView.setAdSize(adSize);

        mAdView.setAdUnitId(adsPref.getAdmobBanner());

        AdRequest adRequest = new AdRequest.Builder().build();
        bannerContainer.addView(mAdView);
        mAdView.setAdListener(new AdListener() {
            @Override
            public void onAdFailedToLoad(@NonNull LoadAdError loadAdError) {
                super.onAdFailedToLoad(loadAdError);
                Log.d(AdCode.TAG, "onError: A " + loadAdError);
            }
        });
        mAdView.loadAd(adRequest);
    }

    public static void loadInterAds(Activity activity, boolean isNotBackup) {

        AdsPref adsPref = new AdsPref(activity);

        MobileAds.initialize(activity, initializationStatus -> {
        });
        AdRequest adRequest = new AdRequest.Builder().build();
        InterstitialAd.load(activity, adsPref.getAdmobInterstitial(), adRequest, new InterstitialAdLoadCallback() {
            @Override
            public void onAdLoaded(@NonNull InterstitialAd interstitialAd) {
                AdCode.mInterstitialAd = interstitialAd;
                Log.d(AdCode.TAG, "onAdLoaded: inter");
            }

            @Override
            public void onAdFailedToLoad(@NonNull LoadAdError loadAdError) {
                AdCode.mInterstitialAd = null;
                Log.d(AdCode.TAG, "on failed");
            }
        });
    }

    public static void loadRewardedAd(Activity activity, boolean isNotBackup) {

        AdsPref adsPref = new AdsPref(activity);

        AdRequest adRequest = new AdRequest.Builder().build();
        RewardedAd.load(activity, adsPref.getAdmobRewarded(), adRequest, new RewardedAdLoadCallback() {
            @Override
            public void onAdFailedToLoad(@NonNull LoadAdError loadAdError) {
                AdCode.rewardedAd = null;
            }

            @Override
            public void onAdLoaded(@NonNull RewardedAd ad) {
                AdCode.rewardedAd = ad;
            }
        });

    }

    public static AdSize getAdSize(Activity context) {
        Display display = context.getWindowManager().getDefaultDisplay();
        DisplayMetrics outMetrics = new DisplayMetrics();
        display.getMetrics(outMetrics);

        float widthPixels = outMetrics.widthPixels;
        float density = outMetrics.density;

        int adWidth = (int) (widthPixels / density);
        return AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(context, adWidth);

    }


    public static void showIntCounter(Activity activity, CallBack adCall) {

        if (Constants.FULL_AD_INTERVAL_CLICK > Constants.FULL_AD_INTERVAL) {

            Constants.FULL_AD_INTERVAL_CLICK = 1;

            showIntWithLoader(activity, adCall);

        } else {
            Constants.FULL_AD_INTERVAL_CLICK++;
            adCall.next();
        }
    }


    public static void loadInterstitialAd(Activity context) {

        String interstitial = Constants.ADMOB_INTERSTITIAL_AD;

        if (interstitial.length() > 5) {
            MobileAds.initialize(context, initializationStatus -> {
            });

            AdRequest adRequest = new AdRequest.Builder().build();
            InterstitialAd.load(context, interstitial, adRequest, new InterstitialAdLoadCallback() {
                @Override
                public void onAdLoaded(@NonNull InterstitialAd interstitialAd) {
                    Admob.mInterstitialAd = interstitialAd;
                }

                @Override
                public void onAdFailedToLoad(@NonNull LoadAdError loadAdError) {

                    Admob.mInterstitialAd = null;
                }
            });
        } else {

        }
    }

    public static void showIntWithLoader(Activity activity, CallBack callBack) {
        if (Admob.mInterstitialAd == null) {
            callBack.next();
            return;
        }

        ProgressDialog loader = new ProgressDialog(activity);
        loader.setTitle("Showing Ad....");
        loader.show();

        try {
            new Handler(Looper.getMainLooper()).postDelayed(() -> activity.runOnUiThread(() -> {
                loader.dismiss();
                showInt(activity, callBack);

            }), 500);
        } catch (Exception e) {
            loader.dismiss();
            showInt(activity, callBack);
        }
    }

    private static void showInt(Activity activity, CallBack callBack) {

        Admob.mInterstitialAd.show(activity);

        Admob.mInterstitialAd.setFullScreenContentCallback(new FullScreenContentCallback() {
            @Override
            public void onAdDismissedFullScreenContent() {
                super.onAdDismissedFullScreenContent();
                Admob.mInterstitialAd = null;
                Admob.loadInterstitialAd(activity);
                callBack.next();
            }

            @Override
            public void onAdFailedToShowFullScreenContent(@NonNull AdError adError) {
                super.onAdFailedToShowFullScreenContent(adError);
                callBack.next();
            }
        });
    }

    public static void showRewarded(Activity activity, AdCallBack adCall, boolean isReload) {
        if (AdCode.rewardedAd != null) {
            AdCode.rewardedAd.show(activity, new OnUserEarnedRewardListener() {
                @Override
                public void onUserEarnedReward(@NonNull RewardItem rewardItem) {
                    int rewardAmount = rewardItem.getAmount();
                    String rewardType = rewardItem.getType();
                }
            });
            AdCode.rewardedAd.setFullScreenContentCallback(new FullScreenContentCallback() {
                @Override
                public void onAdDismissedFullScreenContent() {
                    super.onAdDismissedFullScreenContent();
                    AdCode.rewardedAd = null;
                    if (isReload) {
                        Admob.loadRewardedAd(activity, true);
                    }
                    adCall.onDismiss();
                }

                @Override
                public void onAdFailedToShowFullScreenContent(@NonNull AdError adError) {
                    super.onAdFailedToShowFullScreenContent(adError);
                    AdCode.rewardedAd = null;
                    adCall.notLoaded();
                }
            });
        } else {
            adCall.notLoaded();
        }
    }

    public static void loadNativeAd(FrameLayout adLayout, RelativeLayout placeholder, NativeAdLayout fNative,
                                    Activity context, boolean isNotBackup, NativeCallBack nativeCallBack) {


        MobileAds.initialize(context, initializationStatus -> {
        });
        //admob
        AdLoader.Builder builder = new AdLoader.Builder(context, Pref.getPref(Pref.admob_native, context));
        builder.forNativeAd(unifiedNativeAd -> {

            NativeAdView adView = (NativeAdView) context.getLayoutInflater().inflate(R.layout.native_ads_item, null);
            Admob.setAdmobNative(unifiedNativeAd, adView);
            adLayout.removeAllViews();
            adLayout.addView(adView);

            ImageView removeadd = adView.findViewById(R.id.removeadd);
            removeadd.setOnClickListener(view -> nativeCallBack.onFailed());

        }).build();
        NativeAdOptions adOptions = new NativeAdOptions.Builder().build();
        builder.withNativeAdOptions(adOptions);
        AdLoader adLoader = builder.withAdListener(new AdListener() {
            @Override
            public void onAdLoaded() {
                super.onAdLoaded();
                adLayout.setVisibility(View.VISIBLE);
                placeholder.setVisibility(View.GONE);
                nativeCallBack.onLoaded();
            }

            @Override
            public void onAdFailedToLoad(@NonNull LoadAdError loadAdError) {
                super.onAdFailedToLoad(loadAdError);
                /*if (isNotBackup && adsPref.getBackupAds().equals(AdCode.FACEBOOK)) {
//                    Facebook.loadNativeAd(adLayout, placeholder, fNative, context, false,nativeCallBack);
                }*/
                nativeCallBack.onFailed();
            }
        }).build();
        adLoader.loadAd(new AdRequest.Builder().build());

    }


    // for adapter to remove ads from list if it is not loaded.
    public static void loadNativeAd(FrameLayout adLayout, RelativeLayout placeholder, Activity context,
                                    RecyclerView.Adapter adapter, int position, Set<Integer> invalidAdPositions) {
        Log.d("ADSSSSSSSSSSS", "loadNativeAd: Enter");

        if (AdsConstants.ADMOB_NATIVE_AD.length() < 10) {
            adLayout.setVisibility(View.GONE);
            placeholder.setVisibility(View.GONE);
            invalidAdPositions.add(position);
            adapter.notifyItemRemoved(position);
            return;
        }

        adLayout.setVisibility(View.GONE);
        placeholder.setVisibility(View.VISIBLE);

        AdLoader.Builder builder = new AdLoader.Builder(context, AdsConstants.ADMOB_NATIVE_AD);
        builder.forNativeAd(nativeAd -> {
            if (context.isDestroyed() || context.isFinishing()) {
                nativeAd.destroy();
                return;
            }

            NativeAdView adView = (NativeAdView) context.getLayoutInflater().inflate(R.layout.full_native_view, null);
            Admob.setAdmobNative(nativeAd, adView);

            adLayout.removeAllViews();
            adLayout.addView(adView);

            adLayout.setVisibility(View.VISIBLE);
            placeholder.setVisibility(View.GONE);
        });

        builder.withAdListener(new AdListener() {
            @Override
            public void onAdFailedToLoad(@NonNull LoadAdError error) {
                super.onAdFailedToLoad(error);
                Log.e("ADSSSSSSSSSSS", "Failed to load ad: " + error.getMessage());
                adLayout.setVisibility(View.GONE);
                placeholder.setVisibility(View.GONE);

                invalidAdPositions.add(position);
                adapter.notifyItemRemoved(position);
            }
        });

        builder.withNativeAdOptions(new NativeAdOptions.Builder().build());

        AdLoader adLoader = builder.build();
        adLoader.loadAd(new AdRequest.Builder().build());
    }


    public static void showInt(Activity context, AdCallBack adCallBack, boolean isReload) {
        if (AdCode.mInterstitialAd != null) {
            AdCode.mInterstitialAd.show(context);
            AdCode.mInterstitialAd.setFullScreenContentCallback(new FullScreenContentCallback() {
                @Override
                public void onAdDismissedFullScreenContent() {
                    super.onAdDismissedFullScreenContent();
                    AdCode.mInterstitialAd = null;
                    if (isReload) {
                        loadInterAds(context, false);
                    }
                    adCallBack.onDismiss();
                }

                @Override
                public void onAdFailedToShowFullScreenContent(@NonNull AdError adError) {
                    super.onAdFailedToShowFullScreenContent(adError);
                    AdCode.mInterstitialAd = null;
                    adCallBack.notLoaded();
                }
            });
        } else {
            adCallBack.notLoaded();
        }
    }


//    ==================== Native Adsa ===============


    public static class AdsHolder extends RecyclerView.ViewHolder {

        public FrameLayout adsLayout;
        public RelativeLayout noAdsLayout;

        public AdsHolder(@NonNull View itemView) {
            super(itemView);
            adsLayout = itemView.findViewById(R.id.native_frame);
            noAdsLayout = itemView.findViewById(R.id.rlNoadView);

        }
    }

    public static void setBannerRect(Activity context, LinearLayout container, boolean isNotBackup) {

        AdsPref adsPref = new AdsPref(context);

        AdView mAdView = new AdView(context);
        AdSize adSize = AdSize.MEDIUM_RECTANGLE;
        mAdView.setAdSize(adSize);

        mAdView.setAdUnitId(adsPref.getAdmobBanner());

        AdRequest adRequest = new AdRequest.Builder().build();
        container.addView(mAdView);
        mAdView.setAdListener(new AdListener() {
            @Override
            public void onAdFailedToLoad(@NonNull LoadAdError loadAdError) {
                super.onAdFailedToLoad(loadAdError);
            }
        });
        mAdView.loadAd(adRequest);
    }


    public static void loadNativeAd(FrameLayout adLayout, RelativeLayout placeholder, Activity context) {

        Log.d("ADSSSSSSSSSSS", "loadNativeAd: Enter");


        if (Constants.ADMOB_NATIVE_AD.length() < 10) {
            Log.d("ADSSSSSSSSSSS", "loadNativeAd: A");
            return;
        }

        if (adLayout.getVisibility() == View.VISIBLE || placeholder.getVisibility() == View.GONE) {
            Log.d("tag", "loadNativeAd: B");
            return;
        }

        adLayout.setVisibility(View.GONE);
        placeholder.setVisibility(View.VISIBLE);

        //admob
        AdLoader.Builder builder = new AdLoader.Builder(context, Constants.ADMOB_NATIVE_AD);
        builder.forNativeAd(unifiedNativeAd -> {
            NativeAdView adView = (NativeAdView) context.getLayoutInflater().inflate(R.layout.full_native_view, null);
            Admob.setAdmobNative(unifiedNativeAd, adView);
            adLayout.removeAllViews();
            adLayout.addView(adView);
            Log.d("ADSSSSSSSSSSS", "loadNativeAd: S ");
        }).build();
        NativeAdOptions adOptions = new NativeAdOptions.Builder().build();
        builder.withNativeAdOptions(adOptions);
        AdLoader adLoader = builder.withAdListener(new AdListener() {
            @Override
            public void onAdLoaded() {
                super.onAdLoaded();
                adLayout.setVisibility(View.VISIBLE);
                placeholder.setVisibility(View.GONE);
                Log.d("ADSSSSSSSSSSS", "loadNativeAd: Done ");
            }

            @Override
            public void onAdFailedToLoad(@NonNull LoadAdError loadAdError) {
                super.onAdFailedToLoad(loadAdError);
                Log.d("ADSSSSSSSSSSS", "loadNativeAd: F " + loadAdError);
            }
        }).build();

        adLoader.loadAd(new AdRequest.Builder().build());

    }


    public static void setAdmobNative(NativeAd nativeAd, NativeAdView adView) {

        adView.setMediaView(adView.findViewById(R.id.ad_media));
        adView.setHeadlineView(adView.findViewById(R.id.ad_headline));
        adView.setBodyView(adView.findViewById(R.id.ad_body));
        adView.setCallToActionView(adView.findViewById(R.id.ad_call_to_action));
        adView.setIconView(adView.findViewById(R.id.ad_icon));
        adView.setPriceView(adView.findViewById(R.id.ad_price));
        adView.setStarRatingView(adView.findViewById(R.id.ad_stars));
        adView.setStoreView(adView.findViewById(R.id.ad_store));
        adView.setAdvertiserView(adView.findViewById(R.id.ad_advertiser));


        ((TextView) Objects.requireNonNull(adView.getHeadlineView())).setText(nativeAd.getHeadline());
        Objects.requireNonNull(adView.getMediaView()).setMediaContent(Objects.requireNonNull(nativeAd.getMediaContent()));

        if (nativeAd.getBody() == null) {
            Objects.requireNonNull(adView.getBodyView()).setVisibility(View.GONE);

        } else {
            Objects.requireNonNull(adView.getBodyView()).setVisibility(View.VISIBLE);
            ((TextView) adView.getBodyView()).setText(nativeAd.getBody());
        }
        if (nativeAd.getCallToAction() == null) {
            Objects.requireNonNull(adView.getCallToActionView()).setVisibility(View.GONE);
        } else {
            Objects.requireNonNull(adView.getCallToActionView()).setVisibility(View.VISIBLE);
            ((Button) adView.getCallToActionView()).setText(nativeAd.getCallToAction());
        }
        if (nativeAd.getIcon() == null) {
            Objects.requireNonNull(adView.getIconView()).setVisibility(View.GONE);
        } else {
            ((ImageView) Objects.requireNonNull(adView.getIconView())).setImageDrawable(nativeAd.getIcon().getDrawable());
            adView.getIconView().setVisibility(View.VISIBLE);
        }

        if (nativeAd.getPrice() == null) {
            Objects.requireNonNull(adView.getPriceView()).setVisibility(View.GONE);

        } else {
            Objects.requireNonNull(adView.getPriceView()).setVisibility(View.VISIBLE);
            ((TextView) adView.getPriceView()).setText(nativeAd.getPrice());
        }
        if (nativeAd.getStore() == null) {
            Objects.requireNonNull(adView.getStoreView()).setVisibility(View.GONE);
        } else {
            Objects.requireNonNull(adView.getStoreView()).setVisibility(View.VISIBLE);
            ((TextView) adView.getStoreView()).setText(nativeAd.getStore());
        }
        if (nativeAd.getStarRating() == null) {
            Objects.requireNonNull(adView.getStarRatingView()).setVisibility(View.GONE);
        } else {
            ((RatingBar) Objects.requireNonNull(adView.getStarRatingView())).setRating(nativeAd.getStarRating().floatValue());
            adView.getStarRatingView().setVisibility(View.VISIBLE);
        }

        if (nativeAd.getAdvertiser() != null && nativeAd.getAdvertiser().trim().length() > 0) {
            ((TextView) Objects.requireNonNull(adView.getAdvertiserView())).setText(nativeAd.getAdvertiser());
            adView.getAdvertiserView().setVisibility(View.VISIBLE);
        } else {
            Objects.requireNonNull(adView.getAdvertiserView()).setVisibility(View.GONE);
        }


        adView.setNativeAd(nativeAd);
    }

}

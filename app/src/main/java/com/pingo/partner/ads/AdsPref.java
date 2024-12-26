package com.pingo.partner.ads;

import android.content.Context;
import android.content.SharedPreferences;

public class AdsPref {

    Context context;
    SharedPreferences sharedPreferences;
    SharedPreferences.Editor editor;

    public AdsPref(Context context) {
        this.context = context;
        sharedPreferences = context.getSharedPreferences("ads_setting", Context.MODE_PRIVATE);
        editor = sharedPreferences.edit();
    }

    public static String ads_status = "ads_status", interstitial_click = "interstitial_click", native_after = "native_after",
            ads_primary = "ads_primary", ads_backup = "ads_backup", admob_ads_id = "admob_ads_id", facebook_ads_id = "facebook_ads_id",
            admob_banner = "admob_banner", admob_interstitial = "admob_interstitial", admob_rewarded = "admob_rewarded", admob_native = "admob_native", admob_open = "admob_open",

    facebook_banner = "facebook_banner", facebook_interstitial = "facebook_interstitial", facebook_rewarded = "facebook_rewarded", facebook_native = "facebook_native";

    public static String banner_extra = "banner_extra", banner_home = "banner_home", banner_details = "banner_details", banner_category = "banner_category", inter_extra = "inter_extra",
            inter_wallpaper = "inter_wallpaper", inter_share = "inter_share", inter_download = "inter_download", inter_favourite = "inter_favourite";

    public void saveAds(boolean ads_status, int interstitial_click, int native_after,

                        String ads_primary, String ads_backup,

                        String admob_ads_id, String facebook_ads_id,

                        String admob_banner, String admob_interstitial, String admob_rewarded, String admob_native, String admob_open,

                        String facebook_banner, String facebook_interstitial, String facebook_rewarded, String facebook_native) {

        editor.putBoolean(AdsPref.ads_status, ads_status);
        editor.putInt(AdsPref.interstitial_click, interstitial_click);
        editor.putInt(AdsPref.native_after, native_after);

        editor.putString(AdsPref.ads_primary, ads_primary);
        editor.putString(AdsPref.ads_backup, ads_backup);

        editor.putString(AdsPref.admob_ads_id, admob_ads_id);
        editor.putString(AdsPref.facebook_ads_id, facebook_ads_id);

        editor.putString(AdsPref.admob_banner, admob_banner);
        editor.putString(AdsPref.admob_interstitial, admob_interstitial);
        editor.putString(AdsPref.admob_rewarded, admob_rewarded);
        editor.putString(AdsPref.admob_native, admob_native);
        editor.putString(AdsPref.admob_open, admob_open);

        editor.putString(AdsPref.facebook_banner, facebook_banner);
        editor.putString(AdsPref.facebook_interstitial, facebook_interstitial);
        editor.putString(AdsPref.facebook_rewarded, facebook_rewarded);
        editor.putString(AdsPref.facebook_native, facebook_native);

        editor.apply();
    }

    public void setBannerAdData(boolean ads_status, String admob_banner){
        editor.putBoolean(AdsPref.ads_status, ads_status);
        editor.putString(AdsPref.admob_banner, admob_banner);
        editor.putString(AdsPref.ads_primary, "admob");
        editor.apply();
    }

    public void saveAdsStatus(boolean banner_extra, boolean banner_home, boolean banner_details, boolean banner_category, boolean inter_extra, boolean inter_wallpaper, boolean inter_share, boolean inter_download, boolean inter_favourite) {
        editor.putBoolean(AdsPref.banner_extra, banner_extra);
        editor.putBoolean(AdsPref.banner_home, banner_home);
        editor.putBoolean(AdsPref.banner_details, banner_details);
        editor.putBoolean(AdsPref.banner_category, banner_category);
        editor.putBoolean(AdsPref.inter_extra, inter_extra);
        editor.putBoolean(AdsPref.inter_wallpaper, inter_wallpaper);
        editor.putBoolean(AdsPref.inter_share, inter_share);
        editor.putBoolean(AdsPref.inter_download, inter_download);
        editor.putBoolean(AdsPref.inter_favourite, inter_favourite);
        editor.apply();
    }

    public boolean getBanner_extra() {
        return sharedPreferences.getBoolean(AdsPref.banner_extra, false);
    }

    public boolean getBanner_home() {
        return sharedPreferences.getBoolean(AdsPref.banner_home, false);
    }

    public boolean getBanner_details() {
        return sharedPreferences.getBoolean(AdsPref.banner_details, false);
    }

    public boolean getBanner_category() {
        return sharedPreferences.getBoolean(AdsPref.banner_category, false);
    }

    public boolean getInter_extra() {
        return sharedPreferences.getBoolean(AdsPref.inter_extra, false);
    }

    public boolean getInter_wallpaper() {
        return sharedPreferences.getBoolean(AdsPref.inter_wallpaper, false);
    }

    public boolean getInter_share() {
        return sharedPreferences.getBoolean(AdsPref.inter_share, false);
    }

    public boolean getInter_download() {
        return sharedPreferences.getBoolean(AdsPref.inter_download, false);
    }

    public boolean getInter_favourite() {
        return sharedPreferences.getBoolean(AdsPref.inter_favourite, false);
    }

    public boolean getAdStatus() {
        return sharedPreferences.getBoolean(AdsPref.ads_status, true);
    }

    public String getPrimaryAds() {
        return sharedPreferences.getString(AdsPref.ads_primary, "0");
    }

    public String getBackupAds() {
        return sharedPreferences.getString(AdsPref.ads_backup, "0");
    }

    public String getAdmobBanner() {
        return sharedPreferences.getString(AdsPref.admob_banner, "0");
    }

    public String getAdmobInterstitial() {
        return sharedPreferences.getString(AdsPref.admob_interstitial, "0");
    }

    public String getAdmobRewarded() {
        return sharedPreferences.getString(AdsPref.admob_rewarded, "0");
    }

    public String getAdmobNative() {
        return sharedPreferences.getString(AdsPref.admob_native, "0");
    }

    public String getAdmobOpen() {
        return sharedPreferences.getString(admob_open, "0");
    }


    public String getFacebookBanner() {
        return sharedPreferences.getString(facebook_banner, "0");
    }

    public String getFacebookInterstitial() {
        return sharedPreferences.getString(AdsPref.facebook_interstitial, "0");
    }

    public String getFacebookRewarded() {
        return sharedPreferences.getString(AdsPref.facebook_rewarded, "0");
    }

    public String getFacebookNative() {
        return sharedPreferences.getString(AdsPref.facebook_native, "0");
    }


    public int getNativeAfter() {
        if (sharedPreferences.getInt(AdsPref.native_after, 6) < 3) {
            return 6;
        } else {
            return sharedPreferences.getInt(AdsPref.native_after, 6);
        }
    }

    public int getInterstitialCounter() {
        return sharedPreferences.getInt(AdsPref.interstitial_click, 5);
    }


    //ads status
    public boolean isBannerAd() {
        AdsPref adsPref = new AdsPref(context);
        return adsPref.getAdmobBanner().length() > 4 || adsPref.getFacebookBanner().length() > 4;
    }

    public boolean isInterAd() {
        AdsPref adsPref = new AdsPref(context);
        return adsPref.getAdmobInterstitial().length() > 4 || adsPref.getFacebookInterstitial().length() > 4;
    }

    public boolean isRewardedAd() {
        AdsPref adsPref = new AdsPref(context);
        return adsPref.getAdmobRewarded().length() > 4 || adsPref.getFacebookRewarded().length() > 4;
    }

    public boolean isNativeAd() {
        AdsPref adsPref = new AdsPref(context);
        return adsPref.getAdmobNative().length() > 4 || adsPref.getFacebookNative().length() > 4;
    }

}

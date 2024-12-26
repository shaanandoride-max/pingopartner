package com.pingo.partner.ads;

import android.content.Context;

import com.pingo.partner.helper.Pref;


public class AdsHelper {


    public static boolean getIsAds(Context activity) {
        return true;
    }

    public static String getOpenId(Context activity) {
        return Pref.getPref(Pref.admob_open, activity);
    }
}

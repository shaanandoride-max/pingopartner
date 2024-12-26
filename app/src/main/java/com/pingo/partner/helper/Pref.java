package com.pingo.partner.helper;

import static android.content.Context.MODE_PRIVATE;

import android.content.Context;
import android.content.SharedPreferences;

public class Pref {

    public static String admob_banner = "admob_banner";
    public static String admob_inter = "admob_inter";
    public static String admob_native = "admob_native";
    public static String admob_open = "admob_open";

    public static void setPref(String data, String type, Context activity) {
        SharedPreferences.Editor editor = activity.getSharedPreferences(type, MODE_PRIVATE).edit();
        editor.putString(type, data);
        editor.apply();
    }

    public static String getPref(String type, Context activity) {
        SharedPreferences prefs = activity.getSharedPreferences(type, MODE_PRIVATE);
        return prefs.getString(type, "");
    }
}

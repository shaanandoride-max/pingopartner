package com.pingo.partner;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.os.StrictMode;
import android.text.Html;
import android.util.Log;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatDelegate;
import androidx.multidex.MultiDex;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.onesignal.OSInAppMessage;
import com.onesignal.OSInAppMessageLifecycleHandler;
import com.onesignal.OSNotification;
import com.onesignal.OneSignal;
import com.pingo.partner.activity.CityActivity;
import com.pingo.partner.ads.OpenAds;
import com.pingo.partner.helper.Constant;
import com.pingo.partner.helper.Session;
import com.pingo.partner.model.Slider;
import com.pingo.partner.util.AppSignatureHelper;
import com.pingo.partner.util.BaseUrl;
import com.pingo.partner.util.Constants;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class App extends OpenAds {

    public static final String TAG = App.class.getSimpleName();

    private RequestQueue mRequestQueue;

    private static App mInstance;

    @Override
    protected void attachBaseContext(Context context) {
        super.attachBaseContext(context);
        MultiDex.install(this);
    }

    @Override
    public void onCreate() {
        super.onCreate();
        mInstance = this;
        if (Constant.getBoolean(this, Session.NOTIFICATION_STATUS)) {
            fetchOneSignalAppId();
        }
        AppCompatDelegate.setCompatVectorFromResourcesEnabled(true);
        /*OneSignal.setAppId("2125d848-dfcb-421a-a12d-7d67a39f12b8");
        OneSignal.initWithContext(this);*/
//        OneSignal.startInit(this)
//                .inFocusDisplaying(OneSignal.OSInFocusDisplayOption.Notification)
//                .setNotificationReceivedHandler(new ExampleNotificationReceivedHandler())
//                .setNotificationOpenedHandler(new ExampleNotificationOpenedHandler(this))
//                .unsubscribeWhenNotificationsAreDisabled(true)
//                .init();
//        OneSignal.enableSound(Constant.getString(getApplicationContext(), Session.NOTIFICATION_SOUND).equalsIgnoreCase("") || Constant.getString(getApplicationContext(), Session.NOTIFICATION_SOUND).equalsIgnoreCase("on"));

        AppSignatureHelper appSignatureHelper = new AppSignatureHelper(this);
        List<String> text = appSignatureHelper.getAppSignatures();
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("Hash", text.get(0));
        clipboard.setPrimaryClip(clip);

        StrictMode.VmPolicy.Builder builder = new StrictMode.VmPolicy.Builder();
        StrictMode.setVmPolicy(builder.build());
    }


//    class ExampleNotificationReceivedHandler implements OneSignal.NotificationReceivedHandler {
//
//        @Override
//        public void notificationReceived(OSNotification notification) {
//            AudioManager am = (AudioManager) getSystemService(Context.AUDIO_SERVICE);
//            switch (am.getRingerMode()) {
//                case AudioManager.RINGER_MODE_SILENT:
//                    //Log.i("MyApp", "Silent mode");
//                    break;
//                case AudioManager.RINGER_MODE_VIBRATE:
//                    // Log.i("MyApp", "Vibrate mode");
//                    break;
//                case AudioManager.RINGER_MODE_NORMAL:
//                    final MediaPlayer mediaPlayer = MediaPlayer.create(App.this, R.raw.alarm);
//                    mediaPlayer.start();
//                    mediaPlayer.setOnCompletionListener(mp -> mediaPlayer.stop());
//                    break;
//            }
//
//        }
//    }

    public RequestQueue getRequestQueue() {
        if (mRequestQueue == null) {
            mRequestQueue = Volley.newRequestQueue(getApplicationContext());
        }

        return mRequestQueue;
    }

    public static void addMarkers(int currentPage, ArrayList<Slider> imglist, LinearLayout mMarkersLayout, Activity activity) {

        if (activity != null) {
            TextView[] markers = new TextView[imglist.size()];

            mMarkersLayout.removeAllViews();

            for (int i = 0; i < markers.length; i++) {
                markers[i] = new TextView(activity);
                markers[i].setText(Html.fromHtml("&#8226;"));
                markers[i].setTextSize(35);
                markers[i].setTextColor(activity.getResources().getColor(R.color.white));
                mMarkersLayout.addView(markers[i]);
            }
            if (markers.length > 0)
                markers[currentPage].setTextColor(activity.getResources().getColor(R.color.colorPrimary));
        }
    }

    private void setUpOneSignal(String oneSignalID) {

        OSInAppMessageLifecycleHandler handler = new OSInAppMessageLifecycleHandler() {
            @Override
            public void onWillDisplayInAppMessage(OSInAppMessage message) {
                OneSignal.onesignalLog(OneSignal.LOG_LEVEL.VERBOSE, "MainApplication onWillDisplayInAppMessage");
            }

            @Override
            public void onDidDisplayInAppMessage(OSInAppMessage message) {
                OneSignal.onesignalLog(OneSignal.LOG_LEVEL.VERBOSE, "MainApplication onDidDisplayInAppMessage");
            }

            @Override
            public void onWillDismissInAppMessage(OSInAppMessage message) {
                OneSignal.onesignalLog(OneSignal.LOG_LEVEL.VERBOSE, "MainApplication onWillDismissInAppMessage");
            }

            @Override
            public void onDidDismissInAppMessage(OSInAppMessage message) {
                OneSignal.onesignalLog(OneSignal.LOG_LEVEL.VERBOSE, "MainApplication onDidDismissInAppMessage");
            }
        };

        OneSignal.setInAppMessageLifecycleHandler(handler);

        OneSignal.setLogLevel(OneSignal.LOG_LEVEL.VERBOSE, OneSignal.LOG_LEVEL.NONE);

        Log.d("oneSignalID", oneSignalID);

        OneSignal.setAppId(oneSignalID);
        OneSignal.initWithContext(this);

        OneSignal.setNotificationOpenedHandler(result ->
                OneSignal.onesignalLog(OneSignal.LOG_LEVEL.VERBOSE, "OSNotificationOpenedResult result: " + result.toString()));

        OneSignal.setNotificationWillShowInForegroundHandler(notificationReceivedEvent -> {
            OneSignal.onesignalLog(OneSignal.LOG_LEVEL.VERBOSE, "NotificationWillShowInForegroundHandler fired!" +
                    " with notification event: " + notificationReceivedEvent.toString());

            OSNotification notification = notificationReceivedEvent.getNotification();
            notification.getAdditionalData();

            notificationReceivedEvent.complete(notification);
        });

        OneSignal.unsubscribeWhenNotificationsAreDisabled(true);
        OneSignal.pauseInAppMessages(true);
        OneSignal.setLocationShared(false);
    }

    private void fetchOneSignalAppId() {
        StringRequest stringRequest = new StringRequest(Request.Method.POST, BaseUrl.oneSignalId,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        try {
                            JSONObject jsonObject = new JSONObject(response);
                            if (jsonObject.getBoolean("status")) {
                                String oneSignalAppId = jsonObject.getString("msg");
                                Log.d("oneSignalAppId", oneSignalAppId);
                                setUpOneSignal(oneSignalAppId);
                            } else {
                                Log.e(TAG, "Failed to fetch OneSignal App ID: Status is false");
                            }
                        } catch (JSONException e) {
//                            throw new RuntimeException(e);
                            Log.e(TAG, "Failed to fetch OneSignal App ID: API problem");
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        Log.e(TAG, "Error fetching OneSignal App ID: " + error.getMessage());
                    }
                }) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("get_onesignal_id", "true");
                return params;
            }
        };

        getRequestQueue().add(stringRequest);
    }

}

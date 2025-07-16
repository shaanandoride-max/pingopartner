package com.pingo.partner;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.res.Configuration;
import android.os.Bundle;
import android.os.StrictMode;
import android.text.TextUtils;
import android.util.Log;

import androidx.appcompat.app.AppCompatDelegate;
import androidx.multidex.MultiDex;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.NoConnectionError;
import com.android.volley.ParseError;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.ServerError;
import com.android.volley.TimeoutError;
import com.android.volley.VolleyError;
import com.android.volley.VolleyLog;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.google.android.gms.ads.MobileAds;
import com.google.android.gms.ads.initialization.InitializationStatus;
import com.google.android.gms.ads.initialization.OnInitializationCompleteListener;
import com.onesignal.OSInAppMessage;
import com.onesignal.OSInAppMessageLifecycleHandler;
import com.onesignal.OSNotification;
import com.onesignal.OneSignal;
import com.pingo.partner.activity.MainActivity;
import com.pingo.partner.ads.AdsConstants;
import com.pingo.partner.ads.OpenAds;
import com.pingo.partner.helper.Constant;
import com.pingo.partner.helper.Pref;
import com.pingo.partner.helper.Session;
import com.pingo.partner.util.AppSignatureHelper;
import com.pingo.partner.util.BaseUrl;
import com.pingo.partner.util.Constants;
import com.pingo.partner.util.CustomVolleyJsonRequest;
import com.pingo.partner.util.LocaleManager;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MultiLanguageApp extends OpenAds {

    public static final String TAG = "MultiLanguageAppData";

    private RequestQueue mRequestQueue;

    private static MultiLanguageApp mInstance;

    public static Activity razorpayActivity;

    public static synchronized MultiLanguageApp getInstance() {
        return mInstance;
    }

    @Override
    protected void attachBaseContext(Context base) {
        super.attachBaseContext(LocaleManager.setLocale(base));
        MultiDex.install(this);
    }

    @Override
    public void onCreate() {
        super.onCreate();
        mInstance = this;
        fetchOneSignalAppId();
        AppCompatDelegate.setCompatVectorFromResourcesEnabled(true);
        // Fetch the AdMob App ID dynamically (for example, from SharedPreferences, API, etc.)

        adsSettingData();


//        OneSignal.initWithContext(this);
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

        registerActivityLifecycleCallbacks(new ActivityLifecycleCallbacks() {
            @Override
            public void onActivityCreated(Activity activity, Bundle bundle) {
                if (activity.getClass().getName().contains("com.razorpay.CheckoutActivity")) {
                    razorpayActivity = activity;
                }
            }

            @Override
            public void onActivityStarted(Activity activity) {
            }

            @Override
            public void onActivityResumed(Activity activity) {
            }

            @Override
            public void onActivityPaused(Activity activity) {
            }

            @Override
            public void onActivityStopped(Activity activity) {
            }

            @Override
            public void onActivitySaveInstanceState(Activity activity, Bundle outState) {
            }

            @Override
            public void onActivityDestroyed(Activity activity) {
                if (activity == razorpayActivity) {
                    razorpayActivity = null;
                }
            }
        });
    }

    @Override
    public void onConfigurationChanged(Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        LocaleManager.setLocale(this);
    }

//    class ExampleNotificationReceivedHandler implements OneSignal.NotificationReceivedHandler {
//
//        @Override
//        public void notificationReceived(OSNotification notification) {
//            Log.e("TAG", "notificationReceived: " + notification.payload);
//            AudioManager am = (AudioManager) getSystemService(Context.AUDIO_SERVICE);
//
//            if (am.getRingerMode() == AudioManager.RINGER_MODE_NORMAL)
//                if (Constant.getString(getApplicationContext(), Session.NOTIFICATION_SOUND).equalsIgnoreCase("") || Constant.getString(getApplicationContext(), Session.NOTIFICATION_SOUND).equalsIgnoreCase("on")) {
//                    final MediaPlayer mediaPlayer = MediaPlayer.create(MultiLanguageApp.this, R.raw.alarm);
//                    mediaPlayer.start();
//                    mediaPlayer.setOnCompletionListener(mp -> mediaPlayer.stop());
//                }
//        }
//    }

    public RequestQueue getRequestQueue() {
        if (mRequestQueue == null) {
            mRequestQueue = Volley.newRequestQueue(getApplicationContext());
        }

        return mRequestQueue;
    }

    public <T> void addToRequestQueue(Request<T> req, String tag) {
        req.setTag(TextUtils.isEmpty(tag) ? TAG : tag);
        getRequestQueue().add(req);
    }

    public <T> void addToRequestQueue(Request<T> req) {
        req.setTag(TAG);
        getRequestQueue().add(req);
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

        /*OneSignal.setNotificationOpenedHandler(result -> {
            // Log notification result for debugging
            OneSignal.onesignalLog(OneSignal.LOG_LEVEL.VERBOSE, "Notification clicked: " + result.toString());

            // Extract notification title from the result
            String notificationTitle = result.getNotification().getTitle();
            Log.d("NotificationTitle", notificationTitle);

            // Create an intent to launch MainActivity or specific activities based on the title
            Intent intent = new Intent(getApplicationContext(), MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT | Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);

            // Add logic to handle different notification titles
            if (notificationTitle.toLowerCase().contains("new")) {
                intent.putExtra("redirect_to", "new_booking");
            } else if (notificationTitle.toLowerCase().contains("accept")) {
                intent.putExtra("redirect_to", "accepted_booking");
            } else if (notificationTitle.toLowerCase().contains("message")) {
                intent.putExtra("redirect_to", "messages");
            } else {
                intent.putExtra("redirect_to", "default");
            }

            // Start MainActivity
            startActivity(intent);
        });*/

        OneSignal.setNotificationOpenedHandler(result -> {

            // Extract data from the notification result
            /*OSNotification notification = result.getNotification();
            notification.getAdditionalData();*/

            String bookingId = "", notificationType = "", receiverId = "",
                    receiverName = "", near_by = "", serviceType = "", serviceTitle = "", slug = "";
            try {
                notificationType = result.getNotification().getAdditionalData().getString("type");
                Log.d(TAG, "OneSignalNotification notificationType: " + notificationType +
                        "  condition: "+!notificationType.equalsIgnoreCase("notification"));
                if (!notificationType.equalsIgnoreCase("notification")) {
                    bookingId = result.getNotification().getAdditionalData().getString("booking_id");
                    Log.d(TAG, "bookingId: " + bookingId);
                    if (notificationType.equalsIgnoreCase("chat")) {
                        receiverId = result.getNotification().getAdditionalData().getString("reciver_id");
                        receiverName = result.getNotification().getAdditionalData().getString("reciver_name");
                    }
                } else {
                    near_by = result.getNotification().getAdditionalData().getString("near_by");
                    serviceType = result.getNotification().getAdditionalData().getString("service");
                    serviceTitle = result.getNotification().getAdditionalData().getString("service_type_title");
                    slug = result.getNotification().getAdditionalData().getString("slug");

                    Log.d(TAG, "OneSignalNotification near_by: " + near_by);
                    Log.d(TAG, "OneSignalNotification serviceType: " + serviceType);
                    Log.d(TAG, "OneSignalNotification serviceTitle: " + serviceTitle);
                    Log.d(TAG, "OneSignalNotification slug: " + slug);
                }
            } catch (JSONException e) {
//                throw new RuntimeException(e);
            }



          /*  // Log notification details explicitly
            if (additionalData != null) {
                Log.d("OneSignalNotification", "Notification additional data: " + additionalData.toString());
            } else {
                Log.d("OneSignalNotification", "No additional data in notification.");
            }*/


            // Log notification result for debugging
            Log.d(TAG, "OneSignalNotification notification Data:- " + result.toString());
//            Log.d("OneSignalNotification", "type:- "+notificationType+" booking_id:- "+bookingId+" reciver_id:- "+receiverId+" reciver_name:- "+receiverName);


            // Create an intent to launch MainActivity
            Intent intent = new Intent(getApplicationContext(), MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT | Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);

            Constant.setString(this, Session.NOTIFICATION_TYPE, notificationType);
            // Pass data to indicate that the notification fragment should be opened
            if (notificationType.equalsIgnoreCase("leads") ||
                    notificationType.equalsIgnoreCase("bookings")) {
                if (notificationType.equalsIgnoreCase("leads")) {
                    intent.putExtra("open_notification", "leads");
                }
                if (notificationType.equalsIgnoreCase("bookings")) {
                    intent.putExtra("open_notification", "bookings");
                }
                intent.putExtra("bookingId", bookingId);
            } else if (notificationType.equalsIgnoreCase("chat")) {
                intent.putExtra("open_notification", "chat");
                intent.putExtra("receiverId", receiverId);
                intent.putExtra("bookingId", bookingId);
                intent.putExtra("userName", receiverName);
            } else {
                intent.putExtra("open_notification", "Notification");
                intent.putExtra("near_by", near_by);
                intent.putExtra("serviceType", serviceType);
                intent.putExtra("serviceTitle", serviceTitle);
                intent.putExtra("slug", slug);
            }

            // Start MainActivity
            getApplicationContext().startActivity(intent);
        });

        /*OneSignal.setNotificationOpenedHandler(result ->
                OneSignal.onesignalLog(OneSignal.LOG_LEVEL.VERBOSE, "OSNotificationOpenedResult result: " + result.toString()));

        OneSignal.setNotificationWillShowInForegroundHandler(notificationReceivedEvent -> {
            OneSignal.onesignalLog(OneSignal.LOG_LEVEL.VERBOSE, "NotificationWillShowInForegroundHandler fired!" +
                    " with notification event: " + notificationReceivedEvent.toString());

            OSNotification notification = notificationReceivedEvent.getNotification();
            JSONObject data = notification.getAdditionalData();

            notificationReceivedEvent.complete(notification);
        });*/

        /*OneSignal.unsubscribeWhenNotificationsAreDisabled(true);
        OneSignal.pauseInAppMessages(true);
        OneSignal.setLocationShared(false);*/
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
                                Log.d(TAG, "oneSignalAppId: " + oneSignalAppId);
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

    private void adsSettingData() {
        String tag_json_obj = "json_login_req";
        Map<String, String> params = new HashMap<String, String>();

        params.put("get_mob", "anything");
        Log.e(TAG, "adsSettingData params: " + params);

        CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.POST,
                BaseUrl.AdsSettings, params, response -> {
            Log.d(TAG, "adsSettingData response: " + response.toString());

            try {
                boolean status = response.getBoolean("status");
                JSONObject data = response.getJSONObject("msg");
                if (status) {
                    if (data != null) {
                        // test ids
                        if (data.getString("status").equalsIgnoreCase("1")) {
                            AdsConstants.SHOW_ADMOB = "1";
//                            Constants.ADMOB_OPEN_AD = data.getString("google_open_id");


                            Constants.ADMOB_BANNER_AD = data.getString("google_banner_id");
                            Constants.ADMOB_INTERSTITIAL_AD = data.getString("google_interstitial_id");
                            Constants.ADMOB_NATIVE_AD = data.getString("google_native_unit_id");
                            Constants.ADMOB_OPEN_AD = data.getString("google_open_id");

                           /* // test keys or ides
                            Constants.ADMOB_BANNER_AD = "ca-app-pub-3940256099942544/6300978111";
                            Constants.ADMOB_INTERSTITIAL_AD = "ca-app-pub-3940256099942544/1033173712";
                            Constants.ADMOB_NATIVE_AD = "ca-app-pub-3940256099942544/2247696110";
                            Constants.ADMOB_OPEN_AD = "ca-app-pub-1368442877934651/6653289908";*/

                            Constant.setString(this, Session.APP_START_STATUS, data.getString("app_start_status"));
                            Constant.setString(this, Session.LEAD_CALL_CHAT_ADS_STATUS, data.getString("lead_status"));
                            Constant.setString(this, Session.LEAD_NATIVE_ADS_STATUS, data.getString("lead_native_status"));
                            Constant.setString(this, Session.BOOKING_ADS_STATUS, data.getString("booking_status"));
                            Constant.setString(this, Session.MEMBERSHIP_ADS_STATUS, data.getString("membership_status"));
                            Constant.setString(this, Session.WALLET_ADS_STATUS, data.getString("wallet_status"));
                            Constant.setString(this, Session.INVOICE_ADS_STATUS, data.getString("invoice_status"));

                        }

                        Pref.setPref(Constants.ADMOB_BANNER_AD, Pref.admob_banner, this);
                        Pref.setPref(Constants.ADMOB_INTERSTITIAL_AD, Pref.admob_inter, this);
                        Pref.setPref(Constants.ADMOB_NATIVE_AD, Pref.admob_native, this);
                        Pref.setPref(Constants.ADMOB_OPEN_AD, Pref.admob_open, this);

                        Log.d(TAG, "addSettingDataInvoice google_open_id: " + data.getString("google_open_id"));
                        Log.d(TAG, "addSettingDataInvoice google_app_id: " + data.getString("google_app_id"));

                        String dynamicAdmobAppId = data.getString("google_app_id");

                        if (!dynamicAdmobAppId.isEmpty()) {
                            // Use the dynamic app ID
                            Bundle extras = new Bundle();
                            extras.putString("com.google.android.gms.ads.APPLICATION_ID", dynamicAdmobAppId);

                            MobileAds.initialize(this, new OnInitializationCompleteListener() {
                                @Override
                                public void onInitializationComplete(InitializationStatus initializationStatus) {
                                    // Ready to load ads
                                    Log.d("addSettingDataInvoice", "AdMob SDK initialized with dynamic App ID.");
                                }
                            });
                        } else {
                            Log.e("addSettingDataInvoice", "Failed to initialize: App ID is empty.");
                        }

                    } else {
                        Log.e("TAG", "onResponse: Error - Data is null");
                    }
                }
            } catch (JSONException e) {
                e.printStackTrace();
            }
        }, error -> {
            error.printStackTrace();
            VolleyLog.d(TAG, "Error: " + error.getMessage());
            VolleyLog.d(TAG, "Error: " + error.getLocalizedMessage());
        });
        jsonObjReq.setRetryPolicy(new DefaultRetryPolicy(
                1000 * 20,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));

        // Adding request to request queue
        MultiLanguageApp.getInstance().addToRequestQueue(jsonObjReq, tag_json_obj);
    }

}

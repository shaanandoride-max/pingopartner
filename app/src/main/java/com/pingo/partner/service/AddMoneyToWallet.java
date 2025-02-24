package com.pingo.partner.service;

import android.app.Service;
import android.content.Intent;
import android.os.IBinder;
import android.util.Log;

import androidx.annotation.Nullable;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.NoConnectionError;
import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.TimeoutError;
import com.android.volley.VolleyError;
import com.android.volley.VolleyLog;
import com.pingo.partner.helper.Constant;
import com.pingo.partner.helper.Session;
import com.pingo.partner.util.BaseUrl;
import com.pingo.partner.util.CustomVolleyJsonRequest;
import com.pingo.partner.util.MultiLanguageApp;

import org.json.JSONException;

import java.util.HashMap;
import java.util.Map;

public class AddMoneyToWallet extends Service {
    String TAG = "PostBookingDetailData";
    Thread thread;

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        addWallet(intent.getStringExtra("action"), intent.getStringExtra("txn_type"), intent.getStringExtra("txn_amount"));
        return START_NOT_STICKY;
    }

    @Override
    public void onCreate() {
        super.onCreate();
        Log.e("TAG", "onCreate: service created");
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        Log.e("TAG", "onCreate: service destroy");
    }

    private void addWallet(final String action, final String txn_type, final String txn_amount) {

        thread = new Thread() {
            @Override
            public void run() {
                Log.d(TAG, "onCreate: thread start");
                Constant.setString(MultiLanguageApp.getInstance(), Constant.LAST_TIME_ADD_TO_SERVER, "true");
                String tag_json_obj = "json_login_req";
                Map<String, String> params = new HashMap<String, String>();
                params.put("update_wallet", "anything");
                params.put("vendor_id", Constant.getString(MultiLanguageApp.getInstance(), Session.VENDOR_ID));
                params.put("amount", Constant.getString(MultiLanguageApp.getInstance(), Session.WALLET_AMOUNT));
                params.put("txn_amount", txn_amount);
                if (txn_type.equalsIgnoreCase("credit")) {
                    params.put("txn_type", "Credit");
                } else if (txn_type.equalsIgnoreCase("debit")) {
                    params.put("txn_type", "Debit");
                }
                params.put("action", action);
                Log.d(TAG, "run: " + params);
                CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.POST,
                        BaseUrl.ADD_WALLET_AMOUNT, params, response -> {
                            Log.d(TAG, response.toString());

                            try {
                                boolean status = response.getBoolean("status");
                                if (status) {
                                    Constant.setString(MultiLanguageApp.getInstance(), Constant.LAST_TIME_ADD_TO_SERVER, "");
                                } else {

                                }
                                stopSelf();
                            } catch (
                                    JSONException e) {
                                e.printStackTrace();
                                stopSelf();
                            }
                        }, new Response.ErrorListener() {

                    @Override
                    public void onErrorResponse(VolleyError error) {
                        VolleyLog.d("TAG", "Error: " + error.getMessage());
                        if (error instanceof TimeoutError || error instanceof NoConnectionError) {

                        }
                        stopSelf();
                    }
                });
                jsonObjReq.setRetryPolicy(new
                        DefaultRetryPolicy(
                        1000 * 60,
                        DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                        DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
                MultiLanguageApp.getInstance().addToRequestQueue(jsonObjReq, tag_json_obj);
            }
        };
        thread.start();
    }

}

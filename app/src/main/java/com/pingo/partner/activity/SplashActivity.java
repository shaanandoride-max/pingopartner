package com.pingo.partner.activity;

import static com.google.android.play.core.install.model.AppUpdateType.IMMEDIATE;

import android.app.Dialog;
import android.content.Intent;
import android.content.IntentSender;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.Window;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.NoConnectionError;
import com.android.volley.Request;
import com.android.volley.TimeoutError;
import com.android.volley.VolleyLog;
import com.google.android.gms.tasks.Task;
import com.google.android.material.button.MaterialButton;
import com.google.android.play.core.appupdate.AppUpdateInfo;
import com.google.android.play.core.install.model.UpdateAvailability;
import com.onesignal.OneSignal;
import com.pingo.partner.R;
import com.pingo.partner.helper.Constant;
import com.pingo.partner.helper.Session;
import com.pingo.partner.util.AppUtils;
import com.pingo.partner.util.BaseActivity;
import com.pingo.partner.util.BaseUrl;
import com.pingo.partner.util.CustomVolleyJsonRequest;
import com.pingo.partner.util.MultiLanguageApp;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public class SplashActivity extends BaseActivity {

    public static final int RC_APP_UPDATE = 101;
    private SplashActivity activity;
    private boolean isLogin = false;
    String membership = "0";
    String TAG = "SplashScreenData";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);
        activity = this;

        String deviceInfo = BaseUrl.getDeviceData(SplashActivity.this);
        Log.d("DeviceInfo", deviceInfo);

        onInit();

        /*if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            Log.e("SPLASH", "onCreate:if part UpdateApp ");
            appUpdateManager = AppUpdateManagerFactory.create(this);
            UpdateApp();
        } else {
            Log.e("SPLASH", "onCreate:else part onInit ");
            onInit();
        }*/
    }

    private void onInit() {
        getMaintenance();
    }

        private void getMaintenance() {
            String tag_json_obj = "json_setting_req";
            Map<String, String> params = new HashMap<>();
            params.put("settings", "settings");
            params.put("get_maintenance", "get_maintenance");
            Log.e(TAG, "getMaintenance params : " + params);
            CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.POST, BaseUrl.SETTINGS, params, response -> {
                Log.e(TAG, "getMaintenance Response : " + response.toString());
                try {
                    boolean status = response.getBoolean("status");
                    if (status) {
                        String maintenance = response.getString("maintenance");
                        if (maintenance.equalsIgnoreCase("0")) {
                            NotMaintenance();
                        } else {
                            showMaintenanceDialog();
                        }
                    } else {
                        showMaintenanceDialog();
                    }
                } catch (JSONException e) {
                    Log.e(TAG, "JSONException Error: " + e);
                    e.printStackTrace();
                    showMaintenanceDialog();
                }
            }, error -> {
                Log.e(TAG, "Volley Error: " + error.getMessage());
                if (error instanceof TimeoutError || error instanceof NoConnectionError) {
                    Constant.showToast(activity, getResources().getString(R.string.connection_time_out), 1);
                }
                showMaintenanceDialog();
            });

            jsonObjReq.setRetryPolicy(new DefaultRetryPolicy(
                    1000 * 30,
                    DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                    DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
            // Adding request to request queue
            MultiLanguageApp.getInstance().addToRequestQueue(jsonObjReq, tag_json_obj);
        }

    private void NotMaintenance() {
        boolean login = Constant.isLogin(activity, Constant.IS_LOGIN);
        if (login) {
            isLogin = true;
        }
        if (isLogin) {
            BaseUrl.checkUserLoginKey(TAG, SplashActivity.this, Constant.getString(activity, Session.CONTACT), false);
        } else {
            overridePendingTransition(R.anim.enter, R.anim.exit);
            if (Constant.getString(this, Session.IS_FIRST_TIME).equalsIgnoreCase("")) {
                Constant.goToNextActivity(this, WelcomeScreen.class);
            } else {
                Constant.goToNextActivity(activity, LoginActivity.class);
            }
            finish();
        }
    }

    private void showMaintenanceDialog() {
        Dialog dialog = new Dialog(this, android.R.style.Theme_Light_NoTitleBar_Fullscreen);
        dialog.setContentView(R.layout.dialog_maintenance);
        dialog.setCancelable(false);
        Window window = dialog.getWindow();
        window.getAttributes().windowAnimations = R.style.maintenanceDialogAnimation;
        LinearLayout main_lyt;
        MaterialButton btnOk;
        btnOk = dialog.findViewById(R.id.btn_ok);
        main_lyt = dialog.findViewById(R.id.main_lyt);
        btnOk.setOnClickListener(view -> finishAffinity());
        dialog.show();
        if (!AppUtils.isInternetConnected(SplashActivity.this)) {
            TextView tvMessage = dialog.findViewById(R.id.tv);
            tvMessage.setText("No Internet Connection");
        }
        try {
            main_lyt.setVisibility(View.VISIBLE);
            main_lyt.animate().translationY(main_lyt.getHeight()).alpha(1.0f).setListener(null).setDuration(200);
        } catch (Exception ex) {
            ex.toString();
        }
    }



    private void gotoNextActivity() {
        Intent main = new Intent(SplashActivity.this, MainActivity.class);
        main.putExtra("appOpen", true);
        startActivity(main);
        finish();
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == RC_APP_UPDATE) {
            onInit();
        }
    }
}
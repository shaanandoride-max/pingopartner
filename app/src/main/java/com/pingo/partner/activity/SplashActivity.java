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
            getDetails(Constant.getString(activity, Session.CONTACT));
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

    private void getDetails(final String mobile) {
        String oneSignalPlayerID = "";

        try {
            oneSignalPlayerID = Objects.requireNonNull(OneSignal.getDeviceState()).getUserId();
        } catch (Exception e) {
//            throw new RuntimeException(e);
        }

        if (oneSignalPlayerID == null || oneSignalPlayerID.isEmpty()){
            oneSignalPlayerID = "";
        }
        String tag_json_obj = "json_login_req";
        Map<String, String> params = new HashMap<String, String>();
        params.put("send_otp", "anything");
        params.put("contact", mobile);
        params.put("onesignalid", oneSignalPlayerID);
        params.put("status", "1");

        Log.e(TAG, "getDetails params: " + params);
        //progressDialog.show();
        CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.POST,
                BaseUrl.LOGIN_API, params, response -> {
            Log.d(TAG, "getDetails response: " + response.toString());

            try {
                boolean status = response.getBoolean("status");
                if (status) {
                    boolean has = response.has("message");
                    if (has) {
                        Constant.setString(activity, Session.CONTACT, mobile);
                    } else {
                        String wallet_min_value = response.getString("wallet_amount_minimum");
                        Constant.setString(activity, Constant.MINIMUM_VALUE_WALLET, wallet_min_value);
                        if (response.getJSONObject("data") != null) {

                            JSONObject jsonArray = response.getJSONObject("data");
                            String id = jsonArray.getString("id");
                            String contact = jsonArray.getString("contact");
                            String email = jsonArray.getString("email");
                            String timestamp = jsonArray.getString("timestamp");

                            String status1 = jsonArray.getString("status");
                            String vendor_id = jsonArray.getString("vendor_id");
                            String full_name = jsonArray.getString("full_name");
                            String company_name = jsonArray.getString("company_name");

                            String alternate_contact = jsonArray.getString("alternate_contact");
                            String address = jsonArray.getString("address");
                            String city = jsonArray.getString("city");
                            String state = jsonArray.getString("state");
                            String pincode = jsonArray.getString("pincode");

                            String account_no = jsonArray.getString("account_no");
                            String benificiary_name = jsonArray.getString("benificiary_name");
                            String bank_name = jsonArray.getString("bank_name");
                            String bank_branch = jsonArray.getString("bank_branch");
                            String ifsc_code = jsonArray.getString("ifsc_code");
                            String upi_id = jsonArray.getString("upi_id");
                            String adhaar_back = jsonArray.getString("adhaar_back");
                            String adhaar_front = jsonArray.getString("adhaar_front");
                            String acc_type = jsonArray.getString("acc_type");
                            String pan_no = jsonArray.getString("pan_no");
                            String pan_on_name = jsonArray.getString("pan_on_name");
                            String dob = jsonArray.getString("dob");
                            String profile_status = jsonArray.getString("profile_status");
                            String w_amount = jsonArray.getString("w_amount");
                            String security = jsonArray.getString("security");
                            String gstNumber = "";
                            if (jsonArray.has("gst_no")) {
                                gstNumber = jsonArray.getString("gst_no");
                            }
                            if (jsonArray.has("membership")) {
                                membership = jsonArray.getString("membership");
                            }

                            Session session = new Session(activity);
                            session.createLoginSession(id, email
                                    , full_name, contact, timestamp, w_amount, security, membership, company_name, pincode, alternate_contact,
                                    address, city, status1, state, account_no, benificiary_name, bank_name, bank_branch, ifsc_code,upi_id,adhaar_front,adhaar_back,
                                    acc_type, pan_no, pan_on_name, dob, profile_status, vendor_id, gstNumber, jsonArray);
                            gotoNextActivity();
                        } else {
                            Log.e(TAG, "onResponse: errooooooooorrrr");
                        }
                    }
                }else {Constant.goToNextActivity(activity, LoginActivity.class);
                finish();}
            } catch (JSONException e) {
                gotoNextActivity();
                e.printStackTrace();
            }
        }, error -> {
            gotoNextActivity();
            Log.d(TAG, "Volley Error: " + error.getMessage());
            if (error instanceof TimeoutError || error instanceof NoConnectionError) {
                Constant.showToast(activity, getResources().getString(R.string.connection_time_out), 1);
            }
        });
        jsonObjReq.setRetryPolicy(new DefaultRetryPolicy(
                1000 * 30,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));

        // Adding request to request queue
        MultiLanguageApp.getInstance().addToRequestQueue(jsonObjReq, tag_json_obj);
    }

    private void gotoNextActivity() {
        Intent main = new Intent(SplashActivity.this, MainActivity.class);
        main.putExtra("appOpen", true);
        finish();
        startActivity(main);
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == RC_APP_UPDATE) {
            onInit();
        }
    }
}
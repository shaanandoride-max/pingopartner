package com.pingo.partner.util;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.TextView;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Request;
import com.android.volley.VolleyLog;
import com.google.android.material.button.MaterialButton;
import com.onesignal.OneSignal;
import com.pingo.partner.R;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public class UserStatusChecker {
    private static UserStatusChecker instance;
    private final Context context;
    private final Handler handler;
    private boolean isChecking = false;
    private boolean isDialogVisible = false; // Tracks if the dialog is currently visible

    private static final int CHECK_INTERVAL = 3 * 1000; // Check every 3 seconds
    private Dialog dialog = null; // Keep reference to dialog

    private UserStatusChecker(Context context) {
        this.context = context.getApplicationContext();
        this.handler = new Handler(Looper.getMainLooper());
    }

    public static synchronized UserStatusChecker getInstance(Context context) {
        if (instance == null) {
            instance = new UserStatusChecker(context);
        }
        return instance;
    }

    public void startChecking(final Activity activity, String mobile, String loginType) {
        // Create a new dialog only if it's not already visible
        dialog = new Dialog(activity);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dialog_with_json);

        Window window = dialog.getWindow();
        if (window != null) {
            window.setLayout(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.WRAP_CONTENT);
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }

        dialog.setCancelable(false);

        if (isChecking) return;
        isChecking = true;

        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                checkUserProfileStatus(activity, mobile, loginType);
                handler.postDelayed(this, CHECK_INTERVAL);
            }
        }, CHECK_INTERVAL);
    }

    public void stopChecking() {
        isChecking = false;
        handler.removeCallbacksAndMessages(null);
    }

    private void checkUserProfileStatus(Activity activity, String mobile, String loginType) {
        String oneSignalPlayerID = Objects.requireNonNull(OneSignal.getDeviceState()).getUserId();
        if (oneSignalPlayerID == null || oneSignalPlayerID.isEmpty()) {
            oneSignalPlayerID = "";
        }

        Map<String, String> params = new HashMap<>();
        params.put("send_otp", "anything");
        params.put("contact", mobile);
        params.put("status", "1");
        params.put("onesignalid", oneSignalPlayerID);
        params.put("login_type", loginType);

        CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.POST,
                BaseUrl.LOGIN_API, params, response -> {
            try {
                boolean status = response.getBoolean("status");
                if (status && response.has("data")) {
                    JSONObject jsonArray = response.getJSONObject("data");
                    String profileStatus = jsonArray.getString("profile_status");

                    Log.d("TAG", profileStatus);

                    showBlockDialog(activity, profileStatus, jsonArray.getString("title"),
                            jsonArray.getString("msg"), jsonArray.getString("admin_contact"),
                            jsonArray.getString("admin_whatsapp"));
                }
            } catch (JSONException e) {
                e.printStackTrace();
            }
        }, error -> {
            VolleyLog.d("TAG", "Error: " + error.getMessage());
        });

        jsonObjReq.setRetryPolicy(new DefaultRetryPolicy(20 * 1000, DefaultRetryPolicy.DEFAULT_MAX_RETRIES, DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
        MultiLanguageApp.getInstance().addToRequestQueue(jsonObjReq, "json_login_req");
    }

    @SuppressLint("SetTextI18n")
    private void showBlockDialog(Activity activity, String profileStatus, String title, String description, String adminContact, String adminWhatsApp) {

        if (profileStatus.equalsIgnoreCase("1")) {
            // If the profile is unblocked and the dialog is showing, dismiss it
            if (dialog != null && dialog.isShowing()) {
                dialog.dismiss();
            }
            isDialogVisible = false; // Update flag
            return; // Exit the method to prevent dialog from showing
        }

        // If dialog is already visible, don't create a new one
        if (dialog != null && dialog.isShowing()) {
            return;
        }


        MaterialButton button = dialog.findViewById(R.id.exit_btn);
        MaterialButton membership_btn = dialog.findViewById(R.id.membership_btn);
        TextView titleView = dialog.findViewById(R.id.title_text);
        TextView descView = dialog.findViewById(R.id.desc_text);

        titleView.setText(title);
        descView.setText(description);

        button.setText("Chat");
        membership_btn.setText("Call");

        membership_btn.setOnClickListener(v -> BaseUrl.openDialPad(activity, adminContact));
        button.setOnClickListener(v -> BaseUrl.openWhatsAppChat(activity, adminWhatsApp));

        dialog.show();
        isDialogVisible = true; // Mark dialog as visible
    }
}


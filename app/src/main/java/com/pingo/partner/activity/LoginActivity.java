package com.pingo.partner.activity;

import android.app.Activity;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Build;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.Log;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.AppCompatEditText;
import androidx.vectordrawable.graphics.drawable.VectorDrawableCompat;

import com.airbnb.lottie.LottieAnimationView;
import com.android.volley.DefaultRetryPolicy;
import com.android.volley.NoConnectionError;
import com.android.volley.Request;
import com.android.volley.TimeoutError;
import com.android.volley.VolleyLog;
import com.google.android.gms.auth.api.credentials.Credential;
import com.google.android.gms.auth.api.phone.SmsRetriever;
import com.google.android.gms.auth.api.phone.SmsRetrieverClient;
import com.google.android.gms.common.ConnectionResult;
import com.google.android.gms.common.api.GoogleApiClient;
import com.google.android.gms.tasks.Task;
import com.onesignal.OneSignal;
import com.pingo.partner.MultiLanguageApp;
import com.pingo.partner.R;
import com.pingo.partner.helper.Constant;
import com.pingo.partner.helper.Session;
import com.pingo.partner.service.MySMSBroadcastReceiver;
import com.pingo.partner.util.AppSignatureHelper;
import com.pingo.partner.util.BaseActivity;
import com.pingo.partner.util.BaseUrl;
import com.pingo.partner.util.CustomVolleyJsonRequest;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

import in.aabhasjindal.otptextview.OTPListener;
import in.aabhasjindal.otptextview.OtpTextView;

public class LoginActivity extends BaseActivity implements GoogleApiClient.ConnectionCallbacks, MySMSBroadcastReceiver.OtpReceivedInterface, GoogleApiClient.OnConnectionFailedListener {

    MySMSBroadcastReceiver smsBroadcastReceiver;
    private LoginActivity activity;
    private LottieAnimationView animationView2;
    private LottieAnimationView animationView;
    private LinearLayout otpLyt;
    private RelativeLayout rlMain;
    private AppCompatEditText numberEditText;
    private LinearLayout whatsAppOtp, smsOtp;

    OtpTextView otpEditText;
//    private AppCompatButton getOtp;
    private TextView resend_otp;
    private String otpText;
    private boolean isLogin = false;

    String membership = "0";

    String TAG = "LoginActivityData";

    ProgressDialog progressDialog;
    LinearLayout otpOptionLayout;
    String preferredLoginType = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);
        activity = this;
        numberEditText = findViewById(R.id.numberEditText);
        otpLyt = findViewById(R.id.otpLyt);
        rlMain = findViewById(R.id.rlmain);
        animationView = findViewById(R.id.animationView);
        animationView2 = findViewById(R.id.animationView2);
        animationView2.pauseAnimation();
        otpEditText = findViewById(R.id.otpEditText);
//        getOtp = findViewById(R.id.getOtpBtn);
        resend_otp = findViewById(R.id.resend_text);
        otpOptionLayout = findViewById(R.id.otpOptionLayout);
        whatsAppOtp = findViewById(R.id.whatsAppOtp);
        smsOtp = findViewById(R.id.smsOtp);

        Constant.setBoolean(LoginActivity.this, Session.ONEWAY_STATUS, true);
        Constant.setBoolean(LoginActivity.this, Session.ROUND_TRIP_STATUS, true);
        Constant.setBoolean(LoginActivity.this, Session.NOTIFICATION_STATUS, true);
        Constant.setBoolean(LoginActivity.this, Session.NOTIFICATION_SOUND, true);

        progressDialog = BaseUrl.createProgressDialog(LoginActivity.this);

        TextView call_textView = findViewById(R.id.new_to_driver_text);
        BaseUrl.checkAppVersion(LoginActivity.this);

        checkAndSetOTPButtons();

        VectorDrawableCompat.create(getResources(), R.drawable.ic_call, numberEditText.getContext().getTheme());
//        numberEditText.setCompoundDrawablesRelativeWithIntrinsicBounds(drawableCompat, null, null, null);

//        VectorDrawableCompat drawableCompat1 = VectorDrawableCompat.create(getResources(), R.drawable.ic_otp, otpEditText.getContext().getTheme());
//        otpEditText.setCompoundDrawablesRelativeWithIntrinsicBounds(drawableCompat1, null, null, null);
        ;

        smsBroadcastReceiver = new MySMSBroadcastReceiver();
        smsBroadcastReceiver.setOnOtpListeners(this);
        IntentFilter intentFilter = new IntentFilter();
        intentFilter.addAction(SmsRetriever.SMS_RETRIEVED_ACTION);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(smsBroadcastReceiver, intentFilter, RECEIVER_EXPORTED);
        } else {
            registerReceiver(smsBroadcastReceiver, intentFilter);
        }

//        onClick();

//        getOtp.setOnClickListener(v -> atteptOtp());
        whatsAppOtp.setOnClickListener(v -> {
            preferredLoginType = "whatsapp";
            atteptOtp(preferredLoginType);
        });
        smsOtp.setOnClickListener(v -> {
            preferredLoginType = "sms";
            atteptOtp(preferredLoginType);
        });

        otpEditText.setOtpListener(new OTPListener() {
            @Override
            public void onInteractionListener() {
                // fired when user types something in the Otpbox

            }

            @Override
            public void onOTPComplete(String otp) {
                // fired when user has entered the OTP fully.
                if (!TextUtils.isEmpty(otp) && !otp.isEmpty()) {
                    if (isLogin) {
                        if (numberEditText.getText().toString().equalsIgnoreCase("1111100000")) {
                            if (otp.equalsIgnoreCase("111000")) {
                                Constant.setLogin(activity, Constant.IS_LOGIN, true);
                                Intent main = new Intent(LoginActivity.this, MainActivity.class);
                                Constant.setBoolean(LoginActivity.this, Session.APP_RATING, false);
                                setLoginKey();
                                main.putExtra("appOpen", true);
                                startActivity(main);
                                finish();
                                Constant.showToast(activity, "(Test User login)", 2);
                                return;
                            }
                        }
                    }
                    if (otp.equalsIgnoreCase(otpText)) {
                        if (isLogin) {
                            Constant.setLogin(activity, Constant.IS_LOGIN, true);
                            Intent main = new Intent(LoginActivity.this, MainActivity.class);
                            Constant.setBoolean(LoginActivity.this, Session.APP_RATING, false);
                            main.putExtra("appOpen", true);
                            setLoginKey();
                            startActivity(main);
                        } else {
                            overridePendingTransition(R.anim.enter, R.anim.exit);
                            Constant.goToNextActivity(activity, RegisterActivity.class);
                        }
                        if (smsBroadcastReceiver != null) {
                            smsBroadcastReceiver = null;
                        }
                        finish();
                    } else {
                        Constant.showToast(activity, "Enter Correct OTP...", 1);
                    }
                } else {
                    Toast.makeText(LoginActivity.this, "Enter Otp...", Toast.LENGTH_SHORT).show();
                }
            }
        });

        resend_otp.setOnClickListener(v -> atteptOtp(preferredLoginType));

        numberEditText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
                if (String.valueOf(charSequence).length() == 10){
                    atteptOtp(preferredLoginType);
                }
            }

            @Override
            public void afterTextChanged(Editable editable) {
            }
        });
    }

   /* private void onClick() {

        otp1.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void afterTextChanged(Editable editable) {

                if (editable != null) {
                    if (editable.length() == 1) {
                        otp2.requestFocus();
                    }
                }
            }
        });

        otp2.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void afterTextChanged(Editable editable) {
                if (editable != null) {
                    if (editable.length() == 1) {
                        otp3.requestFocus();
                    }
                }

                if (Objects.requireNonNull(otp2.getText()).toString().isEmpty()){
                    otp1.requestFocus();
                }
            }
        });
        otp3.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void afterTextChanged(Editable editable) {
                if (editable != null) {
                    if (editable.length() == 1) {
                        otp4.requestFocus();
                    }
                }

                if (Objects.requireNonNull(otp3.getText()).toString().isEmpty()){
                    otp2.requestFocus();
                }
            }
        });
        otp4.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void afterTextChanged(Editable editable) {
                if (editable != null) {
                    if (editable.length() == 1) {
                        otp5.requestFocus();
                    }
                }

                if (Objects.requireNonNull(otp4.getText()).toString().isEmpty()){
                    otp3.requestFocus();
                }
            }
        });
        otp5.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {
                Log.d(TAG, "beforeTextChanged");
            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
                Log.d(TAG, "onTextChanged");
            }

            @Override
            public void afterTextChanged(Editable editable) {
                if (editable != null) {
                    if (editable.length() == 1) {
                        otp6.requestFocus();
                    }
                }

                if (Objects.requireNonNull(otp5.getText()).toString().isEmpty()){
                    otp4.requestFocus();
                }
            }
        });

        otp6.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void afterTextChanged(Editable editable) {
                if (editable != null) {
                    if (editable.length() == 1) {
                        otp6.clearFocus();
                        closeKeyboard();
                        otpstring = otp1.getText().toString().trim() +
                                otp2.getText().toString().trim() +
                                otp3.getText().toString().trim() +
                                otp4.getText().toString().trim() +
                                otp5.getText().toString().trim() +
                                otp6.getText().toString().trim();
                        if (isLogin) {
                            if (numberEditText.getText().toString().equalsIgnoreCase("1111100000")) {
                                if (otpstring.equalsIgnoreCase("111000")) {
                                    Constant.setLogin(activity, Constant.IS_LOGIN, true);
                                    Intent main = new Intent(LoginActivity.this, MainActivity.class);
                                    Constant.setBoolean(LoginActivity.this, Session.APP_RATING, false);
                                    main.putExtra("appOpen", true);
                                    finish();
                                    startActivity(main);
                                    Constant.showToast(activity, "(Test User login)", 2);
                                }
                            }
                        }
                        if (otpstring.equalsIgnoreCase(otpText)) {
                            if (isLogin) {
                                Constant.setLogin(activity, Constant.IS_LOGIN, true);
                                Intent main = new Intent(LoginActivity.this, MainActivity.class);
                                Constant.setBoolean(LoginActivity.this, Session.APP_RATING, false);
                                main.putExtra("appOpen", true);
                                finish();
                                startActivity(main);
                            } else {
                                overridePendingTransition(R.anim.enter, R.anim.exit);
                                Constant.goToNextActivity(activity, RegisterActivity.class);
                            }
                            finish();
                            if (smsBroadcastReceiver != null) {
                                smsBroadcastReceiver = null;
                            }
                        } else {
                            Constant.showToast(activity, "Enter Correct OTP...", 1);
                        }


                    }
                }

                if (Objects.requireNonNull(otp6.getText()).toString().isEmpty()){
                    otp5.requestFocus();
                }
            }
        });

    }*/

    private void setLoginKey(){
        String loginKey = UUID.randomUUID().toString()
                .replaceAll("-", "")
                .substring(0, 12)
                .toUpperCase();

        Constant.setString(LoginActivity.this, Session.LOGIN_KEY, loginKey);

        String tag_json_obj = "json_login_req";
        Map<String, String> params = new HashMap<String, String>();
        params.put("vendor_id", Constant.getString(LoginActivity.this, Session.VENDOR_ID));
        params.put("login_key", loginKey);
        Log.d(TAG, "setLoginKey response:- " + params);
        CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.POST,
                BaseUrl.LOGIN_KEY, params, response -> {
            Log.d(TAG, "setLoginKey response:- " +response.toString());
            /*try {
                BaseUrl.hideProgressDialog(progressDialog);

            } catch (JSONException e) {
                e.printStackTrace();
            }*/
        }, error -> {
            Log.d(TAG, "Volley Error: " + error.getMessage());
        });
        jsonObjReq.setRetryPolicy(new DefaultRetryPolicy(
                1000 * 20,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
        // Adding request to request queue
        MultiLanguageApp.getInstance().addToRequestQueue(jsonObjReq, tag_json_obj);

    }

    private void atteptOtp(String login_type) {
        String number = numberEditText.getText().toString().trim();
        if (TextUtils.isEmpty(number)) {
            numberEditText.setError("Please Enter Number");
            numberEditText.requestFocus();
            return;
        }
        if (number.length() != 10) {
            numberEditText.setError("Enter Correct Number");
            numberEditText.requestFocus();
            return;
        }

        showView(otpLyt);
        animationView2.playAnimation();
        animationView.pauseAnimation();
        otpLyt.setVisibility(View.VISIBLE);
        resend_otp.setVisibility(View.VISIBLE);
        rlMain.setVisibility(View.GONE);
        startSMSListener();
        hideKeyboard();
        getOtpFromServer(number, login_type);
    }

    public void startSMSListener() {
        SmsRetrieverClient mClient = SmsRetriever.getClient(this);
        Task<Void> mTask = mClient.startSmsRetriever();
        mTask.addOnSuccessListener(aVoid -> Log.e("TAG", "onSuccess: SMS Retriever started"));
        mTask.addOnFailureListener(e -> Toast.makeText(LoginActivity.this, "SMS Retriever Error", Toast.LENGTH_SHORT).show());
    }

    private void getOtpFromServer(final String mobile, String login_type) {
        ((TextView) findViewById(R.id.mobilenumber)).setText("+91" + mobile);
        AppSignatureHelper appSignatureHelper = new AppSignatureHelper(LoginActivity.this);
        // Tag used to cancel the request
        /*String OneSignalID = Objects.requireNonNull(OneSignal.getDeviceState()).getUserId();
        if (OneSignalID == null) {
            OneSignal.setAppId("3d0a0b46-9033-44c9-ae0d-e7d6e85b4430");
            OneSignal.initWithContext(this);
            new Handler().postDelayed(() -> {
                getOtpFromServer(mobile);
            }, 5000);
            return;
        }*/

        String oneSignalPlayerID = "";
        try {
            oneSignalPlayerID = Objects.requireNonNull(OneSignal.getDeviceState()).getUserId();
            if (oneSignalPlayerID == null || oneSignalPlayerID.isEmpty()){
                oneSignalPlayerID = "";
            }
        } catch (Exception e) {
            oneSignalPlayerID = "";
//            throw new RuntimeException(e);
        }

        String tag_json_obj = "json_login_req";
        Map<String, String> params = new HashMap<String, String>();
        params.put("send_otp", "anything");
        params.put("contact", mobile);
        params.put("status", "0");
        params.put("onesignalid", oneSignalPlayerID);
        params.put("signature", appSignatureHelper.getAppSignatures().get(0));
        params.put("login_type", login_type);
        Log.e(TAG, "getOtpFromServer params: " + params);
        CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.POST,
                BaseUrl.LOGIN_API, params, response -> {
            Log.e(TAG, "getOtpFromServer reponse: " + response.toString());
            try {
                boolean status = response.getBoolean("status");
                Constant.setString(activity, Session.CONTACT, mobile);
                if (status) {
                    boolean has = response.has("message");
                    if (has) {
                        Constant.setString(activity, Session.CONTACT, mobile);
                    } else {
                        if (response.has("wallet_amount_minimum")) {
                            String wallet_min_value = response.getString("wallet_amount_minimum");
                            Constant.setString(activity, Constant.MINIMUM_VALUE_WALLET, wallet_min_value);
                        } else {
                            Constant.setString(activity, Constant.MINIMUM_VALUE_WALLET, "1000");
                        }
                        if (response.getJSONObject("data") != null) {
                            Log.e("response123", response.toString());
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
                                    address, city, status1, state, account_no, benificiary_name, bank_name, bank_branch, ifsc_code, upi_id, adhaar_front, adhaar_back,
                                    acc_type, pan_no, pan_on_name, dob, profile_status, vendor_id, gstNumber, jsonArray);
                            Log.d(TAG, "UserName:- "+session.getUserDetails().get(Session.FULL_NAME));
                            isLogin = true;
                        } else {
                            Log.e("TAG", "onResponse: errooooooooorrrr");
                        }
                    }
                }
                otpText = response.getString("otp");
//                getOtp.setEnabled(false);
            } catch (JSONException e) {
                e.printStackTrace();
            }
        }, error -> {
            VolleyLog.d("TAG", "Error: " + error.getMessage());
        });
        jsonObjReq.setRetryPolicy(new DefaultRetryPolicy(
                1000 * 20,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));

        // Adding request to request queue
        MultiLanguageApp.getInstance().addToRequestQueue(jsonObjReq, tag_json_obj);
    }

    private void showView(View view) {
        view.setVisibility(View.VISIBLE);
        view.setAlpha(0.f);
        view.setScaleX(0.f);
        view.setScaleY(0.f);
        view.animate()
                .alpha(1.f)
                .scaleX(1.f).scaleY(1.f)
                .setDuration(300)
                .start();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        //Result if we want hint number
        int RESOLVE_HINT = 2;
        if (requestCode == RESOLVE_HINT) {
            if (resultCode == Activity.RESULT_OK) {
                Credential credential = data.getParcelableExtra(Credential.EXTRA_KEY);
                // credential.getId();  <-- will need to process phone number string
                String phonenumber = credential.getId().substring(3);
                numberEditText.setText(phonenumber);
            }
        }
    }

    @Override
    public void onConnected(@Nullable Bundle bundle) {

    }

    @Override
    public void onConnectionSuspended(int i) {

    }

    @Override
    public void onConnectionFailed(@NonNull ConnectionResult connectionResult) {

    }

    @Override
    public void onOtpReceived(String otp) {
        if (otpEditText != null) {
            otpEditText.setOTP(otp);
        }
    }

    @Override
    public void onOtpTimeout() {
        Constant.showToast(activity, "Connection Timeout Resend OTP...", 1);
    }

    @Override
    public void onBackPressed() {
        if (otpLyt.getVisibility() == View.VISIBLE) {
            otpLyt.setVisibility(View.GONE);
            rlMain.setVisibility(View.VISIBLE);
//            getOtp.setEnabled(true);
            animationView2.pauseAnimation();
            animationView.playAnimation();
        } else {
            super.onBackPressed();
        }
    }

    private void hideKeyboard() {
        View view = getCurrentFocus();
        if (view != null) {
            InputMethodManager manager = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
            manager.hideSoftInputFromWindow(view.getWindowToken(), 0);
        }
    }

    public void checkAndSetOTPButtons() {
        BaseUrl.showProgressDialog(progressDialog);
        String tag_json_obj = "json_login_req";
        Map<String, String> params = new HashMap<String, String>();
        params.put("login_type", "login_type");
        Log.d(TAG, "checkAndSetOTPButtons response:- " + params);
        CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.POST,
                BaseUrl.LOGIN_TYPE, params, response -> {
            Log.d(TAG, "checkAndSetOTPButtons response:- " +response.toString());
            try {
                BaseUrl.hideProgressDialog(progressDialog);
                boolean status = response.getBoolean("status");
                if (status) {
                    if (response.getJSONObject("msg").getString("whatsapp_status").equals("1")){
                        preferredLoginType = "whatsapp";
                        whatsAppOtp.setVisibility(View.VISIBLE);
                    }else {
                        whatsAppOtp.setVisibility(View.GONE);
                    }

                    if (response.getJSONObject("msg").getString("sms_status").equals("1")){
                        preferredLoginType = "sms";
                        smsOtp.setVisibility(View.VISIBLE);
                    }else {
                        smsOtp.setVisibility(View.GONE);
                    }

                    if (response.getJSONObject("msg").getString("whatsapp_status").equals("1") &&
                            response.getJSONObject("msg").getString("sms_status").equals("1")){
                        preferredLoginType = "";
                    }
                }
            } catch (JSONException e) {
                BaseUrl.hideProgressDialog(progressDialog);
                e.printStackTrace();
            }
        }, error -> {
            BaseUrl.hideProgressDialog(progressDialog);
//            error.printStackTrace();
//            VolleyLog.d("TAG", "Error: " + error.getMessage());
//            if (error instanceof TimeoutError || error instanceof NoConnectionError) {
//                Constant.showToast(context, getResources().getString(R.string.connection_time_out), 1);
//            }
        });
        jsonObjReq.setRetryPolicy(new DefaultRetryPolicy(
                1000 * 20,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
        // Adding request to request queue
        MultiLanguageApp.getInstance().addToRequestQueue(jsonObjReq, tag_json_obj);
    }
}
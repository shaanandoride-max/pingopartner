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
import androidx.appcompat.widget.AppCompatButton;
import androidx.appcompat.widget.AppCompatEditText;
import androidx.core.content.ContextCompat;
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
import com.pingo.partner.R;
import com.pingo.partner.helper.Constant;
import com.pingo.partner.helper.Session;
import com.pingo.partner.service.MySMSBroadcastReceiver;
import com.pingo.partner.util.AppSignatureHelper;
import com.pingo.partner.util.BaseActivity;
import com.pingo.partner.util.BaseUrl;
import com.pingo.partner.util.CustomVolleyJsonRequest;
import com.pingo.partner.util.MultiLanguageApp;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public class LoginActivity extends BaseActivity implements GoogleApiClient.ConnectionCallbacks, MySMSBroadcastReceiver.OtpReceivedInterface, GoogleApiClient.OnConnectionFailedListener {

    MySMSBroadcastReceiver smsBroadcastReceiver;
    private LoginActivity activity;
    private LottieAnimationView animationView2;
    private LottieAnimationView animationView;
    private LinearLayout otpLyt;
    private RelativeLayout rlMain;
    private AppCompatEditText numberEditText, otp1, otp2, otp3, otp4, otp5, otp6;
    private AppCompatButton getOtp;
    private TextView resend_otp;
    private String otpText;
    private boolean isLogin = false;

    String membership = "0";
    private String otpstring;

    String TAG = "LoginActivityData";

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
        otp1 = findViewById(R.id.otp1);
        otp2 = findViewById(R.id.otp2);
        otp3 = findViewById(R.id.otp3);
        otp4 = findViewById(R.id.otp4);
        otp5 = findViewById(R.id.otp5);
        otp6 = findViewById(R.id.otp6);
        getOtp = findViewById(R.id.getOtpBtn);
        resend_otp = findViewById(R.id.resend_text);
        TextView call_textView = findViewById(R.id.new_to_driver_text);
        BaseUrl.checkAppVersion(LoginActivity.this);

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

        onClick();
    }

    private void onClick() {
        getOtp.setOnClickListener(v -> atteptOtp());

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
            }
        });
        otp5.addTextChangedListener(new TextWatcher() {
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
                        otp6.requestFocus();
                    }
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
                                if (otpstring.equalsIgnoreCase("111000"))
                                    Constant.setLogin(activity, Constant.IS_LOGIN, true);
                                Intent main = new Intent(LoginActivity.this, MainActivity.class);
                                Constant.setBoolean(LoginActivity.this, Session.APP_RATING, false);
                                main.putExtra("appOpen", true);
                                finish();
                                startActivity(main);
                                Constant.showToast(activity, "(Test User login)", 2);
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
            }
        });


        resend_otp.setOnClickListener(v -> atteptOtp());

    }

    private void atteptOtp() {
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
        hideKeyboard();
        getOtpFromServer(number);
    }

    public void startSMSListener() {
        SmsRetrieverClient mClient = SmsRetriever.getClient(this);
        Task<Void> mTask = mClient.startSmsRetriever();
        mTask.addOnSuccessListener(aVoid -> Log.e("TAG", "onSuccess: SMS Retriever started"));
        mTask.addOnFailureListener(e -> Toast.makeText(LoginActivity.this, "SMS Retriever Error", Toast.LENGTH_SHORT).show());
    }

    private void getOtpFromServer(final String mobile) {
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

        String oneSignalPlayerID = Objects.requireNonNull(OneSignal.getDeviceState()).getUserId();
        if (oneSignalPlayerID == null || oneSignalPlayerID.isEmpty()){
            oneSignalPlayerID = "";
        }

        String tag_json_obj = "json_login_req";
        Map<String, String> params = new HashMap<String, String>();
        params.put("send_otp", "anything");
        params.put("contact", mobile);
        params.put("status", "0");
        params.put("onesignalid", oneSignalPlayerID);
        params.put("signature", appSignatureHelper.getAppSignatures().get(0));
        Log.e("TAG", "getOtpFromServer: " + params);
        CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.POST,
                BaseUrl.LOGIN_API, params, response -> {
            Log.d(TAG, response.toString());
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
                            isLogin = true;
                        } else {
                            Log.e("TAG", "onResponse: errooooooooorrrr");
                        }
                    }
                }
                otpText = response.getString("otp");
                getOtp.setEnabled(false);
                showView(otpLyt);
                animationView2.playAnimation();
                animationView.pauseAnimation();
                otpLyt.setVisibility(View.VISIBLE);
                resend_otp.setVisibility(View.VISIBLE);
                rlMain.setVisibility(View.GONE);
                startSMSListener();
            } catch (JSONException e) {
                e.printStackTrace();
            }
        }, error -> {
            VolleyLog.d("TAG", "Error: " + error.getMessage());
            if (error instanceof TimeoutError || error instanceof NoConnectionError) {
                Constant.showToast(activity, getResources().getString(R.string.connection_time_out), 1);
            }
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
        char[] aa = otp.toCharArray();
        otp1.setText(aa[0] + "");
        otp2.setText(aa[1] + "");
        otp3.setText(aa[2] + "");
        otp4.setText(aa[3] + "");
        otp5.setText(aa[4] + "");
        otp6.setText(aa[5] + "");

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
            getOtp.setEnabled(true);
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
}
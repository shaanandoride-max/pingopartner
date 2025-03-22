package com.pingo.partner.activity;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.text.TextUtils;
import android.text.method.LinkMovementMethod;
import android.util.Log;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.CheckBox;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.widget.AppCompatButton;
import androidx.appcompat.widget.AppCompatEditText;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.NoConnectionError;
import com.android.volley.ParseError;
import com.android.volley.Request;
import com.android.volley.ServerError;
import com.android.volley.TimeoutError;
import com.android.volley.VolleyLog;
import com.pingo.partner.R;
import com.pingo.partner.helper.Constant;
import com.pingo.partner.helper.Session;
import com.pingo.partner.util.BaseActivity;
import com.pingo.partner.util.BaseUrl;
import com.pingo.partner.util.CustomVolleyJsonRequest;
import com.pingo.partner.util.MultiLanguageApp;
import com.pingo.partner.util.UserStatusChecker;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

public class RegisterActivity extends BaseActivity {
    private RegisterActivity activity;
    private AppCompatEditText numberEditText, company_edittext, referal_edittext, nameEditText, emailEditText;
    private AppCompatButton registerBtn;
    private ProgressDialog progressDialog;
    private CheckBox privacy_check_box;
    private TextView privacy_text;
    private String membership;

    @Override
    protected void onResume() {
        super.onResume();
        UserStatusChecker.getInstance(this).startChecking(this, Constant.getString(this, Session.CONTACT), "");
    }

    @Override
    protected void onPause() {
        super.onPause();
        UserStatusChecker.getInstance(this).stopChecking();
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);
        activity = this;
        referal_edittext = findViewById(R.id.referal_edittext);
        numberEditText = findViewById(R.id.contactEditText);
        company_edittext = findViewById(R.id.company_edittext);
        nameEditText = findViewById(R.id.nameEditText);
        emailEditText = findViewById(R.id.emailEditText);
        registerBtn = findViewById(R.id.registerBtn);

        this.privacy_check_box = findViewById(R.id.privacy_check_box);

        this.privacy_text = findViewById(R.id.text_privacy);
        privacy_text.setClickable(true);
        privacy_text.setMovementMethod(LinkMovementMethod.getInstance());

        progressDialog = new ProgressDialog(activity);
        progressDialog.setTitle("Register");
        progressDialog.setMessage("Please Wait...");
        progressDialog.setIcon(ContextCompat.getDrawable(activity, R.drawable.profile));
        progressDialog.setCancelable(false);
        progressDialog.setProgressStyle(ProgressDialog.STYLE_SPINNER);
        onClick();
    }

    private void onClick() {
        this.privacy_text.setOnClickListener(v -> {
            Uri uri = Uri.parse(getResources().getString(R.string.terms_and_condition_url));
            Intent intent = new Intent(Intent.ACTION_VIEW, uri);
            startActivity(intent);
        });

        registerBtn.setOnClickListener(v -> attpetRegister());
    }




    private void attpetRegister() {
        String referal_by = referal_edittext.getText().toString().trim();
        String number = numberEditText.getText().toString().trim();
        String name = nameEditText.getText().toString().trim();
        String email = emailEditText.getText().toString().trim();
//        if (!TextUtils.isEmpty(number)) {
//            if (number.length() != 10) {
//                numberEditText.setError("Enter Correct Number");
//                numberEditText.requestFocus();
//                return;
//            }
//        }

        if (TextUtils.isEmpty(name)) {
            nameEditText.setError("Please Enter Name");
            nameEditText.requestFocus();
            return;
        }
        if (TextUtils.isEmpty(email)) {
            emailEditText.setError("Please Enter Email");
            emailEditText.requestFocus();
            return;
        }
        if (!BaseUrl.isValidEmail(email)) {
            emailEditText.setError("Please Enter valid Email");
            emailEditText.requestFocus();
            return;
        }
        if (!privacy_check_box.isChecked()) {
            Constant.showToast(activity, "Accept Terms and Condition", 0);
            return;
        }
        hideKeyboard();
        makeRegiterRuquest(name,referal_by, email, Constant.getString(activity, Session.CONTACT), number, company_edittext.getText().toString());
    }

    private void hideProgressDialog() {
        if (progressDialog != null && progressDialog.isShowing()) {
            progressDialog.dismiss();
        }
    }

    private void showProgressDialog() {
        if (progressDialog != null && !progressDialog.isShowing()) {
            progressDialog.show();
        }
    }

    private void makeRegiterRuquest(String username,String referal_by, String email, String contact, String alternativeNumber, String comp_name) {
        BaseUrl.showProgressDialog(progressDialog);
        String tag_json_obj = "json_login_req";
        Map<String, String> params = new HashMap<String, String>();
        params.put("register", "anything");
        params.put("username", username);
        params.put("email", email);
        params.put("contact", contact);
        params.put("referal_by", referal_by);
        params.put("alternate_contact", alternativeNumber);
        params.put("company_name", comp_name);
        Log.e("TAG", "makeRegiterRuquest: " + params);
        CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.POST,
                BaseUrl.REGISTER_API, params, response -> {
                    Log.d("TAG", response.toString());

                    try {
                        BaseUrl.hideProgressDialog(progressDialog);
                        boolean status = response.getBoolean("status");
                        String message = response.getString("message");
                        if (status) {
                            if (response.getJSONObject("data") != null) {

                                JSONObject jsonArray = response.getJSONObject("data");
                                String id = jsonArray.getString("id");
                                String contact1 = jsonArray.getString("contact");
                                String email1 = jsonArray.getString("email");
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
                                if(jsonArray.has("membership")) {
                                    membership = jsonArray.getString("membership");
                                }
                                Constant.setLogin(activity, Constant.IS_LOGIN, true);
                                Session session = new Session(activity);
                                session.createLoginSession(id, email1
                                        , full_name, contact1, timestamp, w_amount, security, membership, company_name, pincode, alternate_contact,
                                        address, city, status1, state, account_no, benificiary_name, bank_name, bank_branch, ifsc_code,upi_id,adhaar_front,adhaar_back,
                                        acc_type, pan_no, pan_on_name, dob, profile_status, vendor_id, gstNumber, jsonArray);
                                Constant.setLogin(activity, Constant.IS_LOGIN, true);
                                overridePendingTransition(R.anim.enter, R.anim.exit);
                                Constant.goToNextActivity(activity, MainActivity.class);
                                finish();
                            } else {
                                Log.e("TAG", "onResponse: errooooooooorrrr");
                            }
                        } else {
                            Constant.showToast(activity, "Error : " + message, 1);
                        }
                    } catch (JSONException e) {
                        BaseUrl.hideProgressDialog(progressDialog);
                        e.printStackTrace();
                    }
                }, error -> {
                    error.printStackTrace();
                    VolleyLog.d("TAG", "Error: " + error.getMessage());
                    VolleyLog.d("TAG", "Error: " + error.getLocalizedMessage());
                    BaseUrl.hideProgressDialog(progressDialog);
                    if (error instanceof TimeoutError || error instanceof NoConnectionError) {
                        Constant.showToast(activity, getResources().getString(R.string.connection_time_out), 1);
                    }
                    if (error instanceof ServerError) {
                        VolleyLog.d("TAG", "Error: server Error");
                    }
                    if (error instanceof ParseError) {
                        VolleyLog.d("TAG", "Error: ParseError Error");
                    }
                });
        jsonObjReq.setRetryPolicy(new DefaultRetryPolicy(
                1000 * 20,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));

        // Adding request to request queue
        MultiLanguageApp.getInstance().addToRequestQueue(jsonObjReq, tag_json_obj);
    }

    private void hideKeyboard() {
        View view = getCurrentFocus();
        if (view != null) {
            InputMethodManager manager = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
            manager.hideSoftInputFromWindow(view.getWindowToken(), 0);
        }
    }

    @SuppressLint("MissingSuperCall")
    @Override
    public void onRequestPermissionsResult(int requestCode,
                                           @NonNull String[] permissions, @NonNull int[] grantResults) {
        if (requestCode == 1) {
            if (grantResults.length > 0
                    && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Constant.showToast(activity, "Permission granted", 1);
                call_action();
            } else {
                Constant.showToast(activity, "Permission denied", 1);
            }
            // other 'case' lines to check for other
            // permissions this app might request
        }
    }

    public void call_action() {
        String callnum = getResources().getString(R.string.call_number);
        Intent callIntent = new Intent(Intent.ACTION_CALL);
        callIntent.setData(Uri.parse("tel:" + callnum));
        startActivity(callIntent);
    }

}
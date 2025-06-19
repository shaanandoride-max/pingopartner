package com.pingo.partner.activity;

import android.app.ProgressDialog;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.NoConnectionError;
import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.TimeoutError;
import com.android.volley.VolleyError;
import com.pingo.partner.R;
import com.pingo.partner.databinding.ActivityBankDetailsPageBinding;
import com.pingo.partner.helper.Constant;
import com.pingo.partner.helper.Session;
import com.pingo.partner.util.BaseUrl;
import com.pingo.partner.util.CustomVolleyJsonRequest;
import com.pingo.partner.util.MultiLanguageApp;
import com.pingo.partner.util.UserStatusChecker;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public class BankDetailsPage extends AppCompatActivity {

    String TAG = "BankDetailsPageData";
    ActivityBankDetailsPageBinding binding;
    private ProgressDialog progressDialog;
    Session session;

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
        binding = ActivityBankDetailsPageBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        session = new Session(BankDetailsPage.this);

        progressDialog = BaseUrl.createProgressDialog(BankDetailsPage.this);

        Toolbar toolbar = findViewById(R.id.toolbar);
        try {
            setSupportActionBar(toolbar);
            getSupportActionBar().setDisplayShowTitleEnabled(true);
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Update Profile");
            toolbar.setNavigationOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    BaseUrl.nextPage(BankDetailsPage.this, ProfileDetails.class);
                }
            });
        } catch (Exception e) {
            e.printStackTrace();
        }

        Log.d(TAG, "BANK_NAME: " + session.getUserDetails().get(Session.BANK_NAME));
        Log.d(TAG, "BENIFICIARY_NAME: " + session.getUserDetails().get(Session.BENIFICIARY_NAME));
        Log.d(TAG, "ACCOUNT_NUMBER: " + session.getUserDetails().get(Session.ACCOUNT_NUMBER));
        Log.d(TAG, "IFSC_CODE: " + session.getUserDetails().get(Session.IFSC_CODE));
        Log.d(TAG, "UPIID: " + session.getUserDetails().get(Session.UPIID));

        if (!Objects.requireNonNull(session.getUserDetails().get(Session.BANK_NAME)).equalsIgnoreCase("null")) {
            binding.bankname.setText(session.getUserDetails().get(Session.BANK_NAME));
        }

        if (!session.getUserDetails().get(Session.BENIFICIARY_NAME).equalsIgnoreCase("null")) {
            binding.benificiaryname.setText(session.getUserDetails().get(Session.BENIFICIARY_NAME));
        }
        if (!session.getUserDetails().get(Session.ACCOUNT_NUMBER).equalsIgnoreCase("null")) {
            binding.accountnumber.setText(session.getUserDetails().get(Session.ACCOUNT_NUMBER));
        }
        if (!session.getUserDetails().get(Session.IFSC_CODE).equalsIgnoreCase("null")) {
            binding.ifsc.setText(session.getUserDetails().get(Session.IFSC_CODE));
        }

        binding.upiid.setText(session.getUserDetails().get(Session.UPIID));

        binding.updateBankDetails.setOnClickListener(view -> {
            if (Objects.requireNonNull(binding.bankname.getText()).toString().isEmpty() &&
                    Objects.requireNonNull(binding.benificiaryname.getText()).toString().isEmpty() &&
                    Objects.requireNonNull(binding.accountnumber.getText()).toString().isEmpty() &&
                    Objects.requireNonNull(binding.ifsc.getText()).toString().isEmpty() &&
                    Objects.requireNonNull(binding.upiid.getText()).toString().isEmpty()
            ){
                Toast.makeText(this, "Please fill at least on detail", Toast.LENGTH_SHORT).show();
                return;
            }

            updateBankDetails(binding.bankname.getText().toString(),
                    Objects.requireNonNull(binding.benificiaryname.getText()).toString(),
                    Objects.requireNonNull(binding.accountnumber.getText()).toString(),
                    Objects.requireNonNull(binding.ifsc.getText()).toString(),
                    Objects.requireNonNull(binding.upiid.getText()).toString()
            );
        });
    }

    private void updateBankDetails(String bankName, String benificiaryname, String accountnumber, String ifsc, String upiid) {
        // Tag used to cancel the request
        BaseUrl.showProgressDialog(progressDialog);
        String tag_json_obj = "json_login_req";
        Map<String, String> params = new HashMap<String, String>();
        params.put("profile", "anything");
        params.put("vendor_id", Constant.getString(BankDetailsPage.this, Session.VENDOR_ID));
        params.put("type", "2");
        params.put("bank_name", bankName);
        params.put("beneficiary_name", benificiaryname);
        params.put("account_no", accountnumber);
        params.put("ifsc", ifsc);
        params.put("upi_id", upiid);
        CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.POST,
                BaseUrl.UPDATE_PROFILE, params, response -> {
            Log.d(TAG, "updateBankDetails response:- " + response.toString());

            try {
                BaseUrl.hideProgressDialog(progressDialog);
                boolean status = response.getBoolean("status");
                if (status) {
                    Constant.showToast(BankDetailsPage.this, "Profile Updated Successfully", 1);
                    JSONObject jsonArray = response.getJSONObject("data");

                    String account_no = jsonArray.getString("account_no");
                    String benificiary_name = jsonArray.getString("benificiary_name");
                    String bank_name = jsonArray.getString("bank_name");
                    String bank_branch = jsonArray.getString("bank_branch");
                    String ifsc_code = jsonArray.getString("ifsc_code");
                    String upi_id = jsonArray.getString("upi_id");

                    Session session = new Session(BankDetailsPage.this);
                    session.updateBankDetails(account_no, benificiary_name, bank_name, bank_branch, ifsc_code, upi_id);

                    checkOtherPages();
                } else {
                    Constant.showToast(BankDetailsPage.this, "Something Went Wrong...", 1);
                }
            } catch (JSONException e) {
                BaseUrl.hideProgressDialog(progressDialog);
                e.printStackTrace();
            }
        }, new Response.ErrorListener() {

            @Override
            public void onErrorResponse(VolleyError error) {
                error.printStackTrace();
                Log.d(TAG, "Error: " + error.getMessage());
                BaseUrl.hideProgressDialog(progressDialog);
                if (error instanceof TimeoutError || error instanceof NoConnectionError) {
                    Constant.showToast(BankDetailsPage.this, getResources().getString(R.string.connection_time_out), 1);
                }
            }
        });
        jsonObjReq.setRetryPolicy(new DefaultRetryPolicy(
                1000 * 20,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));

        // Adding request to request queue
        MultiLanguageApp.getInstance().addToRequestQueue(jsonObjReq, tag_json_obj);
    }

    private void checkOtherPages() {
        /*if (!BaseUrl.checkProfileStages(BankDetailsPage.this, "1")){
            BaseUrl.nextPage(BankDetailsPage.this, ProfileActivity.class);
        } else*/ if (!BaseUrl.checkProfileStages(BankDetailsPage.this, "2")){
            BaseUrl.nextPage(BankDetailsPage.this, CompanyDetails.class);
        }else if (!BaseUrl.checkProfileStages(BankDetailsPage.this, "4")){
            BaseUrl.nextPage(BankDetailsPage.this, UserDocumentPage.class);
        }else BaseUrl.nextPage(BankDetailsPage.this, ProfileDetails.class);
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        BaseUrl.nextPage(BankDetailsPage.this, ProfileDetails.class);
    }
}
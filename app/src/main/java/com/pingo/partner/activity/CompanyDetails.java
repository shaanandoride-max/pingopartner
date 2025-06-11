package com.pingo.partner.activity;

import android.annotation.SuppressLint;
import android.content.Intent;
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
import com.pingo.partner.databinding.ActivityCompanyDetailsBinding;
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

public class CompanyDetails extends AppCompatActivity {

    String TAG = "CompanyDetailsData";
    ActivityCompanyDetailsBinding binding;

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
        binding = ActivityCompanyDetailsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        Toolbar toolbar = findViewById(R.id.toolbar);
        session = new Session(CompanyDetails.this);

        try {
            setSupportActionBar(toolbar);
            getSupportActionBar().setDisplayShowTitleEnabled(true);
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Update Profile");
            toolbar.setNavigationOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    BaseUrl.nextPage(CompanyDetails.this, ProfileDetails.class);
                }
            });
        } catch (Exception e) {
            e.printStackTrace();
        }

        binding.companyEditText.setText(session.getUserDetails().get(Session.COMPANY_NAME));
        binding.gstEditText.setText(session.getUserDetails().get(Session.GST_NUMBER));

        binding.updateDetails.setOnClickListener(view -> {
            if (Objects.requireNonNull(binding.companyEditText.getText()).toString().isEmpty() &&
                    Objects.requireNonNull(binding.gstEditText.getText()).toString().isEmpty()){
                Toast.makeText(this, "Please fill at least on detail", Toast.LENGTH_SHORT).show();
                return;
            }

            updateCompanyDetails(binding.companyEditText.getText().toString(), Objects.requireNonNull(binding.gstEditText.getText()).toString());
        });
    }


    private void updateCompanyDetails(String companyName, String gst) {
        // Tag used to cancel the request
        String tag_json_obj = "json_login_req";
        Map<String, String> params = new HashMap<String, String>();
        params.put("profile", "anything");
        params.put("vendor_id", Constant.getString(CompanyDetails.this, Session.VENDOR_ID));
        params.put("type", "1");
        params.put("company_name", companyName);
        params.put("gst_no", gst);
        Log.d(TAG ,"updateCompanyDetails params:- " + params.toString());
        //progressDialog.show();
        CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.POST,
                BaseUrl.UPDATE_PROFILE, params, response -> {
            Log.d(TAG, "updateCompanyDetails response:- " + response.toString());

            try {
                boolean status = response.getBoolean("status");
                if (status) {
                    Constant.showToast(CompanyDetails.this, "Profile Updated Successfully", 1);
                    JSONObject jsonArray = response.getJSONObject("data");
                    String company_name = jsonArray.getString("company_name");
                    String gst_number = "";
                    if (jsonArray.has("gst_no")) {
                        gst_number = jsonArray.getString("gst_no");
                    }

                    Session session = new Session(CompanyDetails.this);
                    session.updateCompanyDetails(company_name, gst_number);

                    checkOtherPages();
                } else {
                    Constant.showToast(CompanyDetails.this, "Something Went Wrong...", 1);
                }
            } catch (JSONException e) {
                e.printStackTrace();
            }
        }, new Response.ErrorListener() {

            @Override
            public void onErrorResponse(VolleyError error) {
                error.printStackTrace();
                Log.d(TAG, "Error: " + error.getMessage());
                if (error instanceof TimeoutError || error instanceof NoConnectionError) {
                    Constant.showToast(CompanyDetails.this, getResources().getString(R.string.connection_time_out), 1);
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
        /*if (!BaseUrl.checkProfileStages(CompanyDetails.this, "1")){
            BaseUrl.nextPage(CompanyDetails.this, ProfileActivity.class);
        } else*/ if (!BaseUrl.checkProfileStages(CompanyDetails.this, "3")){
            BaseUrl.nextPage(CompanyDetails.this, BankDetailsPage.class);
        }else if (!BaseUrl.checkProfileStages(CompanyDetails.this, "4")){
            BaseUrl.nextPage(CompanyDetails.this, UserDocumentPage.class);
        }else onBackPressed();
    }


    @SuppressLint("MissingSuperCall")
    @Override
    public void onBackPressed() {
        BaseUrl.nextPage(CompanyDetails.this, ProfileDetails.class);
    }
}
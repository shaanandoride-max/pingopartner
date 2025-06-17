package com.pingo.partner.activity;

import android.annotation.SuppressLint;
import android.app.ProgressDialog;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.widget.PopupMenu;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.bumptech.glide.Glide;
import com.bumptech.glide.load.DataSource;
import com.bumptech.glide.load.engine.GlideException;
import com.bumptech.glide.request.RequestListener;
import com.bumptech.glide.request.target.Target;
import com.pingo.partner.R;
import com.pingo.partner.databinding.ActivityLoanFormPageBinding;
import com.pingo.partner.helper.Constant;
import com.pingo.partner.helper.Session;
import com.pingo.partner.util.BaseUrl;
import com.pingo.partner.util.CustomVolleyJsonRequest;
import com.pingo.partner.util.MultiLanguageApp;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

public class LoanFormPage extends AppCompatActivity {
    String TAG = "LoanFormPageData";
    ActivityLoanFormPageBinding binding;
    private ProgressDialog progressDialog;
    String bannerImage = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityLoanFormPageBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        Toolbar toolbar = findViewById(R.id.toolbar);

        try {
            bannerImage = getIntent().getStringExtra("banner");
        } catch (Exception e) {
            Log.d(TAG, "banner not found");
//            throw new RuntimeException(e);
        }

        progressDialog = new ProgressDialog(LoanFormPage.this);
        progressDialog.setTitle("Updating Data");
        progressDialog.setMessage("Please Wait...");
        progressDialog.setCancelable(false);
        progressDialog.setProgressStyle(ProgressDialog.STYLE_SPINNER);

        try {
            setSupportActionBar(toolbar);
            getSupportActionBar().setDisplayShowTitleEnabled(true);
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Loan");
            toolbar.setNavigationOnClickListener(v -> onBackPressed());
        } catch (Exception e) {
            e.printStackTrace();
        }


        Log.d(TAG, "banner: " + BaseUrl.BASE_URL + bannerImage);
        Glide.with(LoanFormPage.this)
                .load(BaseUrl.BASE_URL + bannerImage)
                .listener(new RequestListener<Drawable>() {
                    @Override
                    public boolean onLoadFailed(@Nullable GlideException e, Object model,
                                                @NonNull Target<Drawable> target, boolean isFirstResource) {
                        Log.d(TAG, "Image load failed", e);
                        binding.banner.setVisibility(View.GONE);
                        // Optionally handle visibility or fallback UI here
                        return false; // Let Glide handle setting the error image
                    }

                    @Override
                    public boolean onResourceReady(Drawable resource, Object model,
                                                   Target<Drawable> target, DataSource dataSource,
                                                   boolean isFirstResource) {
                        Log.d(TAG, "Image loaded successfully");
                        binding.banner.setVisibility(View.VISIBLE);
                        // Optionally do something when image loads
                        return false; // Let Glide handle setting the image
                    }
                })
                .into(binding.banner);


        setLoanType();

        binding.applyLoanButton.setOnClickListener(view -> {
            String loanType = binding.textViewLoanType.getText().toString().trim();
            String loanAmount = binding.editViewLoanAmount.getText().toString().trim();
            String panNumber = binding.editPanNumber.getText().toString().trim();
            if (loanType.equalsIgnoreCase("Select Loan Type")) {
                Toast.makeText(this, "Please select loan type", Toast.LENGTH_SHORT).show();
                binding.textViewLoanType.requestFocus();
                return;
            }

            if (loanAmount.isEmpty()) {
                Toast.makeText(this, "Please enter loan amount", Toast.LENGTH_SHORT).show();
                binding.editViewLoanAmount.setError("Filed can't be empty");
                return;
            }

            if (panNumber.isEmpty() || panNumber.matches("[A-Z]{5}[0-9]{4}[A-Z]")) {
                Toast.makeText(this, "Please enter Valid Pan Number", Toast.LENGTH_SHORT).show();
                binding.editPanNumber.setError("Invalid Data");
                return;
            }

            BaseUrl.showProgressDialog(progressDialog);
            String tag_json_obj = "json_login_req";
            Map<String, String> params = new HashMap<String, String>();
            params.put("create_loan", "create_loan");
            params.put("vendor_id", Constant.getString(LoanFormPage.this, Session.VENDOR_ID));
            params.put("loan_type", loanType);
            params.put("loan_amount", loanAmount);
            params.put("pan_no", panNumber);

            Log.e(TAG, "Apply Loan params: " + params);
            CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.POST,
                    BaseUrl.LOAN, params, new Response.Listener<JSONObject>() {
                @SuppressLint("NotifyDataSetChanged")
                @Override
                public void onResponse(JSONObject response) {
                    Log.d(TAG, "Apply Loan response: " + response.toString());
                    try {
                        BaseUrl.hideProgressDialog(progressDialog);
                        boolean status = response.getBoolean("status");
                        if (status) {
                            Toast.makeText(LoanFormPage.this, "Loan Applied Successfully", Toast.LENGTH_SHORT).show();
                            onBackPressed();
                        } else {
                            Toast.makeText(LoanFormPage.this, "Unable to apply for loan, please try after some time", Toast.LENGTH_SHORT).show();
                        }
                    } catch (JSONException e) {
                        Log.d(TAG, "Loan type not found");
                        BaseUrl.hideProgressDialog(progressDialog);
                        e.printStackTrace();
                    }
                }
            }, new Response.ErrorListener() {

                @Override
                public void onErrorResponse(VolleyError error) {
                    Log.d(TAG, "Loan type not found");
                    error.printStackTrace();
                    Log.d(TAG, "Volley Error: " + error.getMessage());
                    BaseUrl.hideProgressDialog(progressDialog);
                }
            });
            jsonObjReq.setRetryPolicy(new DefaultRetryPolicy(
                    1000 * 20,
                    DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                    DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
            // Adding request to request queue
            MultiLanguageApp.getInstance().addToRequestQueue(jsonObjReq, tag_json_obj);


        });
    }

    private void setLoanType() {
        PopupMenu menu = new PopupMenu(this, binding.textViewLoanType);
        menu.getMenu().add("Select Loan Type");
        BaseUrl.showProgressDialog(progressDialog);
        String tag_json_obj = "json_login_req";
        Map<String, String> params = new HashMap<String, String>();
        params.put("get_loan_type", "get_loan_type");

        Log.e(TAG, "setLoanType params: " + params);
        CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.POST,
                BaseUrl.LOAN, params, new Response.Listener<JSONObject>() {
            @SuppressLint("NotifyDataSetChanged")
            @Override
            public void onResponse(JSONObject response) {
                Log.d(TAG, "setLoanType response: " + response.toString());
                try {
                    BaseUrl.hideProgressDialog(progressDialog);
                    boolean status = response.getBoolean("status");
                    if (status) {
                        JSONArray jsonArray = response.getJSONArray("msg");

                        for (int i = 0; i < jsonArray.length(); i++) {
                            JSONObject jsonObject = jsonArray.getJSONObject(i);
                            if (jsonObject.getString("status").equalsIgnoreCase("1")) {
                                menu.getMenu().add(jsonObject.getString("loan_type"));
                            }
                        }

                        menu.setOnMenuItemClickListener(new PopupMenu.OnMenuItemClickListener() {
                            @Override
                            public boolean onMenuItemClick(MenuItem menuItem) {
                                binding.textViewLoanType.setText(menuItem.getTitle().toString());
                                return false;
                            }
                        });
                        binding.textViewLoanType.setOnClickListener(view -> menu.show());

                    } else {
                        Toast.makeText(LoanFormPage.this, "Loan type not found", Toast.LENGTH_SHORT).show();
                    }
                } catch (JSONException e) {
                    Log.d(TAG, "Loan type not found");
                    BaseUrl.hideProgressDialog(progressDialog);
                    e.printStackTrace();
                }
            }
        }, new Response.ErrorListener() {

            @Override
            public void onErrorResponse(VolleyError error) {
                Log.d(TAG, "Loan type not found");
                error.printStackTrace();
                Log.d(TAG, "Volley Error: " + error.getMessage());
                BaseUrl.hideProgressDialog(progressDialog);
            }
        });
        jsonObjReq.setRetryPolicy(new DefaultRetryPolicy(
                1000 * 20,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
        // Adding request to request queue
        MultiLanguageApp.getInstance().addToRequestQueue(jsonObjReq, tag_json_obj);

    }
}
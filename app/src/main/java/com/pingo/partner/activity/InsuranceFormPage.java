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
import com.pingo.partner.databinding.ActivityInsuranceFormPageBinding;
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

public class InsuranceFormPage extends AppCompatActivity {
    String TAG = "InsuranceFormPageData";
    ActivityInsuranceFormPageBinding binding;
    private ProgressDialog progressDialog;
    String bannerImage = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityInsuranceFormPageBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        Toolbar toolbar = findViewById(R.id.toolbar);

        try {
            bannerImage = getIntent().getStringExtra("banner");
        } catch (Exception e) {
            Log.d(TAG, "banner not found");
//            throw new RuntimeException(e);
        }

        progressDialog = new ProgressDialog(InsuranceFormPage.this);
        progressDialog.setTitle("Updating Data");
        progressDialog.setMessage("Please Wait...");
        progressDialog.setCancelable(false);
        progressDialog.setProgressStyle(ProgressDialog.STYLE_SPINNER);

        try {
            setSupportActionBar(toolbar);
            getSupportActionBar().setDisplayShowTitleEnabled(true);
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Insurance");
            toolbar.setNavigationOnClickListener(v -> onBackPressed());
        } catch (Exception e) {
            e.printStackTrace();
        }

        Log.d(TAG, "banner: " + BaseUrl.BASE_URL + bannerImage);
        Glide.with(InsuranceFormPage.this)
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

        setInsuranceType();
        setTime();

        binding.applyInsuranceButton.setOnClickListener(view -> {
            String InsuranceType = binding.textViewInsuranceType.getText().toString().trim();
            String InsuranceTime = binding.textViewTime.getText().toString().trim();
            String vehicleNumber = binding.editVehicleNumber.getText().toString().trim();

            if (InsuranceType.equalsIgnoreCase("Select Insurance Type")) {
                Toast.makeText(this, "Please select Insurance type", Toast.LENGTH_SHORT).show();
                return;
            }

            if (InsuranceTime.equalsIgnoreCase("Select Time Period")) {
                Toast.makeText(this, "Please Select Time Period", Toast.LENGTH_SHORT).show();
                return;
            }

            if (vehicleNumber.isEmpty()) {
                Toast.makeText(this, "Please enter vehicle Number", Toast.LENGTH_SHORT).show();
                binding.editVehicleNumber.setError("Invalid Data");
                return;
            }

            BaseUrl.showProgressDialog(progressDialog);
            String tag_json_obj = "json_login_req";
            Map<String, String> params = new HashMap<String, String>();
            params.put("apply_insurance", "apply_insurance");
            params.put("vendor_id", Constant.getString(InsuranceFormPage.this, Session.VENDOR_ID));
            params.put("insurance_type", InsuranceType);
            params.put("time_period", InsuranceTime);
            params.put("vehicle_no", vehicleNumber);

            Log.e(TAG, "Apply insurance params: " + params);
            CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.POST,
                    BaseUrl.INSURANCE, params, new Response.Listener<JSONObject>() {
                @SuppressLint("NotifyDataSetChanged")
                @Override
                public void onResponse(JSONObject response) {
                    Log.d(TAG, "Apply insurance response: " + response.toString());
                    try {
                        BaseUrl.hideProgressDialog(progressDialog);
                        boolean status = response.getBoolean("status");
                        if (status) {
                            Toast.makeText(InsuranceFormPage.this, "Insurance Applied Successfully", Toast.LENGTH_SHORT).show();
                            onBackPressed();
                        } else {
                            Toast.makeText(InsuranceFormPage.this, "Unable to apply for Insurance, please try after some time", Toast.LENGTH_SHORT).show();
                        }
                    } catch (JSONException e) {
                        Log.d(TAG, "Unable to apply for Insurance");
                        BaseUrl.hideProgressDialog(progressDialog);
                        e.printStackTrace();
                    }
                }
            }, new Response.ErrorListener() {

                @Override
                public void onErrorResponse(VolleyError error) {
                    Log.d(TAG, "Unable to apply for Insurance");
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

    private void setInsuranceType() {
        PopupMenu menu = new PopupMenu(this, binding.textViewInsuranceType);
        menu.getMenu().add("Select Insurance Type");
        BaseUrl.showProgressDialog(progressDialog);
        String tag_json_obj = "json_login_req";
        Map<String, String> params = new HashMap<String, String>();
        params.put("get_insurance_type", "get_insurance_type");

        Log.e(TAG, "setInsuranceType params: " + params);
        CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.POST,
                BaseUrl.INSURANCE, params, new Response.Listener<JSONObject>() {
            @SuppressLint("NotifyDataSetChanged")
            @Override
            public void onResponse(JSONObject response) {
                Log.d(TAG, "setInsuranceType response: " + response.toString());
                try {
                    boolean status = response.getBoolean("status");
                    if (status) {
                        JSONArray jsonArray = response.getJSONArray("msg");

                        for (int i = 0; i < jsonArray.length(); i++) {
                            JSONObject jsonObject = jsonArray.getJSONObject(i);
                            if (jsonObject.getString("status").equalsIgnoreCase("1")) {
                                menu.getMenu().add(jsonObject.getString("insurance_type"));
                            }
                        }

                        menu.setOnMenuItemClickListener(new PopupMenu.OnMenuItemClickListener() {
                            @Override
                            public boolean onMenuItemClick(MenuItem menuItem) {
                                binding.textViewInsuranceType.setText(menuItem.getTitle().toString());
                                return false;
                            }
                        });
                        binding.textViewInsuranceType.setOnClickListener(view -> menu.show());

                    } else {
                        Toast.makeText(InsuranceFormPage.this, "Insurance type not found", Toast.LENGTH_SHORT).show();
                    }
                } catch (JSONException e) {
                    Log.d(TAG, "Insurance type not found");
                    e.printStackTrace();
                }
            }
        }, new Response.ErrorListener() {

            @Override
            public void onErrorResponse(VolleyError error) {
                Log.d(TAG, "Insurance type not found");
                error.printStackTrace();
                Log.d(TAG, "Volley Error: " + error.getMessage());
            }
        });
        jsonObjReq.setRetryPolicy(new DefaultRetryPolicy(
                1000 * 20,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
        // Adding request to request queue
        MultiLanguageApp.getInstance().addToRequestQueue(jsonObjReq, tag_json_obj);

    }

    private void setTime() {
        PopupMenu menu = new PopupMenu(this, binding.textViewTime);
        menu.getMenu().add("Select Time Period");
        String tag_json_obj = "json_login_req";
        Map<String, String> params = new HashMap<String, String>();
        params.put("get_time_periods", "get_time_periods");

        Log.e(TAG, "Time params: " + params);
        CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.POST,
                BaseUrl.INSURANCE, params, new Response.Listener<JSONObject>() {
            @SuppressLint("NotifyDataSetChanged")
            @Override
            public void onResponse(JSONObject response) {
                Log.d(TAG, "Time response: " + response.toString());
                try {
                    boolean status = response.getBoolean("status");
                    if (status) {
                        JSONArray jsonArray = response.getJSONArray("msg");

                        for (int i = 0; i < jsonArray.length(); i++) {
                            JSONObject jsonObject = jsonArray.getJSONObject(i);
                            if (jsonObject.getString("status").equalsIgnoreCase("1")) {
                                menu.getMenu().add(jsonObject.getString("time_period"));
                            }
                        }

                        menu.setOnMenuItemClickListener(new PopupMenu.OnMenuItemClickListener() {
                            @Override
                            public boolean onMenuItemClick(MenuItem menuItem) {
                                binding.textViewTime.setText(menuItem.getTitle().toString());
                                return false;
                            }
                        });
                        binding.textViewTime.setOnClickListener(view -> menu.show());

                    } else {
                        Toast.makeText(InsuranceFormPage.this, "Insurance type not found", Toast.LENGTH_SHORT).show();
                    }
                    BaseUrl.hideProgressDialog(progressDialog);
                } catch (JSONException e) {
                    Log.d(TAG, "Insurance type not found");
                    BaseUrl.hideProgressDialog(progressDialog);
                    e.printStackTrace();
                }
            }
        }, new Response.ErrorListener() {

            @Override
            public void onErrorResponse(VolleyError error) {
                Log.d(TAG, "Insurance type not found");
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
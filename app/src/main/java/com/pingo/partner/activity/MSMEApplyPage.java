package com.pingo.partner.activity;

import android.annotation.SuppressLint;
import android.app.ProgressDialog;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.bumptech.glide.Glide;
import com.bumptech.glide.load.DataSource;
import com.bumptech.glide.load.engine.GlideException;
import com.bumptech.glide.request.RequestListener;
import com.bumptech.glide.request.target.Target;
import com.pingo.partner.MultiLanguageApp;
import com.pingo.partner.R;
import com.pingo.partner.databinding.ActivityGstapplyPageBinding;
import com.pingo.partner.databinding.ActivityMsmeapplyPageBinding;
import com.pingo.partner.helper.Constant;
import com.pingo.partner.helper.Session;
import com.pingo.partner.util.BaseUrl;
import com.pingo.partner.util.CustomVolleyJsonRequest;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

public class MSMEApplyPage extends AppCompatActivity {

    String TAG = "MSMEApplyPageData";
    ActivityMsmeapplyPageBinding binding;

    private ProgressDialog progressDialog;
    String bannerImage = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMsmeapplyPageBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());


        Toolbar toolbar = findViewById(R.id.toolbar);

        try {
            bannerImage = getIntent().getStringExtra("banner");
        } catch (Exception e) {
            Log.d(TAG, "banner not found");
//            throw new RuntimeException(e);
        }

        progressDialog = new ProgressDialog(MSMEApplyPage.this);
        progressDialog.setTitle("Updating Data");
        progressDialog.setMessage("Please Wait...");
        progressDialog.setCancelable(false);
        progressDialog.setProgressStyle(ProgressDialog.STYLE_SPINNER);

        try {
            setSupportActionBar(toolbar);
            getSupportActionBar().setDisplayShowTitleEnabled(true);
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("MSME");
            toolbar.setNavigationOnClickListener(v -> onBackPressed());
        } catch (Exception e) {
            e.printStackTrace();
        }

        Log.d(TAG, "banner: " + BaseUrl.BASE_URL + bannerImage);
        Glide.with(MSMEApplyPage.this)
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


        binding.applyMSMEButton.setOnClickListener(view -> {
            String companyName = binding.editCompanyName.getText().toString().trim();

            if (companyName.isEmpty()) {
                Toast.makeText(this, "Please enter company name", Toast.LENGTH_SHORT).show();
                binding.editCompanyName.setError("Filed can't be empty");
                return;
            }


            BaseUrl.showProgressDialog(progressDialog);
            String tag_json_obj = "json_login_req";
            Map<String, String> params = new HashMap<String, String>();
            params.put("create_msme", "create_msme");
            params.put("vendor_id", Constant.getString(MSMEApplyPage.this, Session.VENDOR_ID));
            params.put("vendor_name", Constant.getString(MSMEApplyPage.this, Session.FULL_NAME));
            params.put("vendor_contact", Constant.getString(MSMEApplyPage.this, Session.CONTACT));
            params.put("company_name", companyName);

            Log.e(TAG, "Apply MSME params: " + params);
            CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.POST,
                    BaseUrl.CREATE_MSME, params, new Response.Listener<JSONObject>() {
                @SuppressLint("NotifyDataSetChanged")
                @Override
                public void onResponse(JSONObject response) {
                    Log.d(TAG, "Apply MSME response: " + response.toString());
                    try {
                        BaseUrl.hideProgressDialog(progressDialog);
                        boolean status = response.getBoolean("status");
                        if (status) {
                            Toast.makeText(MSMEApplyPage.this, "MSME Applied Successfully", Toast.LENGTH_SHORT).show();
                            onBackPressed();
                        } else {
                            Toast.makeText(MSMEApplyPage.this, "Unable to apply for MSME, please try after some time", Toast.LENGTH_SHORT).show();
                        }
                    } catch (JSONException e) {
                        Log.d(TAG, "Unable to apply for MSME");
                        BaseUrl.hideProgressDialog(progressDialog);
                        e.printStackTrace();
                    }
                }
            }, new Response.ErrorListener() {

                @Override
                public void onErrorResponse(VolleyError error) {
                    Log.d(TAG, "Unable to apply for MSME");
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
}
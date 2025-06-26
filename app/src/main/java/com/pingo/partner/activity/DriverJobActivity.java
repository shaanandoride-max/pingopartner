package com.pingo.partner.activity;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.RecyclerView;

import android.app.ProgressDialog;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.RadioButton;
import android.widget.RadioGroup;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.NoConnectionError;
import com.android.volley.Request;
import com.android.volley.TimeoutError;
import com.android.volley.VolleyLog;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.google.android.libraries.places.api.Places;
import com.google.gson.Gson;
import com.pingo.partner.MultiLanguageApp;
import com.pingo.partner.R;
import com.pingo.partner.adapters.JobsAdapter;
import com.pingo.partner.helper.Constant;
import com.pingo.partner.helper.Session;
import com.pingo.partner.model.JobsModel;
import com.pingo.partner.util.BaseUrl;
import com.pingo.partner.util.CustomVolleyJsonRequest;
import com.pingo.partner.util.UserStatusChecker;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class DriverJobActivity extends AppCompatActivity {
    String TAG = "DriverJobActivityData";
    private RadioButton rbAllJobs, rbMyJobs;
    private ArrayList<JobsModel> arrayList;
    private JobsAdapter adapter;
    private Button btCreateJob;
    private String apiUrl = BaseUrl.DRIVER_JOBS;
    private String GoogleAPIKEY;

    RecyclerView rvJobs;
    LinearLayout emptyLayout;

    ProgressBar progressBar;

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
        setContentView(R.layout.activity_driver_job);

        Toolbar toolbar = findViewById(R.id.toolbar);
        try {
            setSupportActionBar(toolbar);
            getSupportActionBar().setDisplayShowTitleEnabled(true);
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Available Jobs");
            toolbar.setNavigationOnClickListener(v -> onBackPressed());
        } catch (Exception e) {
            e.printStackTrace();
        }


        progressBar = findViewById(R.id.progressBar);
        rvJobs = findViewById(R.id.rvJobs);
        rbAllJobs = findViewById(R.id.all_job);
        btCreateJob = findViewById(R.id.buttonCreateJob);
        rbMyJobs = findViewById(R.id.my_job);
        emptyLayout = findViewById(R.id.emptyLayout);
        // google api initialize
        getGoogleApiKey();

        arrayList = new ArrayList<>();
        adapter = new JobsAdapter(this, arrayList);
        rvJobs.setAdapter(adapter);
        setPathRadio();
        getAllJobs("");
        btCreateJob.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(DriverJobActivity.this, CreateJobPostActivity.class);
                intent.putExtra("type", btCreateJob.getText().toString().equalsIgnoreCase("Need A Job") ? "My Jobs" : "All Jobs");
                startActivity(intent);
            }
        });
    }

    private void setPathRadio() {
        RadioGroup radioGroup = findViewById(R.id.radio);
        radioGroup.setOnCheckedChangeListener((group, checkedId) -> onCheckedChanged(checkedId));
    }

    private void onCheckedChanged(int checkedId) {
        if (checkedId == R.id.my_job) {
            rbMyJobs.setBackground(getDrawable(R.drawable.rb_bg_urgent_selected));
            rbAllJobs.setBackground(null);
            btCreateJob.setText("Need A Job");
            adapter.setIconsVisibility(true);
            apiUrl = BaseUrl.NEED_A_JOB;
            getAllJobs(new Session(this).getString(Session.VENDOR_ID));
        } else {
            rbAllJobs.setBackground(getDrawable(R.drawable.rb_bg_path_selected));
            rbMyJobs.setBackground(null);
            btCreateJob.setText("Hire A Driver");
            adapter.setIconsVisibility(false);
            apiUrl = BaseUrl.DRIVER_JOBS;
            getAllJobs("");
        }
    }

    public void hideProgress(ProgressBar progressBar) {
        if (progressBar.getVisibility() == View.VISIBLE) {
            progressBar.setVisibility(View.GONE);
            /*new Handler(Looper.getMainLooper()).postDelayed(() -> {
                try {
                    progressBar.setVisibility(View.GONE);
                } catch (Exception e) {
                    Log.d("BaseUrlData", "hideProgressDialog Error:- " + e.getMessage());
                }
            }, 1000); // 2-second delay*/

        }
    }

    public void showProgress(ProgressBar progressBar) {
        if (progressBar.getVisibility() != View.VISIBLE) {
            progressBar.setVisibility(View.VISIBLE);
        }
        emptyLayout.setVisibility(View.GONE);
        rvJobs.setVisibility(View.GONE);
    }

    private void getAllJobs(String vendorId) {
        showProgress(progressBar);
        String tag_json_obj = "json_login_req";
        Map<String, String> params = new HashMap<String, String>();
        params.put("get", "get");
        if(apiUrl.equalsIgnoreCase(BaseUrl.NEED_A_JOB)){
            params.put("vendor_id", vendorId);
        }

        Log.d(TAG, "getAllJobs params: "+params);

        CustomVolleyJsonRequest jsonObjReq = new CustomVolleyJsonRequest(Request.Method.POST,
                apiUrl, params, response -> {
            Log.d(TAG, "getAllJobs response: "+response);
            hideProgress(progressBar);
            try {
                arrayList.clear();
                adapter.notifyDataSetChanged();
                JSONObject msg = response.getJSONObject("msg");
                String etat = msg.getString("etat");
                if (etat.equals("1")) {
                    for (int i = 0; i < (msg.length() - 1); i++) {
                        JobsModel model = new Gson().fromJson(msg.getJSONObject(String.valueOf(i)).toString(), JobsModel.class);
                        if(!model.getStatus().equalsIgnoreCase("close")){
                            if (vendorId.isEmpty()) {
                                arrayList.add(model);
                            } else if (vendorId.equalsIgnoreCase(model.getVendor_id())) {
                                arrayList.add(model);
                            }
                        }
                    }
                    adapter.notifyDataSetChanged();
                }

            } catch (JSONException e) {

                e.printStackTrace();
            }

            if (arrayList.isEmpty()) {
                emptyLayout.setVisibility(View.VISIBLE);
                rvJobs.setVisibility(View.GONE);
            } else {
                emptyLayout.setVisibility(View.GONE);
                rvJobs.setVisibility(View.VISIBLE);
            }
        }, error -> {
            error.printStackTrace();
            Log.d(TAG, "Volley Error: " + error.getMessage());
            hideProgress(progressBar);

            emptyLayout.setVisibility(View.VISIBLE);
            rvJobs.setVisibility(View.GONE);
        });
        jsonObjReq.setRetryPolicy(new DefaultRetryPolicy(
                1000 * 20,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
        // Adding request to request queue
        MultiLanguageApp.getInstance().addToRequestQueue(jsonObjReq, tag_json_obj);
    }

    private void getGoogleApiKey() {
        Volley.newRequestQueue(this).add(new StringRequest(Request.Method.POST,
                BaseUrl.GOOGLE_API_KEY , response -> {
            try {
                JSONObject jsonObject = new JSONObject(response);
                GoogleAPIKEY = jsonObject.optString("msg");
                //intialize places
                Places.initialize(getApplicationContext(), GoogleAPIKEY);

            } catch (Exception e) {
                e.printStackTrace();
            }
        }, error -> {
            hideProgress(progressBar);
            error.printStackTrace();
            VolleyLog.d("POST_BOOKING_PASS_TAG", "Error: " + error.getMessage());
        }) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("get_google_api_key", "0");  // Add your param here
                return params;
            }
        }).setRetryPolicy(new DefaultRetryPolicy(
                1000 * 20,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
    }

    /*private void getGoogleApiKey() {
        Volley.newRequestQueue(this).add(new StringRequest(Request.Method.GET,
                BaseUrl.GOOGLE_API_KEY + "?get_google_api_key", response -> {
            Log.d("POST_BOOKING_PASS_TAG", response.toString());

            BaseUrl.hideProgressDialog(progressDialog);
            try {
                JSONObject jsonObject = new JSONObject(response);
                GoogleAPIKEY = jsonObject.optString("msg");
                //intialize places
                Places.initialize(getApplicationContext(), GoogleAPIKEY);

            } catch (Exception e) {
                e.printStackTrace();
            }
        }, error -> {
            error.printStackTrace();
            VolleyLog.d("POST_BOOKING_PASS_TAG", "Error: " + error.getMessage());
            BaseUrl.hideProgressDialog(progressDialog);
            if (error instanceof TimeoutError || error instanceof NoConnectionError) {
                Constant.showToast(DriverJobActivity.this, getResources().getString(R.string.connection_time_out), 1);
            }
        })).setRetryPolicy(new DefaultRetryPolicy(
                1000 * 20,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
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
    }*/

}